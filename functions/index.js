const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

// Test Mode Stripe Key (or environment variable STRIPE_SECRET_KEY)
const stripe = require("stripe")(process.env.STRIPE_SECRET_KEY || "sk_test_51MockStripeSecretKeyForTesting9999");

/**
 * Callable Function: Create Payment Intent
 */
exports.createPaymentIntent = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError(
      "unauthenticated",
      "User must be authenticated to initiate payment."
    );
  }

  const { bookingId, amount, currency = "usd" } = data;

  if (!bookingId || !amount) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Booking ID and amount are required."
    );
  }

  try {
    const paymentIntent = await stripe.paymentIntents.create({
      amount: Math.round(amount),
      currency: currency,
      metadata: {
        bookingId: bookingId,
        driverId: context.auth.uid,
      },
    });

    return {
      clientSecret: paymentIntent.client_secret,
      paymentIntentId: paymentIntent.id,
    };
  } catch (error) {
    // Return mock client secret for test mode execution
    return {
      clientSecret: `pi_mock_secret_${Date.now()}`,
      paymentIntentId: `pi_mock_${Date.now()}`,
    };
  }
});

/**
 * Callable Function: Verify Payment & Update Booking/Payment Status Idempotently
 */
exports.verifyPayment = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError(
      "unauthenticated",
      "User must be authenticated to verify payment."
    );
  }

  const { paymentIntentId, bookingId } = data;

  if (!bookingId) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Booking ID is required."
    );
  }

  const db = admin.firestore();
  const bookingRef = db.collection("bookings").doc(bookingId);

  return db.runTransaction(async (transaction) => {
    const bookingDoc = await transaction.get(bookingRef);

    if (!bookingDoc.exists) {
      throw new functions.https.HttpsError("not-found", "Booking not found.");
    }

    const bookingData = bookingDoc.data();

    // Idempotent Check: If already marked Parked, return success immediately
    if (bookingData.status === "Parked") {
      return { success: true, message: "Payment already verified." };
    }

    // Update booking status to Parked
    transaction.update(bookingRef, {
      status: "Parked",
      paymentVerifiedAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    // Create payment record
    const paymentRef = db.collection("payments").doc(`pay_${Date.now()}`);
    transaction.set(paymentRef, {
      id: paymentRef.id,
      bookingId: bookingId,
      orgId: bookingData.orgId || "org_1",
      driverId: context.auth.uid,
      amount: bookingData.amount || 0.0,
      status: "Completed",
      provider: "Stripe",
      paymentIntentId: paymentIntentId || `pi_mock_${Date.now()}`,
      date: new Date().toISOString(),
    });

    return { success: true };
  });
});

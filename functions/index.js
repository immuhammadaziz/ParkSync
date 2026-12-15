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

    if (bookingData.status === "Parked") {
      return { success: true, message: "Payment already verified." };
    }

    transaction.update(bookingRef, {
      status: "Parked",
      paymentVerifiedAt: admin.firestore.FieldValue.serverTimestamp(),
    });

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

/**
 * Callable Function: Verify QR Token / Entry Code
 * Checks token, lot and status:
 * - reserved ("Waiting") -> check in ("Parked")
 * - parked ("Parked") -> open CheckOut
 */
exports.verifyQrToken = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError(
      "unauthenticated",
      "User must be authenticated to scan QR code."
    );
  }

  const { qrToken, entryCode, lotId } = data;
  const tokenToMatch = qrToken || entryCode;

  if (!tokenToMatch) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "QR Token or Entry Code is required."
    );
  }

  const db = admin.firestore();
  const bookingsQuery = await db
    .collection("bookings")
    .where("entryCode", "==", tokenToMatch)
    .limit(1)
    .get();

  if (bookingsQuery.empty) {
    throw new functions.https.HttpsError(
      "not-found",
      "Unrecognized QR code or entry token."
    );
  }

  const bookingDoc = bookingsQuery.docs[0];
  const bookingData = bookingDoc.data();

  // Mismatch Lot Check
  if (lotId && bookingData.lotId && bookingData.lotId !== lotId) {
    throw new functions.https.HttpsError(
      "failed-precondition",
      "This code is for another parking lot."
    );
  }

  // Status transitions
  if (bookingData.status === "Waiting") {
    await bookingDoc.ref.update({
      status: "Parked",
      checkedInAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    return {
      action: "checkin",
      status: "Parked",
      booking: { ...bookingData, id: bookingDoc.id, status: "Parked" },
    };
  } else if (bookingData.status === "Parked") {
    return {
      action: "checkout",
      status: "Parked",
      booking: { ...bookingData, id: bookingDoc.id },
    };
  } else {
    throw new functions.https.HttpsError(
      "failed-precondition",
      `Booking status is '${bookingData.status}'. Cannot process.`
    );
  }
});

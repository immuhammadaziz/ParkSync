/**
 * Super Admin Setup Script for ParkSync
 *
 * Sets Firebase Auth custom claim { role: 'super_admin' } for the initial Super Admin.
 *
 * Usage:
 *   node admin_setup_script.js <email_or_uid> [serviceAccountKeyPath]
 *
 * Examples:
 *   node admin_setup_script.js superadmin@parksync.com
 *   node admin_setup_script.js superadmin@parksync.com ./serviceAccountKey.json
 */

const admin = require('firebase-admin');

const targetIdentifier = process.argv[2] || 'superadmin@parksync.com';
const serviceAccountPath = process.argv[3];

if (serviceAccountPath) {
  const serviceAccount = require(require('path').resolve(serviceAccountPath));
  admin.initializeApp({
    credential: admin.credential.cert(serviceAccount)
  });
} else {
  // Use default application credentials or emulator connection
  admin.initializeApp();
}

async function setSuperAdmin(identifier) {
  try {
    let userRecord;
    if (identifier.includes('@')) {
      console.log(`Looking up user by email: ${identifier}...`);
      userRecord = await admin.auth().getUserByEmail(identifier);
    } else {
      console.log(`Looking up user by UID: ${identifier}...`);
      userRecord = await admin.auth().getUser(identifier);
    }

    const uid = userRecord.uid;
    console.log(`Found user ${userRecord.email} (UID: ${uid}). Setting custom claim role='super_admin'...`);

    // Set Custom Claims
    await admin.auth().setCustomUserClaims(uid, {
      role: 'super_admin'
    });

    // Also update user document in Firestore
    const db = admin.firestore();
    await db.collection('users').doc(uid).set({
      id: uid,
      email: userRecord.email,
      name: userRecord.displayName || 'Super Admin',
      role: 'SUPER_ADMIN',
      updatedAt: admin.firestore.FieldValue.serverTimestamp()
    }, { merge: true });

    console.log(`Successfully assigned Super Admin role to ${userRecord.email} (${uid})!`);
    console.log(`Custom claims set: { role: 'super_admin' }`);
    process.exit(0);
  } catch (error) {
    console.error('Error setting super admin claims:', error);
    process.exit(1);
  }
}

setSuperAdmin(targetIdentifier);

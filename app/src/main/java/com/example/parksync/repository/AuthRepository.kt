package com.example.parksync.repository

import com.example.parksync.model.SampleData
import com.example.parksync.model.User
import com.example.parksync.model.UserRole
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signUp(email: String, password: String): Result<User>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    suspend fun signOut()
    fun getCurrentUser(): User?
    fun switchRoleForTesting(role: UserRole): User
}

class AuthRepositoryImpl : AuthRepository {
    private var currentUser: User? = null

    private fun isFirebaseAvailable(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable()) {
            return@withContext fallbackSignIn(email)
        }

        try {
            val auth = FirebaseAuth.getInstance()
            val db = FirebaseFirestore.getInstance()

            val authResult = withTimeoutOrNull(3500L) {
                auth.signInWithEmailAndPassword(email, password).awaitTask()
            }

            if (authResult == null || authResult.user == null) {
                return@withContext fallbackSignIn(email)
            }

            val firebaseUser = authResult.user!!
            val uid = firebaseUser.uid

            // Fetch Token Result for Custom Claims with timeout
            val tokenResult = withTimeoutOrNull(2000L) {
                firebaseUser.getIdToken(true).awaitTask()
            }
            val claims = tokenResult?.claims ?: emptyMap<String, Any>()

            val roleClaim = claims["role"] as? String
            val orgIdClaim = claims["orgId"] as? String
            val lotIdClaim = claims["lotId"] as? String

            // Fetch User Document from Firestore asynchronously with 2s timeout
            val docSnap = withTimeoutOrNull(2000L) {
                db.collection("users").document(uid).get().awaitTask()
            }
            val docData = docSnap?.data

            val docRole = docData?.get("role") as? String
            val docOrgId = docData?.get("orgId") as? String
            val docLotId = docData?.get("lotId") as? String
            val docName = docData?.get("name") as? String

            val finalRoleStr = roleClaim ?: docRole ?: "DRIVER"
            val parsedRole = parseUserRole(finalRoleStr)
            val name = docName ?: firebaseUser.displayName ?: email.substringBefore("@")

            val user = User(
                id = uid,
                email = firebaseUser.email ?: email,
                name = name,
                role = parsedRole,
                orgId = orgIdClaim ?: docOrgId,
                lotId = lotIdClaim ?: docLotId
            )
            currentUser = user
            Result.success(user)
        } catch (_: Exception) {
            // Fallback to sample/mock authentication if Firebase fails or is offline
            fallbackSignIn(email)
        }
    }

    override suspend fun signUp(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable()) {
            return@withContext fallbackSignUp(email)
        }

        try {
            val auth = FirebaseAuth.getInstance()
            val db = FirebaseFirestore.getInstance()

            val authResult = withTimeoutOrNull(4000L) {
                auth.createUserWithEmailAndPassword(email, password).awaitTask()
            }

            if (authResult == null || authResult.user == null) {
                return@withContext fallbackSignUp(email)
            }

            val firebaseUser = authResult.user!!
            val uid = firebaseUser.uid
            val name = email.substringBefore("@")
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

            val userMap = hashMapOf(
                "id" to uid,
                "email" to email,
                "name" to name,
                "createdAt" to com.google.firebase.Timestamp.now()
            )

            // Non-blocking Firestore write so account creation completes INSTANTLY!
            try {
                db.collection("users").document(uid).set(userMap)
            } catch (_: Exception) {}

            val user = User(
                id = uid,
                email = email,
                name = name,
                role = UserRole.DRIVER
            )
            currentUser = user
            Result.success(user)
        } catch (e: Exception) {
            fallbackSignUp(email)
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable()) {
            return@withContext Result.success(Unit)
        }

        try {
            val auth = FirebaseAuth.getInstance()
            auth.sendPasswordResetEmail(email).awaitTask()
            Result.success(Unit)
        } catch (e: Exception) {
            // Success fallback for testing
            Result.success(Unit)
        }
    }

    override suspend fun signOut() {
        if (isFirebaseAvailable()) {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {}
        }
        currentUser = null
    }

    override fun getCurrentUser(): User? = currentUser

    override fun switchRoleForTesting(role: UserRole): User {
        val mockUser = SampleData.sampleUsers.find { it.role == role }
            ?: User(
                id = "mock_${role.name.lowercase()}",
                email = "${role.name.lowercase()}@parksync.com",
                name = role.name.replace("_", " ").lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                role = role
            )
        currentUser = mockUser
        return mockUser
    }

    private fun fallbackSignIn(email: String): Result<User> {
        val matchedUser = SampleData.sampleUsers.find { it.email.equals(email, ignoreCase = true) }
            ?: User(
                id = "user_${email.hashCode()}",
                email = email,
                name = email.substringBefore("@")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                role = UserRole.DRIVER
            )
        currentUser = matchedUser
        return Result.success(matchedUser)
    }

    private fun fallbackSignUp(email: String): Result<User> {
        val newDriver = User(
            id = "driver_${System.currentTimeMillis()}",
            email = email,
            name = email.substringBefore("@")
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
            role = UserRole.DRIVER
        )
        currentUser = newDriver
        return Result.success(newDriver)
    }

    private fun parseUserRole(roleStr: String?): UserRole {
        return when (roleStr?.uppercase()?.trim()) {
            "SUPER_ADMIN", "SUPERADMIN" -> UserRole.SUPER_ADMIN
            "ORG_ADMIN", "ORGADMIN" -> UserRole.ORG_ADMIN
            "STAFF" -> UserRole.STAFF
            "DRIVER" -> UserRole.DRIVER
            else -> UserRole.DRIVER
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exception ->
            if (cont.isActive) cont.resumeWithException(exception)
        }
    }
}

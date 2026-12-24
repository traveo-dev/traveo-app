package com.traveo.app.feature.auth.data.remote.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthHelper {

    private val firebaseAuth = FirebaseAuth.getInstance()

    /**
     * Signs in with Email and Password, or creates an account if the user is new.
     */
    suspend fun authenticateWithEmail(
        email: String,
        pass: String
    ): Result<String> {
        return try {
            val authResult = try {
                firebaseAuth.signInWithEmailAndPassword(email, pass).await()
            } catch (e: Exception) {
                firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
            }

            val user = authResult.user ?: return Result.failure(Exception("User is null"))
            val tokenResult = user.getIdToken(true).await()
            val firebaseIdToken = tokenResult.token ?: return Result.failure(Exception("ID Token is null"))

            // Temporary LOG
            Log.d("AUTH", "idToken=$firebaseIdToken")

            Result.success(firebaseIdToken)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
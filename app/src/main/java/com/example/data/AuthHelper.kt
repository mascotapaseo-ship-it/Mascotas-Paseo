package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed class AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult()
    data object Cancelled : AuthResult()
    data class Error(val message: String) : AuthResult()
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result -> cont.resume(result) }
        addOnFailureListener { exc -> cont.resumeWithException(exc) }
        addOnCanceledListener { cont.cancel() }
    }

object AuthHelper {
    private const val TAG = "PaseaCostaAuth"

    fun authStateFlow(auth: FirebaseAuth): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun attemptAutoSignIn(
        context: Context,
        webClientId: String,
        auth: FirebaseAuth
    ): AuthResult {
        if (auth.currentUser != null) {
            return AuthResult.Success(auth.currentUser!!)
        }
        val activity = context.findActivity()
            ?: return AuthResult.Error("No se encontró una actividad activa para iniciar sesión.")
        return try {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleId = GoogleIdTokenCredential.createFrom(credential.data)
                val authCredential = GoogleAuthProvider.getCredential(googleId.idToken, null)
                val authResult = auth.signInWithCredential(authCredential).awaitResult()
                val user = authResult.user
                    ?: return AuthResult.Error("No se pudo obtener la sesión de Firebase.")
                AuthResult.Success(user)
            } else {
                AuthResult.Cancelled
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.d(TAG, "No authorized Google credential cached for auto sign-in", e)
            AuthResult.Cancelled
        } catch (e: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (e: Exception) {
            Log.w(TAG, "Silent auto sign-in skipped", e)
            AuthResult.Cancelled
        }
    }

    suspend fun signInWithGoogleButton(
        context: Context,
        webClientId: String,
        auth: FirebaseAuth
    ): AuthResult {
        val activity = context.findActivity()
            ?: return AuthResult.Error("No se encontró una actividad activa para iniciar sesión.")
        return try {
            val credentialManager = CredentialManager.create(activity)
            val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleId = GoogleIdTokenCredential.createFrom(credential.data)
                val authCredential = GoogleAuthProvider.getCredential(googleId.idToken, null)
                val authResult = auth.signInWithCredential(authCredential).awaitResult()
                val user = authResult.user
                    ?: return AuthResult.Error("No se pudo completar el acceso con Google.")
                AuthResult.Success(user)
            } else {
                AuthResult.Error("Tipo de credencial inesperado.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            AuthResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.e(TAG, "No Google accounts available on device", e)
            AuthResult.Error("No hay cuentas de Google disponibles en este dispositivo.")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google sign-in credential error", e)
            AuthResult.Error("Error al iniciar sesión con Google: ${e.message ?: "intenta de nuevo"}")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected sign-in error", e)
            AuthResult.Error("No se pudo iniciar sesión: ${e.message ?: "error desconocido"}")
        }
    }

    suspend fun signOut(
        context: Context,
        auth: FirebaseAuth,
        onBeforeSignOut: () -> Unit = {}
    ) {
        withContext(NonCancellable) {
            runCatching { onBeforeSignOut() }
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }.onFailure { e ->
                Log.w(TAG, "Failed clearing credential state on sign-out", e)
            }
            auth.signOut()
        }
    }
}

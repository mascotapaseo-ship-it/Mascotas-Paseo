package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

object FirestoreErrorHandler {
    private const val TAG = "PaseaCostaFirestore"

    fun handleFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?,
        auth: FirebaseAuth
    ): String {
        val currentUser = auth.currentUser
        val payload = JSONObject().apply {
            put("error", error.message ?: "Unknown Firestore error")
            put("operationType", operationType.value)
            put("path", path ?: "")
            put("authInfo", JSONObject().apply {
                put("userId", currentUser?.uid ?: "")
                put("email", currentUser?.email ?: "")
                put("emailVerified", currentUser?.isEmailVerified ?: false)
            })
        }
        Log.e(TAG, "Firestore Error: $payload", error)
        return mapToSpanishMessage(error)
    }

    fun mapToSpanishMessage(error: Throwable): String {
        val ffe = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return when (ffe?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Sin permisos para realizar esta operación. Verifica tu sesión."
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Sin conexión con el servidor. Tus cambios se sincronizarán al volver la red."
            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Tu sesión expiró. Vuelve a iniciar sesión con Google."
            FirebaseFirestoreException.Code.INVALID_ARGUMENT ->
                "Los datos ingresados no cumplen el formato permitido."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "El registro solicitado ya no existe."
            else -> ffe?.localizedMessage ?: error.message ?: "Ocurrió un error al sincronizar con la nube."
        }
    }
}

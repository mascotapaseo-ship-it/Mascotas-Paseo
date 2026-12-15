package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

object FirebaseClient {
    private const val TAG = "PaseaCostaFirebase"

    @Volatile
    private var initializedApp = false

    @Volatile
    private var configuredDb: FirebaseFirestore? = null

    @Synchronized
    fun ensureInitialized(context: Context): FirebaseFirestore {
        val appContext = context.applicationContext
        if (!initializedApp) {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            initializedApp = true
        }
        configuredDb?.let { return it }

        val databaseId = appContext.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        runCatching {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                        .build()
                )
                .build()
            db.firestoreSettings = settings
        }.onFailure { err ->
            Log.d(TAG, "Firestore settings already applied or using defaults: ${err.message}")
        }
        configuredDb = db
        return db
    }

    fun auth(): FirebaseAuth = FirebaseAuth.getInstance()
}

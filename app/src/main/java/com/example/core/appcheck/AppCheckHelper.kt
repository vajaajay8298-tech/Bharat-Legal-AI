package com.example.core.appcheck

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun ensureFirebaseApp(context: Context): FirebaseApp? {
    return runCatching {
        val appContext = context.applicationContext ?: context
        val existing = FirebaseApp.getApps(appContext)
        if (existing.isNotEmpty()) {
            existing.first()
        } else {
            FirebaseApp.initializeApp(appContext)
        }
    }.onFailure { e ->
        Log.w(TAG, "FirebaseApp is not initialized or google-services.json is missing.", e)
    }.getOrNull()
}

fun isFirebaseInitialized(context: Context): Boolean = ensureFirebaseApp(context) != null

fun safeFirebaseAuth(context: Context): FirebaseAuth? {
    val app = ensureFirebaseApp(context) ?: return null
    return runCatching { FirebaseAuth.getInstance(app) }
        .onFailure { e -> Log.w(TAG, "FirebaseAuth unavailable.", e) }
        .getOrNull()
}

fun safeFirestore(context: Context): FirebaseFirestore? {
    val app = ensureFirebaseApp(context) ?: return null
    return runCatching {
        val appContext = context.applicationContext ?: context
        val dbId = appContext.getString(R.string.firestore_database_id).trim()
        if (dbId.isNotEmpty()) {
            FirebaseFirestore.getInstance(app, dbId)
        } else {
            FirebaseFirestore.getInstance(app)
        }
    }.onFailure { e -> Log.w(TAG, "FirebaseFirestore unavailable.", e) }
        .getOrNull()
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val firebaseApp = ensureFirebaseApp(context)
        if (firebaseApp == null) {
            Log.w(TAG, "Skipping Firebase App Check setup: FirebaseApp not configured in this build.")
            return
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = firebaseApp.persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Synchronous commit() ensures the debug secret is persisted before provider initialization.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance(firebaseApp).installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance(firebaseApp).installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

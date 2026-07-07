package com.example.nexora.ui.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

suspend fun doGoogleSignIn(context: Context): String? {
    val credentialManager = CredentialManager.create(context)
    
    val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId("388237786820-ekar0q48csif6qrjpigt2la6um8julef.apps.googleusercontent.com")
        .build()

    val request: GetCredentialRequest = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return try {
        val result = credentialManager.getCredential(context, request)
        handleSignIn(result)
    } catch (e: Exception) {
        Log.e("GoogleAuth", "Sign-in failed", e)
        null
    }
}

private fun handleSignIn(result: GetCredentialResponse): String? {
    val credential = result.credential
    if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        try {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            return googleIdTokenCredential.idToken
        } catch (e: Exception) {
            Log.e("GoogleAuth", "Failed to parse Google credential", e)
        }
    }
    return null
}

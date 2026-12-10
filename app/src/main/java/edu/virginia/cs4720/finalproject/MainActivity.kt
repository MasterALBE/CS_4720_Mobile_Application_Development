package edu.virginia.cs4720.finalproject

import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.credentials.ClearCredentialStateRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        credentialManager = CredentialManager.create(this)

        setContent {
            val authViewModel: AuthViewModel = viewModel()
            val scope = rememberCoroutineScope()

            AppNavigation(
                authViewModel = authViewModel,

                onGoogleSignIn = { onAccountSelected ->
                    scope.launch {
                        signInWithGoogle(onAccountSelected)
                    }
                },

                onGoogleSignOut = {
                    scope.launch {
                        signOutGoogle()
                    }
                },

                onManageGoogleAccounts = {
                    scope.launch {
                        signOutGoogle()
                        try {
                            startActivity(Intent(Settings.ACTION_SYNC_SETTINGS))
                        } catch (_: Exception) {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                    }
                }
            )
        }
    }

    private suspend fun signInWithGoogle(onAccountSelected: (String) -> Unit) {

        try {
            val googleOption = GetSignInWithGoogleOption.Builder(
                serverClientId = getString(
                    resources.getIdentifier("default_web_client_id", "string", packageName)
                )
            ).build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val result = credentialManager.getCredential(
                context = this,
                request = request
            )

            val credential = result.credential

            if (
                credential is CustomCredential &&
                credential.type ==
                GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {

                val googleCredential =
                    GoogleIdTokenCredential.createFrom(
                        credential.data
                    )

                // Extract consistent Google account identifier/email
                val accountId = googleCredential.displayName
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: googleCredential.id.substringBefore("@").replace('.', ' ')

                onAccountSelected(accountId)
                Toast.makeText(this, "Signed in as $accountId", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Couldn't get the Google account name. Try again.", Toast.LENGTH_SHORT).show()
            }

        } catch (_: Exception) {
            Toast.makeText(this, "Couldn't get the Google account name. Try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun signOutGoogle() {

        try {
            credentialManager.clearCredentialState(
                ClearCredentialStateRequest()
            )
        } catch (_: Exception) {
        }
    }
}

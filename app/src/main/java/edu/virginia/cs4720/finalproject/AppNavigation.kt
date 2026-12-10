package edu.virginia.cs4720.finalproject

import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    onGoogleSignIn: (onAccountSelected: (String) -> Unit) -> Unit,
    onGoogleSignOut: () -> Unit,
    onManageGoogleAccounts: () -> Unit
) {

    val context = LocalContext.current
    // Current logged in user state
    var currentUser by remember { mutableStateOf<String?>(null) }

    var loginError by remember { mutableStateOf<String?>(null) }

    if (currentUser == null) {

        // Show login screen
        LoginScreen(

            onSubmit = { username, email, password, isSignUp ->
                loginError = null

                if (isSignUp) {

                    authViewModel.signUp(username, email, password) { success, error ->
                        if (success) {
                            currentUser = username
                            Toast.makeText(
                                context,
                                "Account created successfully!",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            loginError = error ?: "Sign up failed."
                        }
                    }

                } else {

                    authViewModel.login(username, password) { success, error ->
                        if (success) {
                            currentUser = username
                            Toast.makeText(
                                context,
                                "Login successful!",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            loginError = error ?: "Login failed."
                        }
                    }
                }
            },

            onGoogleLogin = {
                loginError = null
                onGoogleSignIn { accountName ->
                    currentUser = accountName
                }
            },

            onManageGoogleAccounts = onManageGoogleAccounts,

            onSendResetCode = { resetEmail, onResult ->
                authViewModel.sendResetCode(resetEmail, onResult)
            },

            onResetPassword = { resetEmail, code, newPassword, onResult ->
                authViewModel.resetPassword(resetEmail, code, newPassword, onResult)
            },

            errorMessage = loginError,
            onClearError = { loginError = null }
        )

    } else {

        // Show shopping catalog screen
        CatalogScreen(
            username = currentUser ?: "User",
            onLogout = {
                currentUser = null
                loginError = null
                onGoogleSignOut()
            },
            onDeleteAccount = {
                val deleted = authViewModel.deleteAccount(currentUser ?: "")
                currentUser = null
                loginError = null
                onGoogleSignOut()
                Toast.makeText(
                    context,
                    if (deleted) "Account removed from this device." else "Account data was not found on this device.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}

package edu.virginia.cs4720.finalproject

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    onSubmit: (String, String, String, Boolean) -> Unit,
    onGoogleLogin: () -> Unit,
    onManageGoogleAccounts: () -> Unit,
    onSendResetCode: (String, (Boolean, String?) -> Unit) -> Unit,
    onResetPassword: (String, String, String, (Boolean, String?) -> Unit) -> Unit,
    errorMessage: String? = null,
    onClearError: () -> Unit = {}
) {
    val context = LocalContext.current

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // false = login, true = sign up
    var isSignUp by remember { mutableStateOf(false) }

    // Forgot password dialog state
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotPasswordStep by remember { mutableIntStateOf(1) } // 1 = Enter Email, 2 = Enter Code & New Password
    var resetEmail by remember { mutableStateOf("") }
    var resetCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var resetDialogError by remember { mutableStateOf<String?>(null) }
    var showManageGoogleAccountsConfirmation by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Cosmic Emporium Logo
        Image(
            painter = painterResource(id = R.drawable.mobile_logo),
            contentDescription = "App Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(250.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Title
        Text(
            text = if (isSignUp) "Create Account" else "Welcome Back",
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isSignUp)
                "Create an account to get started"
            else
                "Sign in to continue",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Error Message Banner (if any)
        if (!errorMessage.isNullOrEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Username Field
        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                onClearError()
            },
            label = { Text("Username") },
            textStyle = LocalTextStyle.current.copy(fontSize = 17.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            isError = !errorMessage.isNullOrEmpty() && !isSignUp,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Email Field (Visible when creating an account)
        if (isSignUp) {
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    onClearError()
                },
                label = { Text("Email Address") },
                textStyle = LocalTextStyle.current.copy(fontSize = 17.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Password Field
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                onClearError()
            },
            label = { Text("Password") },
            textStyle = LocalTextStyle.current.copy(fontSize = 17.sp),
            visualTransformation = PasswordVisualTransformation(),
            isError = !errorMessage.isNullOrEmpty() && !isSignUp,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Forgot Password Link (Visible in Login mode)
        if (!isSignUp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(
                    modifier = Modifier.rainbowHoverOutline(),
                    onClick = {
                        resetEmail = username.trim()
                        resetCode = ""
                        newPassword = ""
                        resetDialogError = null
                        forgotPasswordStep = 1
                        showForgotPasswordDialog = true
                    }
                ) {
                    Text(
                        "Forgot Password?",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Submit Button
        Button(
            onClick = {
                onSubmit(username.trim(), email.trim(), password, isSignUp)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .rainbowHoverOutline()
        ) {
            Text(
                if (isSignUp) "Create Account" else "Log In",
                fontSize = 17.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Create Account Secondary Button
        if (!isSignUp) {
            OutlinedButton(
                onClick = {
                    isSignUp = true
                    onClearError()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .rainbowHoverOutline()
            ) {
                Text("Create Account", fontSize = 17.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Text("OR", fontSize = 14.sp)

        Spacer(modifier = Modifier.height(8.dp))

        // Google login button
        OutlinedButton(
            onClick = onGoogleLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .rainbowHoverOutline()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.google_logo),
                    contentDescription = "Google Logo",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Continue with Google", fontSize = 17.sp)
            }
        }

        TextButton(
            onClick = { showManageGoogleAccountsConfirmation = true },
            modifier = Modifier.rainbowHoverOutline()
        ) {
            Text("Manage Google accounts")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Switch between login and registration
        TextButton(
            modifier = Modifier.rainbowHoverOutline(),
            onClick = {
                isSignUp = !isSignUp
                onClearError()
            }
        ) {
            Text(
                if (isSignUp)
                    "Already have an account? Log In"
                else
                    "Don't have an account? Sign Up",
                fontSize = 15.sp
            )
        }
    }

    if (showManageGoogleAccountsConfirmation) {
        AlertDialog(
            onDismissRequest = { showManageGoogleAccountsConfirmation = false },
            title = { Text("Remove Google accounts?") },
            text = {
                Text(
                    "Android account settings will open so you can remove accounts from this device. " +
                        "Removing an account affects other apps on this device too."
                )
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.rainbowHoverOutline(),
                    onClick = {
                        showManageGoogleAccountsConfirmation = false
                        onManageGoogleAccounts()
                    }
                ) {
                    Text("Open settings")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showManageGoogleAccountsConfirmation = false },
                    modifier = Modifier.rainbowHoverOutline()
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Forgot Password Dialog
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Text(
                    if (forgotPasswordStep == 1) "Forgot Password" else "Reset Password",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    if (!resetDialogError.isNullOrEmpty()) {
                        Text(
                            text = resetDialogError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    if (forgotPasswordStep == 1) {
                        Text(
                            "Enter your email address to receive a 6-digit verification code.",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                resetDialogError = null
                            },
                            label = { Text("Email Address") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    } else {
                        Text(
                            "A 6-digit verification code was sent to $resetEmail.",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = resetCode,
                            onValueChange = {
                                resetCode = it
                                resetDialogError = null
                            },
                            label = { Text("6-Digit Code") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                resetDialogError = null
                            },
                            label = { Text("New Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    modifier = Modifier.rainbowHoverOutline(),
                    onClick = {
                        if (forgotPasswordStep == 1) {
                            onSendResetCode(resetEmail) { success, msg ->
                                if (success) {
                                    Toast.makeText(context, msg ?: "Code sent!", Toast.LENGTH_LONG).show()
                                    resetDialogError = null
                                    forgotPasswordStep = 2
                                } else {
                                    resetDialogError = msg ?: "Failed to send code."
                                }
                            }
                        } else {
                            onResetPassword(resetEmail, resetCode, newPassword) { success, msg ->
                                if (success) {
                                    Toast.makeText(context, msg ?: "Password reset successfully!", Toast.LENGTH_LONG).show()
                                    showForgotPasswordDialog = false
                                } else {
                                    resetDialogError = msg ?: "Failed to reset password."
                                }
                            }
                        }
                    }
                ) {
                    Text(if (forgotPasswordStep == 1) "Send Code" else "Reset Password")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showForgotPasswordDialog = false },
                    modifier = Modifier.rainbowHoverOutline()
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

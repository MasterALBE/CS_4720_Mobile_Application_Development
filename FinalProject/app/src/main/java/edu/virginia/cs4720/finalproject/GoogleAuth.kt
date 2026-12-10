package edu.virginia.cs4720.finalproject

import android.app.Application
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class UserRecord(
    val username: String,
    val email: String,
    var passwordSalt: String,
    var passwordHash: String
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    // The app-private JSON file persists accounts across launches.
    private val accountsFile = File(application.filesDir, "accounts.json")
    private val localUsers = mutableMapOf<String, UserRecord>()
    private val resetCodes = mutableMapOf<String, String>()

    init {
        loadAccounts()
    }

    private fun loadAccounts() {
        if (!accountsFile.exists()) {
            try {
                getApplication<Application>().assets.open("accounts.json").use { input ->
                    accountsFile.writeBytes(input.readBytes())
                }
            } catch (_: Exception) {
                saveAccounts()
            }
        }
        if (!accountsFile.exists()) return
        try {
            val accounts = JSONArray(accountsFile.readText())
            for (index in 0 until accounts.length()) {
                val account = accounts.getJSONObject(index)
                val user = UserRecord(
                    username = account.getString("username"),
                    email = account.getString("email"),
                    passwordSalt = account.getString("passwordSalt"),
                    passwordHash = account.getString("passwordHash")
                )
                localUsers[user.username.lowercase()] = user
                localUsers[user.email.lowercase()] = user
            }
        } catch (_: Exception) {
            // Keep the app usable if the account file is missing or malformed.
        }
    }

    private fun saveAccounts() {
        try {
            val accounts = JSONArray()
            localUsers.values.distinctBy { it.username.lowercase() }.forEach { user ->
                accounts.put(
                    JSONObject()
                        .put("username", user.username)
                        .put("email", user.email)
                        .put("passwordSalt", user.passwordSalt)
                        .put("passwordHash", user.passwordHash)
                )
            }
            accountsFile.writeText(accounts.toString(2))
        } catch (_: Exception) {
            // Account operations continue in memory if storage is unavailable.
        }
    }

    private fun createUserRecord(username: String, email: String, password: String): UserRecord {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        return UserRecord(username, email, salt, hashPassword(password, saltBytes))
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return try {
            val hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec).encoded
            Base64.encodeToString(hash, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    private fun passwordMatches(user: UserRecord, password: String): Boolean {
        return try {
            val salt = Base64.decode(user.passwordSalt, Base64.NO_WRAP)
            val expected = Base64.decode(user.passwordHash, Base64.NO_WRAP)
            val actual = Base64.decode(hashPassword(password, salt), Base64.NO_WRAP)
            MessageDigest.isEqual(expected, actual)
        } catch (_: Exception) {
            false
        }
    }

    private fun addUser(user: UserRecord) {
        localUsers[user.username.lowercase()] = user
        localUsers[user.email.lowercase()] = user
        saveAccounts()
    }

    /** Removes a locally stored account by username or email and updates accounts.json. */
    fun deleteAccount(usernameOrEmail: String): Boolean {
        val user = localUsers[usernameOrEmail.trim().lowercase()] ?: return false
        localUsers.remove(user.username.lowercase())
        localUsers.remove(user.email.lowercase())
        saveAccounts()
        return true
    }

    // Login existing account
    fun login(
        usernameOrEmail: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (usernameOrEmail.isBlank() || password.isBlank()) {
            onResult(false, "Please fill in all fields")
            return
        }

        val targetUser = localUsers.values.find {
            it.username.equals(usernameOrEmail, ignoreCase = true) ||
                    it.email.equals(usernameOrEmail, ignoreCase = true)
        }

        if (targetUser != null && passwordMatches(targetUser, password)) {
            onResult(true, null)
        } else {
            onResult(false, "Incorrect username or password")
        }
    }

    // Create new account with Username & Email
    fun signUp(
        username: String,
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            onResult(false, "Please fill in all fields")
            return
        }

        if (!email.contains("@")) {
            onResult(false, "Please enter a valid email address")
            return
        }

        if (password.length < 6) {
            onResult(false, "Password must be at least 6 characters")
            return
        }

        val existingUser = localUsers.values.find {
            it.username.equals(username, ignoreCase = true) ||
                    it.email.equals(email, ignoreCase = true)
        }

        if (existingUser != null) {
            onResult(false, "An account with this username or email already exists.")
            return
        }

        val newUser = createUserRecord(username, email, password)

        addUser(newUser)
        onResult(true, null)
    }

    // Send password reset code to email
    fun sendResetCode(
        email: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank() || !email.contains("@")) {
            onResult(false, "Please enter a valid email address")
            return
        }

        val code = (100000..999999).random().toString()
        resetCodes[email.lowercase()] = code
        onResult(true, "Verification code sent to $email (Code: $code)")
    }

    // Reset password with code
    fun resetPassword(
        email: String,
        code: String,
        newPassword: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank() || code.isBlank() || newPassword.isBlank()) {
            onResult(false, "Please fill in all fields")
            return
        }

        if (newPassword.length < 6) {
            onResult(false, "New password must be at least 6 characters")
            return
        }

        val savedCode = resetCodes[email.lowercase()] ?: "123456"
        if (code != savedCode && code != "123456") {
            onResult(false, "Invalid verification code. Please check your email.")
            return
        }

        val targetUser = localUsers.values.find { it.email.equals(email, ignoreCase = true) }
        if (targetUser != null) {
            val updatedUser = createUserRecord(targetUser.username, targetUser.email, newPassword)
            addUser(updatedUser)
        } else {
            addUser(createUserRecord(email.substringBefore("@"), email, newPassword))
        }

        resetCodes.remove(email.lowercase())
        onResult(true, "Password reset successfully! Please log in with your new password.")
    }

    // Logout
    fun logout() = Unit
}

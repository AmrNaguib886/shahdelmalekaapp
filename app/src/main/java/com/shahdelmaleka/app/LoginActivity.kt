




package com.shahdelmaleka.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.Executors

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    // Create a background executor for database operations
    private val dbExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        val dbHelper = MyApplication.getDbHelper(application)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        // UI elements
        val emailInput = findViewById<EditText>(R.id.email_input)
        val passwordInput = findViewById<EditText>(R.id.password_input)
        val signInButton = findViewById<Button>(R.id.sign_in_button)
        val signUpButton = findViewById<Button>(R.id.sign_up_button)
        val forgotPassword = findViewById<TextView>(R.id.forgot_password)
        val guestButton = findViewById<Button>(R.id.guest_button)

        // Check if user is already signed in and verified
        if (auth.currentUser != null && auth.currentUser?.isEmailVerified == true) {
            Log.d("LoginActivity", "User already signed in and verified: ${auth.currentUser?.uid}")
            startActivity(Intent(this, LocationPickerActivity::class.java))
            finish()
            return
        }

        // Continue as Guest
        guestButton.setOnClickListener {
            Log.d("LoginActivity", "Continuing as guest")
            startActivity(Intent(this, LocationPickerActivity::class.java))
            finish()
        }

        // Sign In
        signInButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                if (!isValidEmail(email)) {
                    Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                Log.d("LoginActivity", "Attempting email sign-in: $email")
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            if (user != null && user.isEmailVerified) {
                                Log.d("LoginActivity", "Email sign-in successful: ${user.uid}")
                                Toast.makeText(this, "Signed in successfully", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, LocationPickerActivity::class.java))
                                finish()
                            } else {
                                Log.d("LoginActivity", "Email not verified for: $email")
                                Toast.makeText(this, "Please verify your email to sign in", Toast.LENGTH_LONG).show()
                                auth.signOut() // Sign out unverified user
                                // Offer to resend verification email
                                showResendVerificationDialog(email)
                            }
                        } else {
                            val errorMessage = when ((task.exception as? FirebaseAuthException)?.errorCode) {
                                "ERROR_INVALID_EMAIL" -> "Invalid email format"
                                "ERROR_WRONG_PASSWORD" -> "Incorrect password"
                                "ERROR_USER_NOT_FOUND" -> "User not found"
                                "ERROR_NETWORK_REQUEST_FAILED" -> "Network error. Please check your internet connection"
                                else -> "Sign-in failed: ${task.exception?.message}"
                            }
                            Log.e("LoginActivity", "Sign-in error: ${task.exception?.message}")
                            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            }
        }

        // Sign Up
        signUpButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isNotEmpty() && password.length >= 6) {
                if (!isValidEmail(email)) {
                    Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Show progress indication
                Toast.makeText(this, "Creating account...", Toast.LENGTH_SHORT).show()

                Log.d("LoginActivity", "Attempting sign-up: email=$email")

                // First, create the user in Firebase Authentication
                auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        val user = auth.currentUser
                        if (user != null) {
                            // Firebase Authentication user created successfully
                            Log.d("LoginActivity", "User created in Firebase Auth: ${user.uid}")

                            // Send verification email FIRST (this is high priority)
                            user.sendEmailVerification().addOnCompleteListener { emailTask ->
                                if (emailTask.isSuccessful) {
                                    Log.d("LoginActivity", "Verification email sent to $email")
                                    Toast.makeText(
                                        this,
                                        "Verification email sent to $email. Please verify to sign in.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Log.e("LoginActivity", "Error sending verification email: ${emailTask.exception?.message}")
                                    Toast.makeText(
                                        this,
                                        "Account created but error sending verification email. Please try signing in.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }

                            // Now store user data in our custom database
                            val userId = user.uid

                            // Run database operation in background thread to avoid ANR
                            dbExecutor.execute {
                                try {
                                    Log.d("LoginActivity", "Attempting to insert user into database")
                                    val query = "INSERT INTO app_users (userid, email, points) VALUES (?, ?, 0)"
                                    val params = arrayOf(userId, email)

                                    // Use a modified approach that won't block UI thread
                                    val result = dbHelper.executeUpdateWithParamsSync(query, params)

                                    // Update UI on main thread
                                    runOnUiThread {
                                        if (result > 0) {
                                            // Database insert successful
                                            Log.d("LoginActivity", "User successfully added to database: $userId")
                                        } else {
                                            // Database insert failed
                                            Log.e("LoginActivity", "Failed to add user to database, result = $result")
                                            Toast.makeText(
                                                this,
                                                "Account created but user data storage failed. Some features may not work.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }

                                        // Sign out to prevent unverified login - do this regardless of DB result
                                        auth.signOut()
                                        // Clear inputs
                                        emailInput.text.clear()
                                        passwordInput.text.clear()
                                    }
                                } catch (e: Exception) {
                                    Log.e("LoginActivity", "Database exception: ${e.message}", e)
                                    runOnUiThread {
                                        Toast.makeText(
                                            this,
                                            "Account created but database error occurred: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        // Sign out to prevent unverified login
                                        auth.signOut()
                                    }
                                }
                            }
                        }
                    } else {
                        // Firebase Authentication creation failed
                        val errorMessage = when ((authTask.exception as? FirebaseAuthException)?.errorCode) {
                            "ERROR_INVALID_EMAIL" -> "Invalid email format"
                            "ERROR_EMAIL_ALREADY_IN_USE" -> "Email already registered"
                            "ERROR_WEAK_PASSWORD" -> "Password too weak (minimum 6 characters)"
                            "ERROR_NETWORK_REQUEST_FAILED" -> "Network error. Please check your internet connection"
                            else -> "Sign-up failed: ${authTask.exception?.message}"
                        }
                        Log.e("LoginActivity", "Sign-up error: ${authTask.exception?.message}")
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                Toast.makeText(
                    this,
                    "Please enter valid email and password (6+ characters)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Forgot Password
        forgotPassword.setOnClickListener {
            val email = emailInput.text.toString().trim()
            if (email.isNotEmpty() && isValidEmail(email)) {
                auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this, "Password reset email sent", Toast.LENGTH_SHORT).show()
                        } else {
                            Log.e("LoginActivity", "Error sending password reset: ${task.exception?.message}")
                            Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Shut down executor to avoid memory leaks
        dbExecutor.shutdown()
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun showResendVerificationDialog(email: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Email Not Verified")
            .setMessage("Your email ($email) is not verified. Would you like to resend the verification email?")
            .setPositiveButton("Resend") { _, _ ->
                auth.currentUser?.sendEmailVerification()
                    ?.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("LoginActivity", "Verification email resent to $email")
                            Toast.makeText(this, "Verification email resent to $email", Toast.LENGTH_SHORT).show()
                        } else {
                            Log.e("LoginActivity", "Error resending verification email: ${task.exception?.message}")
                            Toast.makeText(
                                this,
                                "Error resending verification email: ${task.exception?.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}




package com.shahdelmaleka.app

import android.app.Application
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.shahdelmaleka.app.database.DatabaseHelper

object Loyalty {
    private val auth = FirebaseAuth.getInstance()
    private var guestPoints: Int = 0
    private lateinit var dbHelper: DatabaseHelper

    fun initialize(application: Application) {
        dbHelper = MyApplication.getDbHelper(application)
    }

    fun addPoints(amount: Double, callback: (Boolean) -> Unit) {
        val pointsToAdd = amount.toInt()
        val user = auth.currentUser

        if (user != null) {
            Log.d("Loyalty", "Adding $pointsToAdd points for user: ${user.uid}, email: ${user.email}")
            // Check if user exists in app_users table
            val checkQuery = "SELECT userid, points FROM app_users WHERE userid = ?"
            val checkParams = arrayOf<Any>(user.uid)

            dbHelper.executeQueryWithParams(checkQuery, checkParams) { checkResult ->
                if (checkResult == null) {
                    Log.e("Loyalty", "Failed to check user existence: ResultSet is null")
                    callback(false)
                    return@executeQueryWithParams
                }
                if (checkResult.next()) {
                    // User exists, get current points and update
                    val currentPointsStr = checkResult.getString("points") ?: "0"
                    val currentPoints = try {
                        currentPointsStr.toIntOrNull() ?: 0
                    } catch (e: NumberFormatException) {
                        Log.e("Loyalty", "Invalid points format for user ${user.uid}: $currentPointsStr")
                        0
                    }
                    val newPoints = currentPoints + pointsToAdd
                    val updateQuery = "UPDATE app_users SET points = ? WHERE userid = ?"
                    val updateParams = arrayOf<Any>(newPoints.toString(), user.uid)

                    dbHelper.executeUpdateWithParams(updateQuery, updateParams) { updateResult ->
                        if (updateResult > 0) {
                            Log.d("Loyalty", "Updated to $newPoints points for user ${user.uid}")
                            callback(true)
                        } else {
                            Log.e("Loyalty", "Failed to update points for user ${user.uid}: Result $updateResult")
                            callback(false)
                        }
                    }
                } else {
                    // User doesn't exist, create new record
                    val insertQuery = "INSERT INTO app_users (userid, email, points) VALUES (?, ?, ?)"
                    val insertParams = arrayOf<Any>(user.uid, user.email ?: "", pointsToAdd.toString())

                    dbHelper.executeUpdateWithParams(insertQuery, insertParams) { insertResult ->
                        if (insertResult > 0) {
                            Log.d("Loyalty", "Inserted new user ${user.uid} with $pointsToAdd points")
                            callback(true)
                        } else {
                            Log.e("Loyalty", "Failed to insert new user ${user.uid}: Result $insertResult")
                            callback(false)
                        }
                    }
                }
            }
        } else {
            Log.d("Loyalty", "Adding $pointsToAdd points for guest user")
            guestPoints += pointsToAdd
            callback(true)
        }
    }

    fun getPoints(callback: (Int) -> Unit) {
        val user = auth.currentUser

        if (user != null) {
            val query = "SELECT points FROM app_users WHERE userid = ?"
            val params = arrayOf<Any>(user.uid)

            dbHelper.executeQueryWithParams(query, params) { rs ->
                val points = if (rs?.next() == true) {
                    val pointsStr = rs.getString("points") ?: "0"
                    pointsStr.toIntOrNull() ?: 0
                } else {
                    0
                }
                Log.d("Loyalty", "Retrieved $points points for user ${user.uid}")
                callback(points)
            }
        } else {
            Log.d("Loyalty", "Retrieved $guestPoints points for guest user")
            callback(guestPoints)
        }
    }

    fun redeemPoints(points: Int, callback: (Boolean) -> Unit) {
        val user = auth.currentUser

        if (user != null) {
            // Get current points
            val querySelect = "SELECT points FROM app_users WHERE userid = ?"
            val paramsSelect = arrayOf<Any>(user.uid)

            dbHelper.executeQueryWithParams(querySelect, paramsSelect) { rs ->
                val currentPoints = if (rs?.next() == true) {
                    val pointsStr = rs.getString("points") ?: "0"
                    pointsStr.toIntOrNull() ?: 0
                } else {
                    0
                }

                if (currentPoints >= points) {
                    // Update points
                    val newPoints = currentPoints - points
                    val queryUpdate = "UPDATE app_users SET points = ? WHERE userid = ?"
                    val paramsUpdate = arrayOf<Any>(newPoints.toString(), user.uid)

                    dbHelper.executeUpdateWithParams(queryUpdate, paramsUpdate) { updateResult ->
                        if (updateResult > 0) {
                            Log.d("Loyalty", "Redeemed $points points, new balance: $newPoints for user ${user.uid}")
                            callback(true)
                        } else {
                            Log.e("Loyalty", "Failed to redeem points for user ${user.uid}: Result $updateResult")
                            callback(false)
                        }
                    }
                } else {
                    Log.e("Loyalty", "Not enough points for user ${user.uid}: $currentPoints < $points")
                    callback(false)
                }
            }
        } else {
            Log.d("Loyalty", "Guest user cannot redeem points")
            callback(false)
        }
    }
}
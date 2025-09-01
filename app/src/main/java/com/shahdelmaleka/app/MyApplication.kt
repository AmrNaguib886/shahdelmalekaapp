


package com.shahdelmaleka.app

import android.app.Application
import android.util.Log
import com.shahdelmaleka.app.database.DatabaseHelper

class MyApplication : Application() {
    companion object {
        private const val TAG = "MyApplication"
        private var selectedBranchName: String? = null
        private var selectedBranchPhone: String? = null

        fun getDbHelper(application: Application): DatabaseHelper {
            val app = application as? MyApplication
                ?: throw IllegalArgumentException("Application must be MyApplication")
            return DatabaseHelper.getInstance()
        }



    fun setSelectedBranch(name: String?, phone: String?) {
        selectedBranchName = name
        selectedBranchPhone = phone
    }

    fun getSelectedBranchName(): String? = selectedBranchName
    fun getSelectedBranchPhone(): String? = selectedBranchPhone
    fun clearSelectedBranch() {
        selectedBranchName = null
        selectedBranchPhone = null
    }
    }

    override fun onCreate() {
        super.onCreate()
        // Initialize database connection
        try {
            Log.d(TAG, "Initializing database connection")
            DatabaseHelper.initialize(
                BuildConfig.DB_HOST,  // host
                BuildConfig.DB_PORT,            // port
                BuildConfig.DB_NAME, // dbName
                BuildConfig.DB_USER,           // user
                BuildConfig.DB_PASS        // password
            )
            Log.d(TAG, "Database initialization completed")
            // Initialize Loyalty
            Loyalty.initialize(this)
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing database: ${e.message}")
            e.printStackTrace()
        }
    }

}
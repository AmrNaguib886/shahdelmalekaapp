package com.shahdelmaleka.app.database

import android.os.AsyncTask
import android.util.Log
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Statement

class DatabaseHelper private constructor(
    private val host: String,
    private val port: Int,
    private val dbName: String,
    private val user: String,
    private val password: String,
) {
    private var connection: Connection? = null

    companion object {
        private var instance: DatabaseHelper? = null
        private const val TAG = "DatabaseHelper"

        fun initialize(host: String, port: Int, dbName: String, user: String, password: String) {
            if (instance == null) {
                instance = DatabaseHelper(host, port, dbName, user, password)
                instance?.connect { success ->
                    Log.d(TAG, "Initial connection attempt result: $success")
                }
            }
        }

        fun getInstance(): DatabaseHelper {
            if (instance == null) {
                throw IllegalStateException("DatabaseHelper not initialized")
            }
            return instance!!
        }
    }

    private fun getConnectionUrl(): String {
        return "jdbc:jtds:sqlserver://$host:$port/$dbName;user=$user;password=$password;encrypt=false;useUnicode=true;characterEncoding=UTF-8"
    }

    fun connect(callback: (Boolean) -> Unit) {
        object : AsyncTask<Void, Void, Boolean>() {
            override fun doInBackground(vararg params: Void?): Boolean {
                return try {
                    // Load the jTDS driver
                    Class.forName("net.sourceforge.jtds.jdbc.Driver")

                    // Fixed connection URL format for jTDS
                    val connectionUrl = getConnectionUrl()

                    Log.d(TAG, "Attempting connection with URL: $connectionUrl")

                    // Close existing connection if open
                    try {
                        if (connection != null && !connection!!.isClosed) {
                            connection!!.close()
                            Log.d(TAG, "Closed existing connection")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error closing existing connection: ${e.message}")
                    }

                    // Create new connection
                    connection = DriverManager.getConnection(connectionUrl)
                    Log.d(TAG, "Connected to SQL Server database")
                    true
                } catch (e: Exception) {
                    Log.e(TAG, "Connection failed: ${e.message}")
                    e.printStackTrace()
                    false
                }
            }

            override fun onPostExecute(result: Boolean) {
                if (!result) {
                    Log.e(TAG, "Failed to connect to the database. Check credentials, network, or server settings.")
                }
                callback(result)
            }
        }.execute()
    }

    /**
     * Establishes a connection synchronously
     * WARNING: This method blocks the calling thread until the database operation completes.
     * DO NOT call this method on the main/UI thread.
     *
     * @return true if connection successful, false otherwise
     */
    fun connectSync(): Boolean {
        return try {
            // Load the jTDS driver
            Class.forName("net.sourceforge.jtds.jdbc.Driver")

            // Fixed connection URL format for jTDS
            val connectionUrl = getConnectionUrl()

            Log.d(TAG, "Attempting synchronous connection with URL: $connectionUrl")

            // Close existing connection if open
            try {
                if (connection != null && !connection!!.isClosed) {
                    connection!!.close()
                    Log.d(TAG, "Closed existing connection")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error closing existing connection: ${e.message}")
            }

            // Create new connection
            connection = DriverManager.getConnection(connectionUrl)
            Log.d(TAG, "Connected to SQL Server database synchronously")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Synchronous connection failed: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    // Basic executeQuery method with no parameters
    fun executeQuery(query: String, callback: (ResultSet?) -> Unit) {
        executeQueryWithParams(query, arrayOf(), callback)
    }

    // ExecuteQuery with parameters
    fun executeQueryWithParams(query: String, params: Array<Any>, callback: (ResultSet?) -> Unit) {
        object : AsyncTask<Void, Void, ResultSet?>() {
            override fun doInBackground(vararg voids: Void?): ResultSet? {
                return try {
                    if (connection == null || connection?.isClosed == true) {
                        Log.d(TAG, "Connection is null or closed, reconnecting...")
                        val connectionUrl = getConnectionUrl()
                        connection = DriverManager.getConnection(connectionUrl)
                    }

                    val preparedStatement: PreparedStatement = connection!!.prepareStatement(query)

                    // Set parameters if any
                    params.forEachIndexed { index, param ->
                        when (param) {
                            is String -> preparedStatement.setString(index + 1, param)
                            is Int -> preparedStatement.setInt(index + 1, param)
                            is Double -> preparedStatement.setDouble(index + 1, param)
                            is Boolean -> preparedStatement.setBoolean(index + 1, param)
                            else -> preparedStatement.setObject(index + 1, param)
                        }
                    }

                    Log.d(TAG, "Executing query: $query with ${params.size} parameters")
                    preparedStatement.executeQuery()
                } catch (e: Exception) {
                    Log.e(TAG, "Query failed: ${e.message}")
                    e.printStackTrace()
                    null
                }
            }

            override fun onPostExecute(result: ResultSet?) {
                if (result == null) {
                    Log.e(TAG, "Query returned null result")
                }
                callback(result)
            }
        }.execute()
    }

// Add this new method to your DatabaseHelper class

    /**
     * Executes a query and processes the ResultSet completely in background thread
     * Returns a list of maps containing the row data
     */
    fun executeQueryAndProcessRows(query: String, params: Array<Any>, callback: (List<Map<String, Any?>>?) -> Unit) {
        object : AsyncTask<Void, Void, List<Map<String, Any?>>?>() {
            override fun doInBackground(vararg voids: Void?): List<Map<String, Any?>>? {
                return try {
                    if (connection == null || connection?.isClosed == true) {
                        Log.d(TAG, "Connection is null or closed, reconnecting...")
                        val connectionUrl = getConnectionUrl()
                        connection = DriverManager.getConnection(connectionUrl)
                    }

                    val preparedStatement: PreparedStatement = connection!!.prepareStatement(query)

                    // Set parameters if any
                    params.forEachIndexed { index, param ->
                        when (param) {
                            is String -> preparedStatement.setString(index + 1, param)
                            is Int -> preparedStatement.setInt(index + 1, param)
                            is Double -> preparedStatement.setDouble(index + 1, param)
                            is Boolean -> preparedStatement.setBoolean(index + 1, param)
                            else -> preparedStatement.setObject(index + 1, param)
                        }
                    }

                    Log.d(TAG, "Executing query: $query with ${params.size} parameters")
                    val resultSet = preparedStatement.executeQuery()

                    // Process all rows in background thread
                    val rows = mutableListOf<Map<String, Any?>>()
                    val metaData = resultSet.metaData
                    val columnCount = metaData.columnCount

                    while (resultSet.next()) {
                        val row = mutableMapOf<String, Any?>()
                        for (i in 1..columnCount) {
                            val columnName = metaData.getColumnName(i)
                            val value = resultSet.getObject(i)
                            row[columnName] = value
                        }
                        rows.add(row)
                    }

                    resultSet.close()
                    preparedStatement.close()

                    Log.d(TAG, "Processed ${rows.size} rows")
                    rows

                } catch (e: Exception) {
                    Log.e(TAG, "Query failed: ${e.message}")
                    e.printStackTrace()
                    null
                }
            }

            override fun onPostExecute(result: List<Map<String, Any?>>?) {
                if (result == null) {
                    Log.e(TAG, "Query returned null result")
                }
                callback(result)
            }
        }.execute()
    }

    /**
     * Executes a prepared statement update query (INSERT, UPDATE, DELETE) with parameters.
     *
     * @param query SQL update query with parameter placeholders (?)
     * @param params Array of parameters to bind to the query
     * @param callback Function to call with the number of rows affected (-1 on error)
     */
    fun executeUpdateWithParams(query: String, params: Array<out Any?>, callback: (Int) -> Unit) {
        object : AsyncTask<Void, Void, Int>() {
            override fun doInBackground(vararg voids: Void?): Int {
                return try {
                    if (connection == null || connection?.isClosed == true) {
                        Log.d(TAG, "Connection is null or closed, reconnecting...")
                        val connectionUrl = getConnectionUrl()
                        connection = DriverManager.getConnection(connectionUrl)
                    }

                    val preparedStatement: PreparedStatement = connection!!.prepareStatement(query)

                    // Set parameters if any
                    params.forEachIndexed { index, param ->
                        when (param) {
                            is String -> preparedStatement.setString(index + 1, param)
                            is Int -> preparedStatement.setInt(index + 1, param)
                            is Double -> preparedStatement.setDouble(index + 1, param)
                            is Boolean -> preparedStatement.setBoolean(index + 1, param)
                            is Float -> preparedStatement.setFloat(index + 1, param)
                            else -> preparedStatement.setObject(index + 1, param)
                        }
                    }

                    Log.d(TAG, "Executing update: $query with ${params.size} parameters")
                    preparedStatement.executeUpdate()
                } catch (e: Exception) {
                    Log.e(TAG, "Update failed: ${e.message}")
                    e.printStackTrace()
                    -1
                }
            }

            override fun onPostExecute(result: Int) {
                callback(result)
            }
        }.execute()
    }

    fun executeUpdate(query: String, callback: (Int) -> Unit) {
        object : AsyncTask<Void, Void, Int>() {
            override fun doInBackground(vararg params: Void?): Int {
                return try {
                    val statement = connection!!.createStatement()
                    statement.executeUpdate(query)
                } catch (e: Exception) {
                    Log.e(TAG, "Update failed: ${e.message}")
                    e.printStackTrace()
                    -1
                }
            }

            override fun onPostExecute(result: Int) {
                callback(result)
            }
        }.execute()
    }

    /**
     * Executes an update query synchronously with detailed error reporting.
     * WARNING: This method blocks the calling thread until the database operation completes.
     * DO NOT call this method on the main/UI thread.
     *
     * @param query SQL update query to execute
     * @return Number of rows affected, or -1 if an error occurred
     */
    fun executeUpdateSync(query: String): Int {
        var result = -1

        try {
            // Ensure connection is available
            if (connection == null || connection?.isClosed == true) {
                Log.d(TAG, "Connection is null or closed, reconnecting...")
                val connectionUrl = getConnectionUrl()
                connection = DriverManager.getConnection(connectionUrl)
                Log.d(TAG, "Reconnected to database in executeUpdateSync")
            }

            // Execute the query
            val statement = connection!!.createStatement()
            result = statement.executeUpdate(query)
            Log.d(TAG, "Executed synchronous update: $query, result: $result")

        } catch (e: Exception) {
            Log.e(TAG, "Synchronous update failed: ${e.message}")
            Log.e(TAG, "Query that failed: $query")
            e.printStackTrace()
            result = -1
        }

        return result
    }

    /**
     * Executes a prepared statement update query synchronously with parameters.
     * WARNING: This method blocks the calling thread until the database operation completes.
     * DO NOT call this method on the main/UI thread.
     *
     * @param query SQL update query with parameter placeholders (?)
     * @param params Array of parameters to bind to the query
     * @return Number of rows affected, or -1 if an error occurred
     */
    fun executeUpdateWithParamsSync(query: String, params: Array<Any>): Int {
        var result = -1

        try {
            // Ensure connection is available
            if (connection == null || connection?.isClosed == true) {
                Log.d(TAG, "Connection is null or closed, reconnecting...")
                val connectionUrl = getConnectionUrl()
                connection = DriverManager.getConnection(connectionUrl)
                Log.d(TAG, "Reconnected to database in executeUpdateWithParamsSync")
            }

            val preparedStatement: PreparedStatement = connection!!.prepareStatement(query)

            // Set parameters if any
            params.forEachIndexed { index, param ->
                when (param) {
                    is String -> preparedStatement.setString(index + 1, param)
                    is Int -> preparedStatement.setInt(index + 1, param)
                    is Double -> preparedStatement.setDouble(index + 1, param)
                    is Boolean -> preparedStatement.setBoolean(index + 1, param)
                    is Float -> preparedStatement.setFloat(index + 1, param)
                    else -> preparedStatement.setObject(index + 1, param)
                }
            }

            Log.d(TAG, "Executing synchronous update with params: $query")
            result = preparedStatement.executeUpdate()
            Log.d(TAG, "Executed synchronous update with params, result: $result")

        } catch (e: Exception) {
            Log.e(TAG, "Synchronous update with params failed: ${e.message}")
            Log.e(TAG, "Query that failed: $query")
            e.printStackTrace()
            result = -1
        }

        return result
    }

    /**
     * Executes an insert statement and returns the generated ID.
     * This method properly handles the SQL Server identity retrieval.
     *
     * @param query SQL insert query to execute
     * @return The generated ID, or -1 if the operation failed
     */
    fun executeInsertAndGetId(query: String): Long {
        try {
            // Ensure connection is available
            if (connection == null || connection?.isClosed == true) {
                Log.d(TAG, "Connection is null or closed, reconnecting...")
                val connectionUrl = getConnectionUrl()
                connection = DriverManager.getConnection(connectionUrl)
                Log.d(TAG, "Reconnected to database in executeInsertAndGetId")
            }

            // Create a statement that returns generated keys
            val statement = connection!!.createStatement()
            statement.executeUpdate(query, Statement.RETURN_GENERATED_KEYS)

            // Get the generated ID
            val generatedKeys = statement.generatedKeys
            if (generatedKeys.next()) {
                val id = generatedKeys.getLong(1)
                Log.d(TAG, "Insert successful, generated ID: $id")
                return id
            } else {
                Log.e(TAG, "Insert successful but no ID was generated")
                return -1
            }
        } catch (e: Exception) {
            Log.e(TAG, "Insert failed: ${e.message}")
            Log.e(TAG, "Query that failed: $query")
            e.printStackTrace()
            return -1
        }
    }

    /**
     * Executes a prepared statement insert and returns the generated ID.
     * This method properly handles the SQL Server identity retrieval.
     *
     * @param query SQL insert query with parameter placeholders (?)
     * @param params Array of parameters to bind to the query
     * @return The generated ID, or -1 if the operation failed
     */
    fun executeInsertWithParamsAndGetId(query: String, params: Array<Any>): Long {
        try {
            // Ensure connection is available
            if (connection == null || connection?.isClosed == true) {
                Log.d(TAG, "Connection is null or closed, reconnecting...")
                val connectionUrl = getConnectionUrl()
                connection = DriverManager.getConnection(connectionUrl)
                Log.d(TAG, "Reconnected to database in executeInsertWithParamsAndGetId")
            }

            // Create a prepared statement that returns generated keys
            val preparedStatement: PreparedStatement = connection!!.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)

            // Set parameters if any
            params.forEachIndexed { index, param ->
                when (param) {
                    is String -> preparedStatement.setString(index + 1, param)
                    is Int -> preparedStatement.setInt(index + 1, param)
                    is Double -> preparedStatement.setDouble(index + 1, param)
                    is Boolean -> preparedStatement.setBoolean(index + 1, param)
                    is Float -> preparedStatement.setFloat(index + 1, param)
                    else -> preparedStatement.setObject(index + 1, param)
                }
            }

            Log.d(TAG, "Executing insert with params: $query")
            preparedStatement.executeUpdate()

            // Get the generated ID
            val generatedKeys = preparedStatement.generatedKeys
            if (generatedKeys.next()) {
                val id = generatedKeys.getLong(1)
                Log.d(TAG, "Insert successful, generated ID: $id")
                return id
            } else {
                Log.e(TAG, "Insert successful but no ID was generated")
                return -1
            }
        } catch (e: Exception) {
            Log.e(TAG, "Insert with params failed: ${e.message}")
            Log.e(TAG, "Query that failed: $query")
            e.printStackTrace()
            return -1
        }
    }

    fun close() {
        try {
            connection?.close()
            Log.d(TAG, "Connection closed")
        } catch (e: Exception) {
            Log.e(TAG, "Error closing connection: ${e.message}")
        }
    }
}



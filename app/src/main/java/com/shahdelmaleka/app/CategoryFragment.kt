package com.shahdelmaleka.app

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shahdelmaleka.app.database.DatabaseHelper

class CategoryFragment : Fragment() {
    private val TAG = "CategoryFragment"

    companion object {
        private const val ARG_CATEGORY = "category"

        fun newInstance(category: String): CategoryFragment {
            return CategoryFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CATEGORY, category)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_category, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.category_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val category = arguments?.getString(ARG_CATEGORY) ?: ""
        Log.d(TAG, "Fetching menu items for category: $category")

        // Show loading indicator if you have one
        // loadingIndicator.visibility = View.VISIBLE

        fetchMenuItems(category) { menuItems ->
            // Hide loading indicator
            // loadingIndicator.visibility = View.GONE

            Log.d(TAG, "Fetched ${menuItems.size} menu items for category: $category")
            if (menuItems.isEmpty()) {
                Log.w(TAG, "No menu items found for category: $category")
            } else {
                activity?.runOnUiThread {
                    val adapter = MenuAdapter(menuItems)
                    recyclerView.adapter = adapter
                }
            }
        }

        return view
    }

    private fun fetchMenuItems(category: String, callback: (List<MenuItem>) -> Unit) {
        val dbHelper = MyApplication.getDbHelper(requireActivity().application)

        // Using parameterized query for security and correctness
        val query = "SELECT ProductID, ProductName, SalePrice, GroupName FROM PriceList WHERE GroupName = ?"

        dbHelper.executeQueryWithParams(query, arrayOf(category)) { resultSet ->
            val menuItems = mutableListOf<MenuItem>()

            try {
                if (resultSet == null) {
                    Log.e(TAG, "ResultSet is null for category: $category")
                    callback(menuItems)
                    return@executeQueryWithParams
                }

                while (resultSet.next()) {
                    try {
                        val productId = resultSet.getString("ProductID") ?: ""
                        val productName = resultSet.getString("ProductName") ?: ""
                        val salePrice = resultSet.getDouble("SalePrice")
                        val groupName = resultSet.getString("GroupName") ?: ""

                        Log.d(TAG, "Found item: $productName, $salePrice, $groupName")

                        menuItems.add(
                            MenuItem(
                                ProductID = productId,
                                ProductName = productName,
                                SalePrice = salePrice,
                                GroupName = groupName
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing result row: ${e.message}")
                        e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error processing result set: ${e.message}")
                e.printStackTrace()
            }

            Log.d(TAG, "Total items found: ${menuItems.size}")
            callback(menuItems)
        }
    }
}
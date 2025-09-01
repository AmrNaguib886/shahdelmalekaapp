package com.shahdelmaleka.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import android.net.Uri
import com.shahdelmaleka.app.database.DatabaseHelper
import com.shahdelmaleka.app.MyApplication

class MenuActivity : BaseActivity() {
    private val TAG = "MenuActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)
        val dbHelper = MyApplication.getDbHelper(application)

        val branchName = intent.getStringExtra("BRANCH_NAME") ?: MyApplication.getSelectedBranchName() ?: "Unknown Branch"
        val branchPhone = intent.getStringExtra("BRANCH_PHONE") ?: MyApplication.getSelectedBranchPhone() ?: "tel:+201553087000"
        val branchTextView = findViewById<TextView>(R.id.menu_title)
        branchTextView.text = "Menu - $branchName"

        val tabLayout = findViewById<TabLayout>(R.id.category_tabs)
        val viewPager = findViewById<ViewPager2>(R.id.category_view_pager)
        val cartButton = findViewById<Button>(R.id.cart_button)
        val signInPrompt = findViewById<Button>(R.id.sign_in_prompt)
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Fetch distinct categories from PriceList
        fetchCategories(dbHelper, tabLayout, viewPager, branchPhone)

        // Cart button
        cartButton.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java).apply {
                putExtra("BRANCH_NAME", branchName) // Pass branchName explicitly
                putExtra("BRANCH_PHONE", branchPhone)
            }
            startActivity(intent)
        }

        // Sign-in prompt (still using FirebaseAuth)
        if (FirebaseAuth.getInstance().currentUser == null) {
            signInPrompt.visibility = View.VISIBLE
            signInPrompt.setOnClickListener {
                startActivity(Intent(this, LoginActivity::class.java))
            }
        } else {
            signInPrompt.visibility = View.GONE
        }

        // Bottom navigation
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_menu -> true
                R.id.nav_branches -> {
                    startActivity(Intent(this, LocationPickerActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_promotions -> {
                    startActivity(Intent(this, PromotionsActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_hotline -> {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:16325"))
                    try {
                        startActivity(dialIntent)
                    } catch (e: Exception) {
                        Toast.makeText(this, "Error dialing hotline", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                else -> false
            }
        }
        bottomNavigation.selectedItemId = R.id.nav_menu
    }

    private fun fetchCategories(
        dbHelper: DatabaseHelper,
        tabLayout: TabLayout,
        viewPager: ViewPager2,
        branchPhone: String
    ) {
        // Using the correct executeQuery method
        dbHelper.executeQuery(
            "SELECT DISTINCT GroupName FROM PriceList WHERE GroupName IS NOT NULL AND GroupName != ''"
        ) { resultSet ->
            val categories = mutableListOf<String>()

            try {
                if (resultSet == null) {
                    Log.e(TAG, "ResultSet is null when fetching categories")
                    runOnUiThread {
                        setupTabs(
                            listOf("حلويات شرقية", "حلويات غربية", "كنافة", "هريسة", "تورتات", "جاتوه"),
                            viewPager,
                            tabLayout,
                            branchPhone
                        )
                    }
                    return@executeQuery
                }

                while (resultSet.next()) {
                    try {
                        val groupName = resultSet.getString("GroupName")
                        if (!groupName.isNullOrEmpty()) {
                            categories.add(groupName)
                            Log.d(TAG, "Found category: $groupName")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error reading category: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error processing categories resultSet: ${e.message}")
                e.printStackTrace()
            }

            runOnUiThread {
                if (categories.isEmpty()) {
                    Log.d(TAG, "No categories found, using hardcoded ones")
                    setupTabs(
                        listOf("حلويات شرقية", "حلويات غربية", "كنافة", "هريسة", "تورتات", "جاتوه"),
                        viewPager,
                        tabLayout,
                        branchPhone
                    )
                } else {
                    Log.d(TAG, "Found ${categories.size} categories")
                    setupTabs(categories, viewPager, tabLayout, branchPhone)
                }
            }
        }
    }

    private fun setupTabs(
        categories: List<String>,
        viewPager: ViewPager2,
        tabLayout: TabLayout,
        branchPhone: String
    ) {
        Log.d(TAG, "Setting up tabs with ${categories.size} categories")

        val fragments = categories.map { CategoryFragment.newInstance(it) }
        viewPager.adapter = CategoryPagerAdapter(this, fragments)

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = categories[position]
        }.attach()

        tabLayout.setTabRippleColor(null)
        tabLayout.setBackgroundResource(R.drawable.tab_edge_fade)
    }
}
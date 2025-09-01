package com.shahdelmaleka.app

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.shahdelmaleka.app.MyApplication.Companion.setSelectedBranch

class LocationPickerActivity : BaseActivity() {

    private lateinit var nearestBranchText: TextView
    private var selectedBranch: Branch? = null

    // Sample neighborhoods in Alexandria
    private val locations = listOf(
        // Official Administrative Districts
        Location("حي المنتزه", LatLng(31.2885, 30.0158)),  // Montaza District, near Montaza Palace
        Location("حي شرق", LatLng(31.2190, 29.9450)),      // Sharq District, central point
        Location("حي وسط", LatLng(31.2000, 29.9150)),      // Wasat District, near the Bibliotheca Alexandrina
        Location("حي الجمرك", LatLng(31.1900, 29.8850)),   // Gomrok District, near the port
        Location("حي العامرية", LatLng(31.1833, 29.8000)), // Amreya District, western industrial area
        Location("حي العجمي", LatLng(31.0956, 29.7611)),   // Agamy District, coastal area

        // Notable Neighborhoods
        Location("محرم بك", LatLng(31.1859, 29.9055)),     // Moharam Bek
        Location("فيكتوريا", LatLng(31.2438, 29.9754)),    // Victoria
        Location("ميامي", LatLng(31.2519, 29.9808)),       // Miami
        Location("سيدي جابر", LatLng(31.2218, 29.9374)),   // Sidi Gaber
        Location("كليوباترا", LatLng(31.2139, 29.9322)),   // Cleopatra
        Location("سبورتنج", LatLng(31.2150, 29.9500)),     // Sporting
        Location("الأزاريطة", LatLng(31.2000, 29.9100)),   // Azarita
        Location("كامب شيزار", LatLng(31.2100, 29.9250)),  // Camp Caesar
        Location("المعمورة", LatLng(31.2833, 30.0167)),    // Maamoura
        Location("سان ستيفانو", LatLng(31.2450, 29.9667)), // San Stefano
        Location("سموحة", LatLng(31.2086, 29.9628)),       // Smouha
        Location("لوران", LatLng(31.2450, 29.9750)),       // Louran
        Location("كفر عبده", LatLng(31.2250, 29.9550)),    // Kafr Abdo
        Location("باكوس", LatLng(31.2218, 29.9374)),       // Bacchus
        Location("المنشية", LatLng(31.2000, 29.9000)),     // El Mansheya
        Location("السرايا", LatLng(31.1950, 29.9000)),     // El Saraya
        Location("الحدائق", LatLng(31.2300, 29.9500)),     // El Hadara
        Location("الإبراهيمية", LatLng(31.2100, 29.9300)), // El Ibrahimiya
        Location("الشاطبي", LatLng(31.2050, 29.9150)),     // El Shatby
        Location("السيوف", LatLng(31.2150, 29.9550)),      // El Soyouf
        Location("الورديان", LatLng(31.1800, 29.8800)),    // El Wardian
        Location("جليم", LatLng(31.2400, 29.9600)),        // Glim
        Location("ستانلي", LatLng(31.2350, 29.9500)),      // Stanley
        Location("رشدي", LatLng(31.2300, 29.9600)),        // Rushdy
        Location("بولكلي", LatLng(31.2200, 29.9650)),      // Bolkly
        Location("زيزينيا", LatLng(31.2400, 29.9800)),     // Zizinia
        Location("العصافرة", LatLng(31.2667, 29.9983)),    // El Asafra
        Location("المندرة", LatLng(31.2819, 30.0256)),     // El Mandara
        Location("البيطاش", LatLng(31.1000, 29.7500)),     // El Bitash
        Location("أبو قير", LatLng(31.3167, 30.0667))      // Abu Qir
    )



    private val branches = listOf(
        Branch("العجمي", LatLng(31.0956, 29.7611), "tel:16325"),          // Agami

        Branch("العصافرة قبلي", LatLng(31.2667, 29.9983), "tel:16325"),   // El Asafra Kebly
        Branch("المندرة", LatLng(31.2819, 30.0256), "tel:16325"),         // El Mandara

        Branch("السيوف", LatLng(31.2150, 29.9550), "tel:16325"),          // El Seyouf
        Branch("ميامي", LatLng(31.2519, 29.9808), "tel:16325"),           // Miami

        Branch("سموحة", LatLng(31.2086, 29.9628), "tel:16325"),           // Semouha
        Branch("سيدي بشر بحري", LatLng(31.2667, 29.9983), "tel:16325"),       // Sidi Beshr Bahary
        Branch("سيدي بشر الترام", LatLng(31.2564, 29.9956), "tel:16325"),   // Sidi Beshr El Tram
        Branch("سيدي بشر قبلي", LatLng(31.2475, 29.9856), "tel:16325"),       // Sidi Beshr Kebly
        Branch("فيكتوريا", LatLng(31.2440, 29.9760), "tel:16325"),            // Victoria
        Branch("مدينة السلام", LatLng(30.1294, 31.3161), "tel:16325")     // El Salam City, Cairo
    )



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location_picker)

        // Initialize UI elements
        val locationSpinner = findViewById<Spinner>(R.id.location_spinner)
        nearestBranchText = findViewById(R.id.nearest_branch)
        val confirmButton = findViewById<Button>(R.id.confirm_button)


        // Set up Spinner
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            locations.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        locationSpinner.adapter = adapter

        // Handle Spinner selection
        locationSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val selectedLocation = locations[position]
                selectedBranch = findNearestBranch(selectedLocation.coordinates)
                nearestBranchText.text = "أقرب فرع: ${selectedBranch?.name}"
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {
                selectedBranch = null
                nearestBranchText.text = "أقرب فرع: Not selected"
            }
        }

        // Confirm button click
        confirmButton.setOnClickListener {
            if (selectedBranch != null) {

                // Store selected branch in MyApplication
                MyApplication.setSelectedBranch(selectedBranch?.name, selectedBranch?.phoneNumber)
                // Navigate to MenuActivity, passing branch data
                val intent = Intent(this, MenuActivity::class.java).apply {
                    putExtra("BRANCH_NAME", selectedBranch?.name)
                    putExtra("BRANCH_PHONE", selectedBranch?.phoneNumber)
                }
                startActivity(intent)
                finish() // Close LocationPickerActivity
            } else {
                Toast.makeText(this, "Please select a location", Toast.LENGTH_SHORT).show()
            }
        }





}
    private fun findNearestBranch(userLocation: LatLng): Branch? {
        return branches.minByOrNull { branch ->
            val results = FloatArray(1)
            android.location.Location.distanceBetween(
                userLocation.latitude, userLocation.longitude,
                branch.coordinates.latitude, branch.coordinates.longitude,
                results
            )
            results[0]
        }
    }
}








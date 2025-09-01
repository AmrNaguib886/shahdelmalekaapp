package com.shahdelmaleka.app

data class Location(val name: String, val coordinates: LatLng)
data class Branch(val name: String, val coordinates: LatLng, val phoneNumber: String)
data class LatLng(val latitude: Double, val longitude: Double)
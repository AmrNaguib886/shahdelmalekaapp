package com.shahdelmaleka.app

data class MenuItem(
    val ProductID: String = "",
    val ProductName: String = "",
    val SalePrice: Double = 0.0,
    val GroupName: String = ""
) {
    // Empty constructor for compatibility if needed
    constructor() : this("", "", 0.0, "")

    override fun toString(): String {
        return "MenuItem(ProductID=$ProductID, ProductName=$ProductName, SalePrice=$SalePrice, GroupName=$GroupName)"
    }
}
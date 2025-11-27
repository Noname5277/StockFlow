package com.example.stockflow

import com.example.stockflow.model.Product
import com.example.stockflow.model.ProductStatus
import org.junit.Test
import org.junit.Assert.*

class ProductValidationTest {

    @Test
    fun validProductShouldPassValidation() {
        val product = Product(
            id = "1",
            name = "Test Product",
            count = 10,
            price = 100.0,
            status = ProductStatus.IN_STOCK
        )
        assertTrue(product.isValid())
    }

    @Test
    fun productWithEmptyNameShouldFailValidation() {
        val product = Product(
            id = "1",
            name = "",
            count = 10,
            price = 100.0,
            status = ProductStatus.IN_STOCK
        )
        assertFalse(product.isValid())
    }

    @Test
    fun productWithNegativeCountShouldFailValidation() {
        val product = Product(
            id = "1",
            name = "Test Product",
            count = -5,
            price = 100.0,
            status = ProductStatus.IN_STOCK
        )
        assertFalse(product.isValid())
    }
}
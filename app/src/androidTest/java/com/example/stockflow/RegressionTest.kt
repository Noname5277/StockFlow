package com.example.stockflow

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stockflow.model.Product
import com.example.stockflow.model.ProductStatus
import com.example.stockflow.utils.SharedPreferencesHelper
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import java.util.*

@RunWith(AndroidJUnit4::class)
class RegressionTest {

    private lateinit var prefsHelper: SharedPreferencesHelper

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        prefsHelper = SharedPreferencesHelper(context)
        prefsHelper.clearAllData()
    }

    @Test
    fun productStatusFlowShouldWorkCorrectly() {
        val product = Product(
            id = UUID.randomUUID().toString(),
            name = "Regression Test Product",
            count = 100,
            price = 50.0,
            status = ProductStatus.PENDING_ACCEPTANCE
        )

        prefsHelper.addProduct(product)

        var products = prefsHelper.getProducts()
        assertEquals(1, products.size)
        assertEquals(ProductStatus.PENDING_ACCEPTANCE, products[0].status)

        prefsHelper.updateProductStatus(product.id, ProductStatus.IN_STOCK)

        products = prefsHelper.getProducts()
        assertEquals(ProductStatus.IN_STOCK, products[0].status)
    }

    @Test
    fun productCountUpdateShouldWorkCorrectly() {
        val product = Product(
            id = UUID.randomUUID().toString(),
            name = "Count Test Product",
            count = 100,
            price = 25.0,
            status = ProductStatus.IN_STOCK
        )

        prefsHelper.addProduct(product)
        prefsHelper.updateProductCount(product.id, 75)

        val updatedProduct = prefsHelper.getProducts().find { it.id == product.id }
        assertEquals(75, updatedProduct?.count)
    }

    @After
    fun tearDown() {
        prefsHelper.clearAllData()
    }
}
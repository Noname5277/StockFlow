package com.example.stockflow

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stockflow.model.*
import com.example.stockflow.utils.SharedPreferencesHelper
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import java.util.*

@RunWith(AndroidJUnit4::class)
class InternalTest {

    private lateinit var prefsHelper: SharedPreferencesHelper

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        prefsHelper = SharedPreferencesHelper(context)
        prefsHelper.clearAllData()
    }

    @Test
    fun dataPersistenceShouldWorkAfterAppRestart() {
        val product = Product(
            id = UUID.randomUUID().toString(),
            name = "Persistence Test",
            count = 50,
            price = 30.0,
            status = ProductStatus.IN_STOCK
        )

        prefsHelper.addProduct(product)

        val newPrefsHelper = SharedPreferencesHelper(
            ApplicationProvider.getApplicationContext()
        )

        val products = newPrefsHelper.getProducts()
        assertEquals(1, products.size)
        assertEquals("Persistence Test", products[0].name)
        assertEquals(50, products[0].count)
    }

    @Test
    fun inventoryReportCreationShouldWork() {
        val discrepancy = Discrepancy(
            productId = "1",
            productName = "Test Product",
            systemCount = 100,
            actualCount = 80,
            difference = -20,
            status = DiscrepancyStatus.COUNT_MISMATCH
        )

        val report = InventoryReport.createNew(
            totalProducts = 1,
            discrepancies = listOf(discrepancy),
            userId = "test_user"
        )

        prefsHelper.saveInventoryReport(report)

        val reports = prefsHelper.getInventoryReports()
        assertEquals(1, reports.size)
        assertEquals(1, reports[0].totalDiscrepancies)
        assertEquals(-20, reports[0].discrepancies[0].difference)
    }

    @After
    fun tearDown() {
        prefsHelper.clearAllData()
    }
}
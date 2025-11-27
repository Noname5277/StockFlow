package com.example.stockflow

import com.example.stockflow.model.*
import org.junit.Test
import org.junit.Assert.*
import java.util.*

class BusinessLogicTest {

    @Test
    fun `inventory report should calculate discrepancies correctly`() {
        val discrepancy = Discrepancy(
            productId = "1",
            productName = "Test Product",
            systemCount = 100,
            actualCount = 90,
            difference = -10,
            status = DiscrepancyStatus.COUNT_MISMATCH
        )

        val report = InventoryReport.createNew(
            totalProducts = 1,
            discrepancies = listOf(discrepancy),
            userId = "test_user"
        )

        assertEquals(1, report.totalDiscrepancies)
        assertEquals(-10, report.discrepancies[0].difference)
        assertEquals(DiscrepancyStatus.COUNT_MISMATCH, report.discrepancies[0].status)
    }

    @Test
    fun `missing product should have correct status`() {
        val discrepancy = Discrepancy(
            productId = "1",
            productName = "Missing Product",
            systemCount = 50,
            actualCount = 0,
            difference = -50,
            status = DiscrepancyStatus.MISSING_PRODUCT
        )

        assertEquals(DiscrepancyStatus.MISSING_PRODUCT, discrepancy.status)
        assertEquals(-50, discrepancy.difference)
    }
}
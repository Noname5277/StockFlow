package com.example.stockflow.model

import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

data class InventoryReport(
    val id: String,
    val dateTime: String,
    val totalProducts: Int,
    val totalDiscrepancies: Int,
    val missingProducts: Int, // Количество отсутствующих товаров
    val countMismatches: Int, // Количество несовпадений по количеству
    val discrepancies: List<Discrepancy>,
    val userId: String
) : Serializable {
    companion object {
        fun createNew(totalProducts: Int, discrepancies: List<Discrepancy>, userId: String): InventoryReport {
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
            val missingCount = discrepancies.count { it.status == DiscrepancyStatus.MISSING_PRODUCT }
            val mismatchCount = discrepancies.count { it.status == DiscrepancyStatus.COUNT_MISMATCH }

            return InventoryReport(
                id = UUID.randomUUID().toString(),
                dateTime = dateFormat.format(Date()),
                totalProducts = totalProducts,
                totalDiscrepancies = discrepancies.size,
                missingProducts = missingCount,
                countMismatches = mismatchCount,
                discrepancies = discrepancies,
                userId = userId
            )
        }
    }
}
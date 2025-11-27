package com.example.stockflow.model

import java.io.Serializable

data class Discrepancy(
    val productId: String,
    val productName: String,
    val systemCount: Int,    // Количество в системе
    val actualCount: Int,    // Фактическое количество (0 если товара нет)
    val difference: Int,     // Разница (actualCount - systemCount)
    val status: DiscrepancyStatus // Тип расхождения
) : Serializable

enum class DiscrepancyStatus {
    COUNT_MISMATCH,  // Количество не совпадает
    MISSING_PRODUCT, // Товара нет на складе (actualCount = 0)
    EXTRA_PRODUCT    // Товар есть на складе, но нет в системе (будет в будущем)
}
package com.example.stockflow.model

import java.io.Serializable
import java.util.*

data class Product(
    val id: String,
    var name: String,
    var count: Int,
    var price: Double,
    var status: ProductStatus,
    var minStock: Int = 0,
    var isSelected: Boolean = false,
    var dateAdded: Date = Date()
) : Serializable {

    // Валидация продукта
    fun isValid(): Boolean {
        return name.isNotBlank() &&
                count >= 0 &&
                price >= 0.0 &&
                minStock >= 0
    }

    // Валидация для обновления количества
    fun canUpdateCount(newCount: Int): Boolean {
        return newCount >= 0
    }

    // Валидация для обновления цены
    fun canUpdatePrice(newPrice: Double): Boolean {
        return newPrice >= 0.0
    }

    // Валидация минимального запаса
    fun canUpdateMinStock(newMinStock: Int): Boolean {
        return newMinStock >= 0
    }

    companion object {
        // Создание продукта с валидацией
        fun createValidatedProduct(
            id: String,
            name: String,
            count: Int,
            price: Double,
            status: ProductStatus,
            minStock: Int = 0
        ): Product? {
            val product = Product(id, name.trim(), count, price, status, minStock)
            return if (product.isValid()) product else null
        }
    }
}

enum class ProductStatus {
    PENDING_ACCEPTANCE,
    IN_STOCK,
    RESERVED,
    SHIPPED
}
package com.example.stockflow.utils

import android.content.Context
import com.example.stockflow.database.DatabaseHelper
import com.example.stockflow.model.*

class DatabaseManager(private val context: Context) {
    private val databaseHelper = DatabaseHelper(context)

    // User management
    fun saveUser(user: User): Boolean {
        return databaseHelper.addUser(user)
    }

    fun getUsers(): List<User> {
        // Для совместимости со старым кодом
        // В реальной БД мы получаем пользователей по отдельности
        return emptyList()
    }

    fun validateUser(login: String, password: String): Boolean {
        return databaseHelper.validateUser(login, password)
    }

    // Product management
    fun addProduct(product: Product): Boolean {
        return databaseHelper.addProduct(product)
    }

    fun getProducts(): List<Product> {
        return databaseHelper.getProducts()
    }

    fun updateProductStatus(productId: String, newStatus: ProductStatus): Boolean {
        return databaseHelper.updateProductStatus(productId, newStatus)
    }

    fun updateProductCount(productId: String, newCount: Int): Boolean {
        return databaseHelper.updateProductCount(productId, newCount)
    }

    fun updateProductMinStock(productId: String, minStock: Int): Boolean {
        return databaseHelper.updateProductMinStock(productId, minStock)
    }

    fun deleteProduct(productId: String): Boolean {
        return databaseHelper.deleteProduct(productId)
    }

    fun findProductByNameAndStatus(productName: String, status: ProductStatus): Product? {
        return databaseHelper.findProductByNameAndStatus(productName, status)
    }

    fun findProductInStockByName(productName: String): Product? {
        val products = getProducts()
        return products.find {
            it.name.equals(productName, ignoreCase = true) && it.status == ProductStatus.IN_STOCK
        }
    }

    fun findProductByName(productName: String): Product? {
        val products = getProducts()
        return products.find { it.name.equals(productName, ignoreCase = true) }
    }

    // Inventory Reports management
    fun saveInventoryReport(report: InventoryReport): Boolean {
        return databaseHelper.addInventoryReport(report)
    }

    fun getInventoryReports(): List<InventoryReport> {
        return databaseHelper.getInventoryReports()
    }

    fun getInventoryReportById(reportId: String): InventoryReport? {
        return databaseHelper.getInventoryReports().find { it.id == reportId }
    }

    fun getLatestInventoryReport(): InventoryReport? {
        val reports = databaseHelper.getInventoryReports()
        return if (reports.isNotEmpty()) reports.first() else null
    }

    // Валидационные методы (оставляем для совместимости)
    fun hasDuplicateProduct(productName: String, status: ProductStatus, excludeProductId: String? = null): Boolean {
        val products = getProducts()
        return products.any {
            it.name.equals(productName, ignoreCase = true) &&
                    it.status == status &&
                    it.id != excludeProductId
        }
    }

    fun addProductWithValidation(product: Product): Boolean {
        return if (product.isValid()) {
            if (hasDuplicateProduct(product.name, product.status)) {
                false
            } else {
                addProduct(product)
            }
        } else {
            false
        }
    }

    fun updateProductCountWithValidation(productId: String, newCount: Int): Boolean {
        val product = getProducts().find { it.id == productId }
        return if (product != null && product.canUpdateCount(newCount)) {
            updateProductCount(productId, newCount)
        } else {
            false
        }
    }

    fun updateProductMinStockWithValidation(productId: String, minStock: Int): Boolean {
        val product = getProducts().find { it.id == productId }
        return if (product != null && product.canUpdateMinStock(minStock)) {
            updateProductMinStock(productId, minStock)
        } else {
            false
        }
    }

    fun checkAvailableStock(productId: String, requestedQuantity: Int): Boolean {
        val product = getProducts().find { it.id == productId }
        return product?.count ?: 0 >= requestedQuantity
    }

    fun getCurrentStock(productId: String): Int {
        val product = getProducts().find { it.id == productId }
        return product?.count ?: 0
    }

    fun updateProductStockAutomatically(productId: String, reservedQuantity: Int) {
        val currentStock = getCurrentStock(productId)
        if (currentStock >= reservedQuantity) {
            updateProductCount(productId, currentStock - reservedQuantity)
        }
    }
}
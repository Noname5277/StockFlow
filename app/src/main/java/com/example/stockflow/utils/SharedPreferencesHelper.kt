package com.example.stockflow.utils

import android.content.Context
import com.example.stockflow.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPreferencesHelper(private val context: Context) {
    private val sharedPreferences = context.getSharedPreferences("StockFlowPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // User management
    fun saveUser(user: User) {
        val users = getUsers().toMutableList()
        users.add(user)
        val usersJson = gson.toJson(users)
        sharedPreferences.edit().putString("users", usersJson).apply()
    }

    fun getUsers(): List<User> {
        val usersJson = sharedPreferences.getString("users", "[]")
        val type = object : TypeToken<List<User>>() {}.type
        return gson.fromJson(usersJson, type) ?: emptyList()
    }

    fun validateUser(login: String, password: String): Boolean {
        return getUsers().any { it.login == login && it.password == password }
    }

    // Product management
    fun saveProducts(products: List<Product>) {
        val productsJson = gson.toJson(products)
        sharedPreferences.edit().putString("products", productsJson).apply()
    }

    fun getProducts(): List<Product> {
        val productsJson = sharedPreferences.getString("products", "[]")
        val type = object : TypeToken<List<Product>>() {}.type
        return gson.fromJson(productsJson, type) ?: emptyList()
    }

    fun addProduct(product: Product) {
        val products = getProducts().toMutableList()
        products.add(product)
        saveProducts(products)
    }

    fun updateProductStatus(productId: String, newStatus: ProductStatus) {
        val products = getProducts().toMutableList()
        val product = products.find { it.id == productId }
        product?.status = newStatus
        saveProducts(products)
    }

    // Update product count (for inventory adjustments)
    fun updateProductCount(productId: String, newCount: Int) {
        val products = getProducts().toMutableList()
        val product = products.find { it.id == productId }
        product?.count = newCount
        saveProducts(products)
    }

    // Update minimum stock
    fun updateProductMinStock(productId: String, minStock: Int) {
        val products = getProducts().toMutableList()
        val product = products.find { it.id == productId }
        product?.minStock = minStock
        saveProducts(products)
    }

    // Update product price
    fun updateProductPrice(productId: String, newPrice: Double) {
        val products = getProducts().toMutableList()
        val product = products.find { it.id == productId }
        product?.price = newPrice
        saveProducts(products)
    }

    // Delete product
    fun deleteProduct(productId: String): Boolean {
        val products = getProducts().toMutableList()
        val productToRemove = products.find { it.id == productId }
        return if (productToRemove != null) {
            products.remove(productToRemove)
            saveProducts(products)
            true
        } else {
            false
        }
    }

    // Find product by name and status
    fun findProductByNameAndStatus(productName: String, status: ProductStatus): Product? {
        return getProducts().find {
            it.name.equals(productName, ignoreCase = true) && it.status == status
        }
    }

    // Find product in stock by name
    fun findProductInStockByName(productName: String): Product? {
        return getProducts().find {
            it.name.equals(productName, ignoreCase = true) && it.status == ProductStatus.IN_STOCK
        }
    }

    // Find any product by name
    fun findProductByName(productName: String): Product? {
        return getProducts().find { it.name.equals(productName, ignoreCase = true) }
    }

    // НОВЫЕ МЕТОДЫ: Автоматическое обновление остатков
    fun updateProductStockAutomatically(productId: String, reservedQuantity: Int) {
        val products = getProducts().toMutableList()
        val product = products.find { it.id == productId }

        product?.let {
            if (it.count >= reservedQuantity) {
                it.count -= reservedQuantity
                saveProducts(products)
            }
        }
    }

    // Проверка доступного количества
    fun checkAvailableStock(productId: String, requestedQuantity: Int): Boolean {
        val product = getProducts().find { it.id == productId }
        return product?.count ?: 0 >= requestedQuantity
    }

    // Получение текущего остатка
    fun getCurrentStock(productId: String): Int {
        val product = getProducts().find { it.id == productId }
        return product?.count ?: 0
    }

    // ВАЛИДАЦИОННЫЕ МЕТОДЫ:

    // Проверка на дубликаты товаров
    fun hasDuplicateProduct(productName: String, status: ProductStatus, excludeProductId: String? = null): Boolean {
        return getProducts().any {
            it.name.equals(productName, ignoreCase = true) &&
                    it.status == status &&
                    it.id != excludeProductId
        }
    }

    // Валидированное добавление товара
    fun addProductWithValidation(product: Product): Boolean {
        return if (product.isValid()) {
            // Проверяем дубликаты в том же статусе
            if (hasDuplicateProduct(product.name, product.status)) {
                false
            } else {
                addProduct(product)
                true
            }
        } else {
            false
        }
    }

    // Валидированное обновление количества
    fun updateProductCountWithValidation(productId: String, newCount: Int): Boolean {
        val product = getProducts().find { it.id == productId }
        return if (product != null && product.canUpdateCount(newCount)) {
            updateProductCount(productId, newCount)
            true
        } else {
            false
        }
    }

    // Валидированное обновление цены
    fun updateProductPriceWithValidation(productId: String, newPrice: Double): Boolean {
        val product = getProducts().find { it.id == productId }
        return if (product != null && product.canUpdatePrice(newPrice)) {
            updateProductPrice(productId, newPrice)
            true
        } else {
            false
        }
    }

    // Валидированное обновление минимального запаса
    fun updateProductMinStockWithValidation(productId: String, minStock: Int): Boolean {
        val product = getProducts().find { it.id == productId }
        return if (product != null && product.canUpdateMinStock(minStock)) {
            updateProductMinStock(productId, minStock)
            true
        } else {
            false
        }
    }

    // Получение дубликатов товаров (для отчетов)
    fun getDuplicateProducts(): Map<String, List<Product>> {
        val products = getProducts()
        val duplicates = mutableMapOf<String, MutableList<Product>>()

        products.forEach { product ->
            val key = "${product.name.lowercase()}_${product.status}"
            if (!duplicates.containsKey(key)) {
                duplicates[key] = mutableListOf()
            }
            duplicates[key]?.add(product)
        }

        return duplicates.filter { it.value.size > 1 }
    }

    // INVENTORY REPORTS MANAGEMENT

    // Save inventory report
    fun saveInventoryReport(report: InventoryReport) {
        val reports = getInventoryReports().toMutableList()
        reports.add(report)
        val reportsJson = gson.toJson(reports)
        sharedPreferences.edit().putString("inventory_reports", reportsJson).apply()
    }

    // Get all inventory reports
    fun getInventoryReports(): List<InventoryReport> {
        val reportsJson = sharedPreferences.getString("inventory_reports", "[]")
        val type = object : TypeToken<List<InventoryReport>>() {}.type
        return gson.fromJson(reportsJson, type) ?: emptyList()
    }

    // Get inventory report by ID
    fun getInventoryReportById(reportId: String): InventoryReport? {
        return getInventoryReports().find { it.id == reportId }
    }

    // Get latest inventory report
    fun getLatestInventoryReport(): InventoryReport? {
        val reports = getInventoryReports()
        return if (reports.isNotEmpty()) reports.last() else null
    }

    // Delete inventory report by ID
    fun deleteInventoryReport(reportId: String): Boolean {
        val reports = getInventoryReports().toMutableList()
        val reportToRemove = reports.find { it.id == reportId }
        return if (reportToRemove != null) {
            reports.remove(reportToRemove)
            val reportsJson = gson.toJson(reports)
            sharedPreferences.edit().putString("inventory_reports", reportsJson).apply()
            true
        } else {
            false
        }
    }

    // Clear all inventory reports (for testing/reset)
    fun clearAllInventoryReports() {
        sharedPreferences.edit().remove("inventory_reports").apply()
    }

    // Get reports by user ID
    fun getInventoryReportsByUser(userId: String): List<InventoryReport> {
        return getInventoryReports().filter { it.userId == userId }
    }

    // Get reports with missing products
    fun getReportsWithMissingProducts(): List<InventoryReport> {
        return getInventoryReports().filter { it.missingProducts > 0 }
    }

    // Get reports with count mismatches
    fun getReportsWithCountMismatches(): List<InventoryReport> {
        return getInventoryReports().filter { it.countMismatches > 0 }
    }

    // НОВЫЕ МЕТОДЫ ДЛЯ ИСТОРИИ ПРИЕМКИ

    // Save products history (для верхней таблицы Acceptance)
    fun saveProductsHistory(products: List<Product>) {
        val historyJson = gson.toJson(products)
        sharedPreferences.edit().putString("products_history", historyJson).apply()
    }

    // Get products history (для верхней таблицы Acceptance)
    fun getProductsHistory(): List<Product> {
        val historyJson = sharedPreferences.getString("products_history", "[]")
        val type = object : TypeToken<List<Product>>() {}.type
        return gson.fromJson(historyJson, type) ?: emptyList()
    }

    // Add product to history
    fun addProductToHistory(product: Product) {
        val history = getProductsHistory().toMutableList()

        // Проверяем, нет ли уже такого товара в истории
        val existingProduct = history.find { it.id == product.id }
        if (existingProduct == null) {
            history.add(product)
            saveProductsHistory(history)
        }
    }

    // НОВЫЙ МЕТОД: Очистка всех данных
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }

    // Get shared preferences instance (for direct access if needed)
    fun getSharedPreferences() = sharedPreferences
}
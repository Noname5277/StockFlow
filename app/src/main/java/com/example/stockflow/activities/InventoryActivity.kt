package com.example.stockflow.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.adapters.ProductAdapter
import com.example.stockflow.model.Product
import com.example.stockflow.model.ProductStatus
import com.example.stockflow.utils.SharedPreferencesHelper
import com.example.stockflow.utils.ValidationUtils

class InventoryActivity : AppCompatActivity() {
    private lateinit var rvProducts: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var btnFilter: Button
    private lateinit var btnReturn: Button
    private lateinit var btnTakeInventory: Button
    private lateinit var btnReserve: Button
    private lateinit var btnEdit: Button
    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var adapter: ProductAdapter

    private val selectedProducts = mutableListOf<Product>()
    private val handler = Handler()
    private val lowStockCheckInterval = 60000L // 1 минута

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory)

        prefsHelper = SharedPreferencesHelper(this)
        initViews()
        setupRecyclerView()
        setupClickListeners()
        startLowStockMonitoring()
    }

    override fun onResume() {
        super.onResume()
        setupRecyclerView()
        checkLowStockNotifications()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopLowStockMonitoring()
    }

    private fun initViews() {
        rvProducts = findViewById(R.id.rvProducts)
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        btnFilter = findViewById(R.id.btnFilter)
        btnReturn = findViewById(R.id.btnReturn)
        btnTakeInventory = findViewById(R.id.btnTakeInventory)
        btnReserve = findViewById(R.id.btnSelect)
        btnEdit = findViewById(R.id.btnEdit)
    }

    private fun setupRecyclerView() {
        try {
            val products = prefsHelper.getProducts().filter { it.status == ProductStatus.IN_STOCK }
            adapter = ProductAdapter(products.toMutableList(), true,
                onProductChecked = { product, isChecked ->
                    try {
                        if (isChecked) {
                            selectedProducts.add(product)
                        } else {
                            selectedProducts.remove(product)
                        }
                        updateActionButtons()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                onProductLongClick = { product ->
                    showSetMinStockDialog(product)
                }
            )
            rvProducts.layoutManager = LinearLayoutManager(this)
            rvProducts.adapter = adapter
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка загрузки товаров", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun setupClickListeners() {
        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                searchProducts(query)
            } else {
                setupRecyclerView()
                Toast.makeText(this, "Введите название товара для поиска", Toast.LENGTH_SHORT).show()
            }
        }

        btnFilter.setOnClickListener {
            showFilterDialog()
        }

        btnReturn.setOnClickListener {
            finish()
        }

        btnTakeInventory.setOnClickListener {
            startActivity(Intent(this, InventoryEditActivity::class.java))
        }

        btnReserve.setOnClickListener {
            if (selectedProducts.isNotEmpty()) {
                reserveSelectedProducts()
            } else {
                Toast.makeText(this, "Пожалуйста, выберите товары для резервации", Toast.LENGTH_SHORT).show()
            }
        }

        btnEdit.setOnClickListener {
            if (selectedProducts.isNotEmpty()) {
                if (selectedProducts.size == 1) {
                    showEditProductDialog(selectedProducts[0])
                } else {
                    Toast.makeText(this, "Пожалуйста, выберите только один товар для редактирования", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Пожалуйста, выберите товар для редактирования", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showEditProductDialog(product: Product) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_product, null)
        val etProductName = dialogView.findViewById<EditText>(R.id.etEditProductName)
        val etCount = dialogView.findViewById<EditText>(R.id.etEditCount)
        val etPrice = dialogView.findViewById<EditText>(R.id.etEditPrice)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnDialogCancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btnDialogSave)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDeleteProduct)

        // Заполняем поля текущими значениями
        etProductName.setText(product.name)
        etCount.setText(product.count.toString())
        etPrice.setText(product.price.toString())

        // Добавляем цвет текста для видимости
        etProductName.setTextColor(resources.getColor(android.R.color.black))
        etCount.setTextColor(resources.getColor(android.R.color.black))
        etPrice.setTextColor(resources.getColor(android.R.color.black))

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val name = etProductName.text.toString().trim()
            val count = etCount.text.toString().toIntOrNull() ?: 0
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0

            // ВАЛИДАЦИЯ ДАННЫХ
            if (!ValidationUtils.validateProductName(name, this)) {
                etProductName.error = "Пожалуйста, введите корректное название товара"
                return@setOnClickListener
            }

            if (!ValidationUtils.validateProductCount(count, this)) {
                etCount.error = "Пожалуйста, введите корректное количество"
                return@setOnClickListener
            }

            if (!ValidationUtils.validateProductPrice(price, this)) {
                etPrice.error = "Пожалуйста, введите корректную цену"
                return@setOnClickListener
            }

            // Проверяем дубликаты (исключая текущий товар)
            val existingProduct = prefsHelper.findProductByNameAndStatus(name, ProductStatus.IN_STOCK)
            if (existingProduct != null && existingProduct.id != product.id) {
                showErrorDialog("Товар с таким названием уже существует на складе")
                return@setOnClickListener
            }

            // Обновляем товар
            if (updateProduct(product.id, name, count, price)) {
                Toast.makeText(this, "Товар '${name}' успешно обновлен", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                refreshData()
            } else {
                showErrorDialog("Ошибка при обновлении товара")
            }
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmationDialog(product, dialog)
        }

        dialog.show()
    }

    private fun showDeleteConfirmationDialog(product: Product, parentDialog: AlertDialog) {
        AlertDialog.Builder(this)
            .setTitle("Подтверждение удаления")
            .setMessage("Вы уверены, что хотите удалить товар '${product.name}'?\n\nЭто действие нельзя отменить.")
            .setPositiveButton("УДАЛИТЬ") { dialog, _ ->
                if (deleteProduct(product.id)) {
                    Toast.makeText(this, "Товар '${product.name}' удален", Toast.LENGTH_SHORT).show()
                    parentDialog.dismiss()
                    refreshData()
                } else {
                    showErrorDialog("Ошибка при удалении товара")
                }
                dialog.dismiss()
            }
            .setNegativeButton("ОТМЕНА") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updateProduct(productId: String, name: String, count: Int, price: Double): Boolean {
        val products = prefsHelper.getProducts().toMutableList()
        val productIndex = products.indexOfFirst { it.id == productId }

        if (productIndex != -1) {
            val updatedProduct = products[productIndex].copy(
                name = name,
                count = count,
                price = price
            )

            products[productIndex] = updatedProduct
            prefsHelper.saveProducts(products)
            return true
        }
        return false
    }

    private fun deleteProduct(productId: String): Boolean {
        return prefsHelper.deleteProduct(productId)
    }

    private fun refreshData() {
        clearSelection()
        setupRecyclerView()
        checkLowStockNotifications()
    }

    private fun clearSelection() {
        selectedProducts.clear()
        updateActionButtons()
        adapter.clearSelection()
    }

    private fun updateActionButtons() {
        val count = selectedProducts.size

        // Обновляем кнопку резервации
        btnReserve.text = if (count > 0) {
            "РЕЗЕРВИРОВАТЬ ($count)"
        } else {
            "РЕЗЕРВИРОВАТЬ"
        }

        // Обновляем кнопку редактирования
        btnEdit.text = if (count > 0) {
            "ИЗМЕНИТЬ ($count)"
        } else {
            "ИЗМЕНИТЬ"
        }

        // Визуальное выделение кнопок
        val hasSelection = count > 0
        btnReserve.isEnabled = hasSelection
        btnEdit.isEnabled = hasSelection && count == 1

        if (hasSelection) {
            // Используем setBackgroundResource вместо setBackgroundColor чтобы сохранить скругления
            btnReserve.setBackgroundResource(R.drawable.button_reserve_selected)
            btnEdit.setBackgroundResource(R.drawable.button_edit_selected)

            // Устанавливаем одинаковый размер текста для всех кнопок с количеством
            btnReserve.textSize = 11f
            btnEdit.textSize = 11f
        } else {
            // Возвращаем оригинальные drawable
            btnReserve.setBackgroundResource(R.drawable.button_secondary_dark)
            btnEdit.setBackgroundResource(R.drawable.button_primary_dark)
            btnReserve.isEnabled = false
            btnEdit.isEnabled = false

            // Возвращаем нормальный размер текста
            btnReserve.textSize = 12f
            btnEdit.textSize = 14f
        }
    }

    // Остальные методы остаются без изменений
    private fun searchProducts(query: String) {
        val filteredProducts = prefsHelper.getProducts()
            .filter {
                it.status == ProductStatus.IN_STOCK &&
                        it.name.contains(query, ignoreCase = true)
            }
            .toMutableList()

        adapter.updateProducts(filteredProducts)

        if (filteredProducts.isEmpty()) {
            Toast.makeText(this, "Товары с названием '$query' не найдены", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Найдено товаров: ${filteredProducts.size}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun reserveSelectedProducts() {
        val unavailableProducts = mutableListOf<String>()

        selectedProducts.forEach { product ->
            if (product.count <= 0) {
                unavailableProducts.add("${product.name} - закончился")
            }
        }

        if (unavailableProducts.isNotEmpty()) {
            showErrorDialog("Следующие товары недоступны для резервации:\n${unavailableProducts.joinToString("\n")}")
            return
        }

        selectedProducts.forEach { product ->
            prefsHelper.updateProductStatus(product.id, ProductStatus.RESERVED)
        }

        val successMessage = if (selectedProducts.size == 1) {
            "Товар '${selectedProducts[0].name}' зарезервирован успешно!"
        } else {
            "${selectedProducts.size} товаров зарезервировано успешно!"
        }

        Toast.makeText(this, successMessage, Toast.LENGTH_LONG).show()

        clearSelection()
        setupRecyclerView()
        checkLowStockNotifications()
    }

    // Остальные методы (showFilterDialog, фильтры, уведомления и т.д.) остаются без изменений
    private fun showFilterDialog() {
        val items = arrayOf(
            "🔄 Все товары",
            "📈 Высокая цена (> 5000₽)",
            "📉 Низкая цена (< 1000₽)",
            "💰 Средняя цена (1000-5000₽)",
            "📦 Низкий запас (< 50)",
            "🏭 Средний запас (50-200)",
            "📊 Высокий запас (> 200)",
            "🔄 По названию (А-Я)",
            "🔄 По названию (Я-А)",
            "🔢 По количеству (↑)",
            "🔢 По количеству (↓)",
            "💵 По цене (↑)",
            "💵 По цене (↓)",
            "⚠ Товары с мин. запасом",
            "🚨 Критически низкий запас (< 10)",
            "🆕 Недавно добавленные"
        )

        AlertDialog.Builder(this)
            .setTitle("🎛️ Фильтр товаров")
            .setItems(items) { dialog, which ->
                when (which) {
                    0 -> showAllProducts()
                    1 -> filterByHighPrice()
                    2 -> filterByLowPrice()
                    3 -> filterByMediumPrice()
                    4 -> filterByLowStock()
                    5 -> filterByMediumStock()
                    6 -> filterByHighStock()
                    7 -> filterAlphabeticalAsc()
                    8 -> filterAlphabeticalDesc()
                    9 -> filterByCountAsc()
                    10 -> filterByCountDesc()
                    11 -> filterByPriceAsc()
                    12 -> filterByPriceDesc()
                    13 -> filterByMinStock()
                    14 -> filterByCriticalStock()
                    15 -> filterRecentlyAdded()
                }
                dialog.dismiss()
            }
            .setNegativeButton("❌ Отмена") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showAllProducts() {
        setupRecyclerView()
        Toast.makeText(this, "Показаны все товары", Toast.LENGTH_SHORT).show()
    }

    private fun filterByHighPrice() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.price > 5000 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "💰 Товары с высокой ценой (> 5000₽)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByLowPrice() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.price < 1000 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "💸 Товары с низкой ценой (< 1000₽)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByMediumPrice() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.price in 1000.0..5000.0 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "💳 Товары со средней ценой (1000-5000₽)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByLowStock() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.count < 50 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "📦 Товары с низким запасом (< 50)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByMediumStock() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.count in 50..200 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "🏭 Товары со средним запасом (50-200)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByHighStock() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.count > 200 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "📊 Товары с высоким запасом (> 200)", Toast.LENGTH_SHORT).show()
    }

    private fun filterAlphabeticalAsc() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK }
            .sortedBy { it.name }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "🔤 Отсортировано по названию (А-Я)", Toast.LENGTH_SHORT).show()
    }

    private fun filterAlphabeticalDesc() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK }
            .sortedByDescending { it.name }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "🔤 Отсортировано по названию (Я-А)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByCountAsc() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK }
            .sortedBy { it.count }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "🔢 Отсортировано по количеству (↑)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByCountDesc() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK }
            .sortedByDescending { it.count }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "🔢 Отсортировано по количеству (↓)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByPriceAsc() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK }
            .sortedBy { it.price }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "💵 Отсортировано по цене (↑)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByPriceDesc() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK }
            .sortedByDescending { it.price }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "💵 Отсортировано по цене (↓)", Toast.LENGTH_SHORT).show()
    }

    private fun filterByMinStock() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.minStock > 0 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "⚠ Товары с установленным минимальным запасом", Toast.LENGTH_SHORT).show()
    }

    private fun filterByCriticalStock() {
        val filteredProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.IN_STOCK && it.count < 10 }
            .toMutableList()
        adapter.updateProducts(filteredProducts)
        Toast.makeText(this, "🚨 Товары с критически низким запасом (< 10)", Toast.LENGTH_SHORT).show()
    }

    private fun filterRecentlyAdded() {
        setupRecyclerView()
        Toast.makeText(this, "🆕 Все товары (функция в разработке)", Toast.LENGTH_SHORT).show()
    }

    private fun showSetMinStockDialog(product: Product) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_set_min_stock, null)
        val etMinStock = dialogView.findViewById<EditText>(R.id.etMinStock)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnDialogCancel)
        val btnSet = dialogView.findViewById<Button>(R.id.btnDialogSet)

        etMinStock.setText(if (product.minStock > 0) product.minStock.toString() else "")

        val dialog = AlertDialog.Builder(this)
            .setTitle("Установить минимальный запас для ${product.name}")
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSet.setOnClickListener {
            val minStockText = etMinStock.text.toString().trim()

            if (minStockText.isEmpty()) {
                prefsHelper.updateProductMinStockWithValidation(product.id, 0)
                Toast.makeText(this, "Минимальный запас сброшен для ${product.name}", Toast.LENGTH_SHORT).show()
            } else {
                val minStock = minStockText.toIntOrNull()

                if (minStock == null || minStock < 0) {
                    etMinStock.error = "Пожалуйста, введите корректное неотрицательное число"
                    return@setOnClickListener
                }

                if (minStock > product.count) {
                    AlertDialog.Builder(this)
                        .setTitle("Внимание")
                        .setMessage("Минимальный запас ($minStock) превышает текущий запас (${product.count}). Вы уверены?")
                        .setPositiveButton("Да") { _, _ ->
                            if (prefsHelper.updateProductMinStockWithValidation(product.id, minStock)) {
                                Toast.makeText(this, "Минимальный запас установлен в $minStock для ${product.name}", Toast.LENGTH_SHORT).show()

                                if (product.count <= minStock) {
                                    showLowStockAlert(product, minStock)
                                }
                                dialog.dismiss()
                                setupRecyclerView()
                            } else {
                                showErrorDialog("Ошибка установки минимального запаса")
                            }
                        }
                        .setNegativeButton("Отмена", null)
                        .show()
                    return@setOnClickListener
                }

                if (prefsHelper.updateProductMinStockWithValidation(product.id, minStock)) {
                    Toast.makeText(this, "Минимальный запас установлен в $minStock для ${product.name}", Toast.LENGTH_SHORT).show()

                    if (product.count <= minStock) {
                        showLowStockAlert(product, minStock)
                    }
                } else {
                    showErrorDialog("Ошибка установки минимального запаса")
                }
            }

            dialog.dismiss()
            setupRecyclerView()
        }

        dialog.show()
    }

    private fun startLowStockMonitoring() {
        handler.postDelayed(lowStockChecker, lowStockCheckInterval)
    }

    private fun stopLowStockMonitoring() {
        handler.removeCallbacks(lowStockChecker)
    }

    private val lowStockChecker = object : Runnable {
        override fun run() {
            checkLowStockNotifications()
            handler.postDelayed(this, lowStockCheckInterval)
        }
    }

    private fun checkLowStockNotifications() {
        val products = prefsHelper.getProducts().filter { it.status == ProductStatus.IN_STOCK }
        val lowStockProducts = mutableListOf<String>()

        products.forEach { product ->
            if (product.count == 0) {
                lowStockProducts.add("🚨 ${product.name} - ЗАКОНЧИЛСЯ!")
            }
            else if (product.minStock > 0 && product.count <= product.minStock) {
                lowStockProducts.add("⚠ ${product.name} - низкий запас: ${product.count} шт (мин: ${product.minStock})")
            }
            else if (product.minStock == 0 && product.count < 10) {
                lowStockProducts.add("⚠ ${product.name} - заканчивается: ${product.count} шт")
            }
        }

        if (lowStockProducts.isNotEmpty() && isActivityVisible()) {
            showLowStockNotification(lowStockProducts)
        }
    }

    private fun isActivityVisible(): Boolean {
        return !isFinishing && !isDestroyed
    }

    private fun showLowStockNotification(products: List<String>) {
        val message = "Товары с низким запасом:\n\n" + products.joinToString("\n")

        AlertDialog.Builder(this)
            .setTitle("⚠ Проверка запасов")
            .setMessage(message)
            .setPositiveButton("ОК") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("Отключить уведомления") { dialog, _ ->
                stopLowStockMonitoring()
                dialog.dismiss()
                Toast.makeText(this, "Уведомления отключены", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showLowStockAlert(product: Product, minStock: Int) {
        AlertDialog.Builder(this)
            .setTitle("⚠ Низкий запас")
            .setMessage("Товар '${product.name}' заканчивается!\n\n" +
                    "Текущий запас: ${product.count} шт.\n" +
                    "Минимальный запас: $minStock шт.\n\n" +
                    "Пожалуйста, пополните запасы.")
            .setPositiveButton("ОК") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("Установить новый минимум") { dialog, _ ->
                dialog.dismiss()
                showSetMinStockDialog(product)
            }
            .show()
    }

    private fun showCriticalStockAlert(product: Product, minStock: Int) {
        AlertDialog.Builder(this)
            .setTitle("🚨 КРИТИЧЕСКИ НИЗКИЙ ЗАПАС")
            .setMessage("Товар '${product.name}' ЗАКОНЧИЛСЯ!\n\n" +
                    "Текущий запас: ${product.count} шт.\n\n" +
                    "СРОЧНО пополните запасы!")
            .setPositiveButton("ОК") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("Установить минимум") { dialog, _ ->
                dialog.dismiss()
                showSetMinStockDialog(product)
            }
            .show()
    }

    private fun showLowStockWarning(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("⚠ Внимание")
            .setMessage("Товар '${product.name}' заканчивается!\n\n" +
                    "Текущий запас: ${product.count} шт.\n\n" +
                    "Рекомендуется установить минимальный запас и пополнить запасы.")
            .setPositiveButton("ОК") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("Установить минимум") { dialog, _ ->
                dialog.dismiss()
                showSetMinStockDialog(product)
            }
            .show()
    }

    private fun showErrorDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Ошибка")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
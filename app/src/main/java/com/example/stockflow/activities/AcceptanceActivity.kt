package com.example.stockflow.activities

import android.app.AlertDialog
import android.widget.Toast
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.adapters.AcceptanceAdapter
import com.example.stockflow.model.Product
import com.example.stockflow.model.ProductStatus
import com.example.stockflow.utils.SharedPreferencesHelper
import com.example.stockflow.utils.ValidationUtils
import java.util.UUID

class AcceptanceActivity : AppCompatActivity() {
    private lateinit var rvPendingProducts: RecyclerView
    private lateinit var rvAcceptanceProducts: RecyclerView
    private lateinit var btnAddProduct: Button
    private lateinit var btnAcceptance: Button
    private lateinit var btnBack: Button
    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var acceptanceAdapter: AcceptanceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_acceptance)

        prefsHelper = SharedPreferencesHelper(this)
        initViews()
        setupRecyclerView()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        refreshBothTables()
    }

    private fun initViews() {
        rvPendingProducts = findViewById(R.id.rvPendingProducts)
        rvAcceptanceProducts = findViewById(R.id.rvAcceptanceProducts)
        btnAddProduct = findViewById(R.id.btnAddProduct)
        btnAcceptance = findViewById(R.id.btnAcceptance)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupRecyclerView() {
        try {
            // Верхняя таблица: ВСЕГДА показывает ВСЕ товары из истории
            val historyProducts = prefsHelper.getProductsHistory().toMutableList()

            // Нижняя таблица: только товары которые еще не приняты (текущие PENDING_ACCEPTANCE)
            val acceptanceProducts = prefsHelper.getProducts()
                .filter { it.status == ProductStatus.PENDING_ACCEPTANCE }
                .toMutableList()

            acceptanceAdapter = AcceptanceAdapter(historyProducts, acceptanceProducts)
            rvPendingProducts.layoutManager = LinearLayoutManager(this)
            rvAcceptanceProducts.layoutManager = LinearLayoutManager(this)
            rvPendingProducts.adapter = acceptanceAdapter.pendingAdapter
            rvAcceptanceProducts.adapter = acceptanceAdapter.acceptanceAdapter
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка загрузки товаров", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun setupClickListeners() {
        btnAddProduct.setOnClickListener {
            showAddProductDialog()
        }

        btnAcceptance.setOnClickListener {
            val selectedProducts = acceptanceAdapter.getSelectedProducts()
            if (selectedProducts.isNotEmpty()) {
                acceptSelectedProducts(selectedProducts)
                showSuccessDialog("${selectedProducts.size} товаров принято успешно! Товары добавлены на склад.")
            } else {
                showErrorDialog("Пожалуйста, выберите хотя бы один товар для приемки")
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showAddProductDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_product, null)
        val etProductName = dialogView.findViewById<EditText>(R.id.etDialogProductName)
        val etCount = dialogView.findViewById<EditText>(R.id.etDialogCount)
        val etPrice = dialogView.findViewById<EditText>(R.id.etDialogPrice)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnDialogCancel)
        val btnAdd = dialogView.findViewById<Button>(R.id.btnDialogAdd)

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

        btnAdd.setOnClickListener {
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

            // ПРОВЕРКА НА ДУБЛИКАТЫ
            val existingProduct = prefsHelper.findProductByNameAndStatus(name, ProductStatus.PENDING_ACCEPTANCE)

            if (existingProduct != null) {
                // ЕСЛИ ТОВАР УЖЕ СУЩЕСТВУЕТ - ОБНОВЛЯЕМ КОЛИЧЕСТВО И ЦЕНУ
                val updatedCount = existingProduct.count + count

                // Валидация нового количества
                if (!prefsHelper.updateProductCountWithValidation(existingProduct.id, updatedCount)) {
                    showErrorDialog("Некорректное количество товара")
                    return@setOnClickListener
                }

                // Валидация новой цены
                if (!prefsHelper.updateProductPriceWithValidation(existingProduct.id, price)) {
                    showErrorDialog("Некорректная цена товара")
                    return@setOnClickListener
                }

                // Добавляем в историю обновленный товар
                val updatedProduct = existingProduct.copy(count = updatedCount, price = price)
                prefsHelper.addProductToHistory(updatedProduct)

                showSuccessDialog("Количество товара '$name' обновлено: $updatedCount шт")
            } else {
                // ЕСЛИ ТОВАРА НЕТ - СОЗДАЕМ НОВЫЙ С ВАЛИДАЦИЕЙ
                val product = Product.createValidatedProduct(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    count = count,
                    price = price,
                    status = ProductStatus.PENDING_ACCEPTANCE
                )

                if (product == null) {
                    showErrorDialog("Некорректные данные товара")
                    return@setOnClickListener
                }

                // Проверяем дубликаты перед добавлением
                if (prefsHelper.hasDuplicateProduct(name, ProductStatus.PENDING_ACCEPTANCE)) {
                    showErrorDialog("Товар с таким названием уже существует в ожидании приемки")
                    return@setOnClickListener
                }

                // Добавляем товар в основное хранилище
                prefsHelper.addProduct(product)

                // ВАЖНО: ДОБАВЛЯЕМ ТОВАР В ИСТОРИЮ (постоянное хранение)
                prefsHelper.addProductToHistory(product)

                showSuccessDialog("Товар '$name' добавлен успешно!")
            }

            // ОБНОВЛЯЕМ ОБЕ ТАБЛИЦЫ после добавления товара
            refreshBothTables()

            dialog.dismiss()
        }

        dialog.show()
    }

    // ПРИНЯТИЕ ВЫБРАННЫХ ТОВАРОВ
    private fun acceptSelectedProducts(selectedProducts: List<Product>) {
        selectedProducts.forEach { product ->
            // ВАЖНО: Товар УЖЕ находится в истории через addProductToHistory()
            // поэтому нам не нужно его туда добавлять повторно

            val existingInStockProduct = prefsHelper.findProductInStockByName(product.name)

            if (existingInStockProduct != null) {
                // Если товар уже есть на складе - обновляем количество
                val updatedCount = existingInStockProduct.count + product.count
                prefsHelper.updateProductCount(existingInStockProduct.id, updatedCount)
                // УДАЛЯЕМ товар из ожидания приемки
                prefsHelper.deleteProduct(product.id)

                // Обновляем товар в истории с пометкой "принят"
                updateProductInHistoryAsAccepted(product.id)
            } else {
                // Если товара нет на складе - меняем статус на IN_STOCK
                prefsHelper.updateProductStatus(product.id, ProductStatus.IN_STOCK)

                // Обновляем товар в истории с пометкой "принят"
                updateProductInHistoryAsAccepted(product.id)
            }
        }

        // Обновляем таблицы после приемки
        refreshBothTables()
    }

    // Обновление товара в истории с пометкой о принятии
    private fun updateProductInHistoryAsAccepted(productId: String) {
        val history = prefsHelper.getProductsHistory().toMutableList()
        val productIndex = history.indexOfFirst { it.id == productId }

        if (productIndex != -1) {
            val product = history[productIndex]
            // Создаем копию товара с пометкой о принятии
            val acceptedProduct = product.copy(
                name = "[ПРИНЯТ] ${product.name}"
            )
            history[productIndex] = acceptedProduct
            prefsHelper.saveProductsHistory(history)
        }
    }

    // МЕТОД: Обновление обеих таблиц
    private fun refreshBothTables() {
        // Верхняя таблица: ВСЕГДА показывает ВСЕ товары из истории
        val updatedHistoryProducts = prefsHelper.getProductsHistory().toMutableList()

        // Нижняя таблица: только товары доступные для приемки (текущие PENDING_ACCEPTANCE)
        val updatedAcceptanceProducts = prefsHelper.getProducts()
            .filter { it.status == ProductStatus.PENDING_ACCEPTANCE }
            .toMutableList()

        acceptanceAdapter.updateData(updatedHistoryProducts, updatedAcceptanceProducts)

        // Показываем сообщение если в нижней таблице нет товаров
        if (updatedAcceptanceProducts.isEmpty()) {
            Toast.makeText(this, "Нет товаров ожидающих приемки", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showSuccessDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Успех")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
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
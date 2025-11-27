package com.example.stockflow.activities

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.adapters.InventoryEditAdapter
import com.example.stockflow.model.*
import com.example.stockflow.utils.SharedPreferencesHelper

class InventoryEditActivity : AppCompatActivity() {
    private lateinit var rvProducts: RecyclerView
    private lateinit var tvTotalProducts: TextView
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var adapter: InventoryEditAdapter

    private val products = mutableListOf<Product>()
    private val actualCounts = mutableMapOf<String, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory_edit)

        prefsHelper = SharedPreferencesHelper(this)
        initViews()
        setupRecyclerView()
        setupClickListeners()
    }

    private fun initViews() {
        rvProducts = findViewById(R.id.rvInventoryProducts)
        tvTotalProducts = findViewById(R.id.tvTotalProducts)
        btnSave = findViewById(R.id.btnSaveInventory)
        btnCancel = findViewById(R.id.btnCancelInventory)
    }

    private fun setupRecyclerView() {
        products.clear()
        products.addAll(prefsHelper.getProducts().filter { it.status == ProductStatus.IN_STOCK })

        products.forEach { product ->
            actualCounts[product.id] = product.count
        }

        tvTotalProducts.text = products.size.toString()

        adapter = InventoryEditAdapter(products, actualCounts) { product, actualCount ->
            actualCounts[product.id] = actualCount
        }

        rvProducts.layoutManager = LinearLayoutManager(this)
        rvProducts.adapter = adapter
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            saveInventory()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun saveInventory() {
        val discrepancies = mutableListOf<Discrepancy>()

        products.forEach { product ->
            val systemCount = product.count
            val actualCount = actualCounts[product.id] ?: systemCount

            // ВАЛИДАЦИЯ: фактическое количество не может быть отрицательным
            if (actualCount < 0) {
                Toast.makeText(this, "Количество товара '${product.name}' не может быть отрицательным", Toast.LENGTH_SHORT).show()
                return
            }

            if (actualCount != product.count) {
                // Используем валидированное обновление
                if (!prefsHelper.updateProductCountWithValidation(product.id, actualCount)) {
                    Toast.makeText(this, "Ошибка обновления количества для '${product.name}'", Toast.LENGTH_SHORT).show()
                    return
                }
            }

            if (actualCount != systemCount) {
                val status = if (actualCount == 0) {
                    DiscrepancyStatus.MISSING_PRODUCT
                } else {
                    DiscrepancyStatus.COUNT_MISMATCH
                }

                discrepancies.add(
                    Discrepancy(
                        productId = product.id,
                        productName = product.name,
                        systemCount = systemCount,
                        actualCount = actualCount,
                        difference = actualCount - systemCount,
                        status = status
                    )
                )
            }
        }

        val report = InventoryReport.createNew(
            totalProducts = products.size,
            discrepancies = discrepancies,
            userId = "current_user"
        )

        prefsHelper.saveInventoryReport(report)

        val message = if (discrepancies.isEmpty()) {
            "Инвентаризация завершена! Все количества совпадают."
        } else {
            "Инвентаризация завершена! Найдено ${discrepancies.size} несоответствий. Количества товаров обновлены."
        }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
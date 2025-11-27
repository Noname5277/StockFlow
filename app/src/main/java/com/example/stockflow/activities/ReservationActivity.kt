package com.example.stockflow.activities

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.adapters.ProductAdapter
import com.example.stockflow.model.Product
import com.example.stockflow.model.ProductStatus
import com.example.stockflow.utils.SharedPreferencesHelper

class ReservationActivity : AppCompatActivity() {
    private lateinit var rvProducts: RecyclerView
    private lateinit var btnReturn: Button
    private lateinit var btnReserve: Button
    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var adapter: ProductAdapter

    private val selectedProducts = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservation)

        prefsHelper = SharedPreferencesHelper(this)
        initViews()
        setupRecyclerView()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        setupRecyclerView()
    }

    private fun initViews() {
        rvProducts = findViewById(R.id.rvProducts)
        btnReturn = findViewById(R.id.btnReturn)
        btnReserve = findViewById(R.id.btnReserve)
    }

    private fun setupRecyclerView() {
        val products = prefsHelper.getProducts().filter { it.status == ProductStatus.RESERVED }
        adapter = ProductAdapter(products.toMutableList(), true,
            onProductChecked = { product, isChecked ->
                if (isChecked) {
                    selectedProducts.add(product)
                } else {
                    selectedProducts.remove(product)
                }
                updateReserveButtonText()
            },
            onProductLongClick = { product ->
                Toast.makeText(this, "Долгое нажатие на ${product.name}", Toast.LENGTH_SHORT).show()
            }
        )
        rvProducts.layoutManager = LinearLayoutManager(this)
        rvProducts.adapter = adapter
    }

    private fun setupClickListeners() {
        btnReturn.setOnClickListener {
            finish()
        }

        btnReserve.setOnClickListener {
            if (selectedProducts.isNotEmpty()) {
                shipToShipping()
            } else {
                Toast.makeText(this, "Пожалуйста, выберите товары для отправки", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateReserveButtonText() {
        btnReserve.text = if (selectedProducts.isNotEmpty()) {
            "ОТПРАВИТЬ (${selectedProducts.size})"
        } else {
            "ОТПРАВИТЬ"
        }
    }

    private fun shipToShipping() {
        // Отправляем товары в Shipping (меняем статус на SHIPPED)
        // Остатки уже были уменьшены при резервации, поэтому здесь только меняем статус
        selectedProducts.forEach { product ->
            prefsHelper.updateProductStatus(product.id, ProductStatus.SHIPPED)
        }

        Toast.makeText(this,
            "${selectedProducts.size} товаров отправлено успешно",
            Toast.LENGTH_LONG
        ).show()

        clearSelection()
        finish()
    }

    private fun clearSelection() {
        selectedProducts.clear()
        updateReserveButtonText()
        adapter.clearSelection()
    }
}
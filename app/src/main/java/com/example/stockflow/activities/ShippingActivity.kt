package com.example.stockflow.activities

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.adapters.ProductAdapter
import com.example.stockflow.model.ProductStatus
import com.example.stockflow.utils.SharedPreferencesHelper

class ShippingActivity : AppCompatActivity() {
    private lateinit var rvProducts: RecyclerView
    private lateinit var btnReturn: Button
    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shipping)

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
    }

    private fun setupRecyclerView() {
        // Показываем только товары со статусом SHIPPED (история)
        val products = prefsHelper.getProducts().filter { it.status == ProductStatus.SHIPPED }
        // showCheckboxes = false - убираем чекбоксы, т.к. это только просмотр
        adapter = ProductAdapter(products.toMutableList(), false,
            onProductChecked = { _, _ -> },
            onProductLongClick = { _ -> }
        )
        rvProducts.layoutManager = LinearLayoutManager(this)
        rvProducts.adapter = adapter
    }

    private fun setupClickListeners() {
        btnReturn.setOnClickListener {
            finish()
        }
    }
}
package com.example.stockflow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.model.Product
import java.text.DecimalFormat

class AcceptanceAdapter(
    private var pendingProducts: MutableList<Product>,
    private var acceptanceProducts: MutableList<Product>
) {
    private val decimalFormat = DecimalFormat("#.##")

    val pendingAdapter = PendingProductAdapter(pendingProducts)
    val acceptanceAdapter = AcceptanceProductAdapter(acceptanceProducts)

    fun getSelectedProducts(): List<Product> {
        return acceptanceAdapter.getSelectedProducts()
    }

    fun updateData(newPendingProducts: List<Product>, newAcceptanceProducts: List<Product>) {
        pendingProducts.clear()
        pendingProducts.addAll(newPendingProducts)

        acceptanceProducts.clear()
        acceptanceProducts.addAll(newAcceptanceProducts)

        pendingAdapter.notifyDataSetChanged()
        acceptanceAdapter.notifyDataSetChanged()
        acceptanceAdapter.clearSelection()
    }

    fun updateAcceptanceTableOnly(newAcceptanceProducts: List<Product>) {
        acceptanceProducts.clear()
        acceptanceProducts.addAll(newAcceptanceProducts)
        acceptanceAdapter.notifyDataSetChanged()
        acceptanceAdapter.clearSelection()
    }

    inner class PendingProductAdapter(private val products: MutableList<Product>) :
        RecyclerView.Adapter<PendingProductAdapter.ViewHolder>() {

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvId: TextView = itemView.findViewById(R.id.tvId)
            val tvName: TextView = itemView.findViewById(R.id.tvName)
            val tvCount: TextView = itemView.findViewById(R.id.tvCount)
            val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
            val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_product, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val product = products[position]
            holder.tvId.text = product.id.take(6)
            holder.tvName.text = product.name
            holder.tvCount.text = product.count.toString()
            holder.tvPrice.text = "${decimalFormat.format(product.price)} ₽"
            holder.tvStatus.text = "Ожидает"
        }

        override fun getItemCount() = products.size
    }

    inner class AcceptanceProductAdapter(private val products: MutableList<Product>) :
        RecyclerView.Adapter<AcceptanceProductAdapter.ViewHolder>() {

        private val selectedProducts = mutableSetOf<String>()

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvId: TextView = itemView.findViewById(R.id.tvId)
            val tvName: TextView = itemView.findViewById(R.id.tvName)
            val tvCount: TextView = itemView.findViewById(R.id.tvCount)
            val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
            val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
            val cbSelect: CheckBox = itemView.findViewById(R.id.cbSelect)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_product_acceptance, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val product = products[position]
            holder.tvId.text = product.id.take(6)
            holder.tvName.text = product.name
            holder.tvCount.text = product.count.toString()
            holder.tvPrice.text = "${decimalFormat.format(product.price)} ₽"
            holder.tvStatus.text = "Ожидает"

            holder.cbSelect.setOnCheckedChangeListener(null)
            holder.cbSelect.isChecked = selectedProducts.contains(product.id)

            holder.cbSelect.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedProducts.add(product.id)
                } else {
                    selectedProducts.remove(product.id)
                }
            }
        }

        override fun getItemCount() = products.size

        fun getSelectedProducts(): List<Product> {
            return products.filter { selectedProducts.contains(it.id) }
        }

        fun clearSelection() {
            selectedProducts.clear()
            notifyDataSetChanged()
        }
    }
}
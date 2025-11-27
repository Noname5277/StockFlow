package com.example.stockflow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.model.Product

class InventoryEditAdapter(
    private var products: MutableList<Product>,
    private val actualCounts: MutableMap<String, Int>,
    private val onProductChanged: (Product, Int) -> Unit = { _, _ -> }
) : RecyclerView.Adapter<InventoryEditAdapter.ViewHolder>() {

    private var selectedPosition = -1

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvSystemCount: TextView = itemView.findViewById(R.id.tvSystemCount)
        val etActualCount: EditText = itemView.findViewById(R.id.etActualCount)
        val btnRemove: Button = itemView.findViewById(R.id.btnRemove)
        val rootLayout: View = itemView.findViewById(R.id.rootLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventory_edit, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]

        holder.tvName.text = product.name
        holder.tvSystemCount.text = product.count.toString()

        // Set actual count from the map
        val actualCount = actualCounts[product.id] ?: product.count
        holder.etActualCount.setText(actualCount.toString())

        // Highlight selected item
        if (position == selectedPosition) {
            holder.rootLayout.isSelected = true
            holder.rootLayout.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.selected_item_color)
            )
        } else {
            holder.rootLayout.isSelected = false
            holder.rootLayout.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.default_item_color)
            )
        }

        // Item click listener
        holder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
        }

        // Remove button - set actual count to 0
        holder.btnRemove.setOnClickListener {
            holder.etActualCount.setText("0")
            val actualCount = 0
            actualCounts[product.id] = actualCount
            onProductChanged(product, actualCount)
        }

        // Listen for text changes in real-time
        holder.etActualCount.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                updateActualCount(holder, product)
            }
        }

        // Handle Enter key
        holder.etActualCount.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                updateActualCount(holder, product)
                true
            } else {
                false
            }
        }
    }

    private fun updateActualCount(holder: ViewHolder, product: Product) {
        val actualCount = holder.etActualCount.text.toString().toIntOrNull() ?: 0
        actualCounts[product.id] = actualCount
        onProductChanged(product, actualCount)
    }

    override fun getItemCount() = products.size

    fun updateProducts(newProducts: MutableList<Product>) {
        products.clear()
        products.addAll(newProducts)
        selectedPosition = -1
        notifyDataSetChanged()
    }

    fun clearSelection() {
        val previousPosition = selectedPosition
        selectedPosition = -1
        notifyItemChanged(previousPosition)
    }
}
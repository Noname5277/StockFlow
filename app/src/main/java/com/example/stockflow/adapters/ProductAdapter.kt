package com.example.stockflow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.model.Product
import com.example.stockflow.model.ProductStatus
import java.text.DecimalFormat

class ProductAdapter(
    private var products: MutableList<Product>,
    private val showCheckboxes: Boolean = false,
    private val onProductChecked: (Product, Boolean) -> Unit = { _, _ -> },
    private val onProductLongClick: (Product) -> Unit = { _ -> }
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val selectedItems = mutableSetOf<String>() // Храним ID товаров
    private val decimalFormat = DecimalFormat("#.##")
    private var selectedPosition = RecyclerView.NO_POSITION

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.cbSelect)
        val tvId: TextView = itemView.findViewById(R.id.tvProductId)
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvCount: TextView = itemView.findViewById(R.id.tvProductCount)
        val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val tvStatus: TextView = itemView.findViewById(R.id.tvProductStatus)
        val rootLayout: View = itemView.findViewById(R.id.rootLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_with_checkbox, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val context = holder.itemView.context

        // Устанавливаем данные
        holder.tvId.text = "ID: ${product.id.take(8)}"
        holder.tvName.text = product.name
        holder.tvCount.text = "${product.count} шт"
        holder.tvPrice.text = "${decimalFormat.format(product.price)} ₽"

        // Отображаем статус
        val statusText = if (product.minStock > 0) {
            "${getStatusText(product.status)} (мин: ${product.minStock})"
        } else {
            getStatusText(product.status)
        }
        holder.tvStatus.text = statusText

        // 🔴 ИСПРАВЛЕНИЕ: Убираем принудительную установку черного цвета
        // Оставляем только цвет для статусов и предупреждений
        when {
            product.count <= 0 -> {
                // Товар закончился - красный цвет
                holder.tvCount.setTextColor(ContextCompat.getColor(context, R.color.status_error))
                holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.status_error))
                holder.tvStatus.text = "🚨 ЗАКОНЧИЛСЯ!"
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_error))
            }
            product.minStock > 0 && product.count <= product.minStock -> {
                // Товар ниже минимального запаса - оранжевый/желтый цвет
                holder.tvCount.setTextColor(ContextCompat.getColor(context, R.color.status_warning))
                holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.status_warning))
                holder.tvStatus.text = "⚠ НИЗКИЙ ЗАПАС"
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_warning))
            }
            else -> {
                // Нормальный запас - БЕЛЫЙ цвет (вместо черного)
                holder.tvCount.setTextColor(ContextCompat.getColor(context, R.color.white))
                holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.white))
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_success))
                holder.tvStatus.text = statusText
            }
        }

        // Цена и ID всегда белого цвета
        holder.tvPrice.setTextColor(ContextCompat.getColor(context, R.color.white))
        holder.tvId.setTextColor(ContextCompat.getColor(context, R.color.white))

        // Настройка чекбокса
        holder.checkBox.visibility = if (showCheckboxes) View.VISIBLE else View.GONE

        // ВАЖНО: Убираем предыдущий слушатель чтобы избежать рекурсии
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = selectedItems.contains(product.id)

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedItems.add(product.id)
            } else {
                selectedItems.remove(product.id)
            }
            onProductChecked(product, isChecked)
        }

        // Визуальное выделение (только когда чекбоксы отключены)
        updateItemBackground(holder, position)

        // Обработчик клика на весь элемент
        holder.itemView.setOnClickListener {
            if (showCheckboxes) {
                // В режиме чекбоксов - переключаем чекбокс
                holder.checkBox.isChecked = !holder.checkBox.isChecked
            } else {
                // В режиме без чекбоксов - просто выделяем элемент
                val previousPosition = selectedPosition
                selectedPosition = holder.bindingAdapterPosition

                if (previousPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(previousPosition)
                }
                if (selectedPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(selectedPosition)
                }
            }
        }

        // Долгое нажатие
        holder.itemView.setOnLongClickListener {
            onProductLongClick(product)
            true
        }
    }

    private fun updateItemBackground(holder: ProductViewHolder, position: Int) {
        if (!showCheckboxes && position == selectedPosition) {
            holder.rootLayout.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.selected_item_color)
            )
        } else {
            holder.rootLayout.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.default_item_color)
            )
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: MutableList<Product>) {
        products.clear()
        products.addAll(newProducts)
        selectedItems.clear()
        selectedPosition = RecyclerView.NO_POSITION
        notifyDataSetChanged()
    }

    fun getSelectedProducts(): List<Product> {
        return products.filter { selectedItems.contains(it.id) }
    }

    fun clearSelection() {
        selectedItems.clear()
        selectedPosition = RecyclerView.NO_POSITION
        notifyDataSetChanged()
    }

    fun selectAll() {
        selectedItems.clear()
        selectedItems.addAll(products.map { it.id })
        notifyDataSetChanged()
    }

    fun getSelectedProduct(): Product? {
        return if (selectedPosition != RecyclerView.NO_POSITION && selectedPosition < products.size) {
            products[selectedPosition]
        } else {
            null
        }
    }

    private fun getStatusText(status: ProductStatus): String {
        return when (status) {
            ProductStatus.PENDING_ACCEPTANCE -> "Ожидает приемки"
            ProductStatus.IN_STOCK -> "На складе"
            ProductStatus.RESERVED -> "Зарезервирован"
            ProductStatus.SHIPPED -> "Отгружен"
        }
    }
}
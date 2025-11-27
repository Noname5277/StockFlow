package com.example.stockflow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.model.InventoryReport

class InventoryReportsAdapter(
    private var reports: MutableList<InventoryReport>,
    private val onReportClicked: (InventoryReport) -> Unit = { _ -> }
) : RecyclerView.Adapter<InventoryReportsAdapter.ViewHolder>() {

    private var selectedPosition = -1

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvReportDate: TextView = itemView.findViewById(R.id.tvReportDate)
        val tvTotalProducts: TextView = itemView.findViewById(R.id.tvTotalProducts)
        val tvDiscrepancies: TextView = itemView.findViewById(R.id.tvDiscrepancies)
        val tvMissingProducts: TextView = itemView.findViewById(R.id.tvMissingProducts)
        val rootLayout: View = itemView.findViewById(R.id.rootLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventory_report, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val report = reports[position]

        holder.tvReportDate.text = "Date: ${report.dateTime}"
        holder.tvTotalProducts.text = report.totalProducts.toString()
        holder.tvDiscrepancies.text = report.totalDiscrepancies.toString()
        holder.tvMissingProducts.text = report.missingProducts.toString()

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
            onReportClicked(report)
        }
    }

    override fun getItemCount() = reports.size

    fun updateReports(newReports: MutableList<InventoryReport>) {
        reports.clear()
        reports.addAll(newReports)
        selectedPosition = -1
        notifyDataSetChanged()
    }

    fun clearSelection() {
        val previousPosition = selectedPosition
        selectedPosition = -1
        notifyItemChanged(previousPosition)
    }
}
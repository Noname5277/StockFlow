package com.example.stockflow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.model.Discrepancy
import com.example.stockflow.model.DiscrepancyStatus

class ReportDiscrepanciesAdapter(
    private var discrepancies: MutableList<Discrepancy>
) : RecyclerView.Adapter<ReportDiscrepanciesAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvSystemCount: TextView = itemView.findViewById(R.id.tvSystemCount)
        val tvActualCount: TextView = itemView.findViewById(R.id.tvActualCount)
        val tvDifference: TextView = itemView.findViewById(R.id.tvDifference)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report_discrepancy, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val discrepancy = discrepancies[position]

        holder.tvProductName.text = discrepancy.productName
        holder.tvSystemCount.text = discrepancy.systemCount.toString()
        holder.tvActualCount.text = discrepancy.actualCount.toString()
        holder.tvDifference.text = discrepancy.difference.toString()

        // Set status text and color based on discrepancy type - ПЕРЕВОД НА РУССКИЙ
        when (discrepancy.status) {
            DiscrepancyStatus.MISSING_PRODUCT -> {
                holder.tvStatus.text = "ОТСУТСТВУЕТ"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.missing_product_color)
                )
                holder.tvStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.white)
                )
            }
            DiscrepancyStatus.COUNT_MISMATCH -> {
                holder.tvStatus.text = "РАЗНИЦА В КОЛИЧЕСТВЕ"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.count_mismatch_color)
                )
                holder.tvStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.black)
                )
            }
            DiscrepancyStatus.EXTRA_PRODUCT -> {
                holder.tvStatus.text = "ЛИШНИЙ ТОВАР"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.selected_item_color)
                )
                holder.tvStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.black)
                )
            }
        }
    }

    override fun getItemCount() = discrepancies.size

    fun updateDiscrepancies(newDiscrepancies: MutableList<Discrepancy>) {
        discrepancies.clear()
        discrepancies.addAll(newDiscrepancies)
        notifyDataSetChanged()
    }
}
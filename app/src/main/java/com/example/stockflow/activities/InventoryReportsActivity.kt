package com.example.stockflow.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockflow.R
import com.example.stockflow.adapters.InventoryReportsAdapter
import com.example.stockflow.adapters.ReportDiscrepanciesAdapter
import com.example.stockflow.model.InventoryReport
import com.example.stockflow.utils.SharedPreferencesHelper

class InventoryReportsActivity : AppCompatActivity() {
    private lateinit var rvReports: RecyclerView
    private lateinit var rvDiscrepancies: RecyclerView
    private lateinit var btnReturn: Button
    private lateinit var btnCloseDetails: Button
    private lateinit var tvNoReports: TextView
    private lateinit var tvReportsSummary: TextView
    private lateinit var svReportDetails: ScrollView
    private lateinit var tvReportTitle: TextView
    private lateinit var tvReportDate: TextView
    private lateinit var tvReportTotalProducts: TextView
    private lateinit var tvReportDiscrepancies: TextView
    private lateinit var tvReportMissingProducts: TextView
    private lateinit var tvReportCountMismatches: TextView
    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var reportsAdapter: InventoryReportsAdapter
    private lateinit var discrepanciesAdapter: ReportDiscrepanciesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory_reports)

        prefsHelper = SharedPreferencesHelper(this)
        initViews()
        setupRecyclerView()
        setupClickListeners()
    }

    private fun initViews() {
        rvReports = findViewById(R.id.rvInventoryReports)
        rvDiscrepancies = findViewById(R.id.rvReportDiscrepancies)
        btnReturn = findViewById(R.id.btnReturn)
        btnCloseDetails = findViewById(R.id.btnCloseDetails)
        tvNoReports = findViewById(R.id.tvNoReports)
        tvReportsSummary = findViewById(R.id.tvReportsSummary)
        svReportDetails = findViewById(R.id.svReportDetails)
        tvReportTitle = findViewById(R.id.tvReportTitle)
        tvReportDate = findViewById(R.id.tvReportDate)
        tvReportTotalProducts = findViewById(R.id.tvReportTotalProducts)
        tvReportDiscrepancies = findViewById(R.id.tvReportDiscrepancies)
        tvReportMissingProducts = findViewById(R.id.tvReportMissingProducts)
        tvReportCountMismatches = findViewById(R.id.tvReportCountMismatches)
    }

    private fun setupRecyclerView() {
        val reports = prefsHelper.getInventoryReports().toMutableList()

        // ИСПРАВЛЕНИЕ: Показываем реальное количество отчетов
        tvReportsSummary.text = "Всего отчётов: ${reports.size}"

        if (reports.isEmpty()) {
            tvNoReports.visibility = TextView.VISIBLE
            rvReports.visibility = RecyclerView.GONE
        } else {
            tvNoReports.visibility = TextView.GONE
            rvReports.visibility = RecyclerView.VISIBLE

            reportsAdapter = InventoryReportsAdapter(reports) { report ->
                showReportDetails(report)
            }

            rvReports.layoutManager = LinearLayoutManager(this)
            rvReports.adapter = reportsAdapter
        }

        // Setup discrepancies adapter
        discrepanciesAdapter = ReportDiscrepanciesAdapter(mutableListOf())
        rvDiscrepancies.layoutManager = LinearLayoutManager(this)
        rvDiscrepancies.adapter = discrepanciesAdapter
    }

    private fun setupClickListeners() {
        btnReturn.setOnClickListener {
            finish()
        }

        btnCloseDetails.setOnClickListener {
            hideReportDetails()
        }
    }

    private fun showReportDetails(report: InventoryReport) {
        // Update report details - ПОЛНЫЙ ПЕРЕВОД
        tvReportTitle.text = "Отчёт от ${report.dateTime}"
        tvReportDate.text = "Дата: ${report.dateTime}"
        tvReportTotalProducts.text = report.totalProducts.toString()
        tvReportDiscrepancies.text = report.totalDiscrepancies.toString()
        tvReportMissingProducts.text = report.missingProducts.toString()
        tvReportCountMismatches.text = report.countMismatches.toString()

        // Update discrepancies list
        discrepanciesAdapter.updateDiscrepancies(report.discrepancies.toMutableList())

        // Show details section
        svReportDetails.visibility = ScrollView.VISIBLE
        rvReports.visibility = RecyclerView.GONE
        btnReturn.visibility = Button.GONE
    }

    private fun hideReportDetails() {
        svReportDetails.visibility = ScrollView.GONE
        rvReports.visibility = RecyclerView.VISIBLE
        btnReturn.visibility = Button.VISIBLE
        reportsAdapter.clearSelection()
    }
}
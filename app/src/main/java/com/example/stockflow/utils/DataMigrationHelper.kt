package com.example.stockflow.utils

import android.content.Context
import android.util.Log
import com.example.stockflow.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DataMigrationHelper(private val context: Context) {
    private val sharedPreferences = context.getSharedPreferences("StockFlowPrefs", Context.MODE_PRIVATE)
    private val databaseManager = DatabaseManager(context)
    private val gson = Gson()

    companion object {
        private const val TAG = "DataMigrationHelper"
        private const val MIGRATION_COMPLETED_KEY = "migration_completed"
    }

    fun migrateData(): Boolean {
        return try {
            if (isMigrationCompleted()) {
                Log.d(TAG, "Миграция уже была выполнена ранее")
                return true
            }

            Log.d(TAG, "Начало миграции данных...")

            var success = true

            if (!migrateUsers()) {
                Log.e(TAG, "Ошибка миграции пользователей")
                success = false
            }

            if (!migrateProducts()) {
                Log.e(TAG, "Ошибка миграции товаров")
                success = false
            }

            if (!migrateInventoryReports()) {
                Log.e(TAG, "Ошибка миграции отчетов")
                success = false
            }

            if (success) {
                markMigrationCompleted()
                Log.d(TAG, "Миграция данных успешно завершена")
            } else {
                Log.e(TAG, "Миграция данных завершена с ошибками")
            }

            success
        } catch (e: Exception) {
            Log.e(TAG, "Критическая ошибка при миграции данных: ${e.message}", e)
            false
        }
    }

    private fun migrateUsers(): Boolean {
        return try {
            val usersJson = sharedPreferences.getString("users", "[]")
            val type = object : TypeToken<List<User>>() {}.type
            val users = gson.fromJson<List<User>>(usersJson, type) ?: emptyList()

            Log.d(TAG, "Найдено пользователей для миграции: ${users.size}")

            var migratedCount = 0
            users.forEach { user ->
                if (databaseManager.saveUser(user)) {
                    migratedCount++
                } else {
                    Log.w(TAG, "Не удалось мигрировать пользователя: ${user.login}")
                }
            }

            Log.d(TAG, "Успешно мигрировано пользователей: $migratedCount из ${users.size}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка миграции пользователей: ${e.message}", e)
            false
        }
    }

    private fun migrateProducts(): Boolean {
        return try {
            val productsJson = sharedPreferences.getString("products", "[]")
            val type = object : TypeToken<List<Product>>() {}.type
            val products = gson.fromJson<List<Product>>(productsJson, type) ?: emptyList()

            Log.d(TAG, "Найдено товаров для миграции: ${products.size}")

            var migratedCount = 0
            var skippedCount = 0

            products.forEach { product ->
                if (product.isValid()) {
                    if (databaseManager.addProduct(product)) {
                        migratedCount++
                    } else {
                        Log.w(TAG, "Не удалось мигрировать товар: ${product.name} (ID: ${product.id})")
                        skippedCount++
                    }
                } else {
                    Log.w(TAG, "Пропущен невалидный товар: ${product.name} (ID: ${product.id})")
                    skippedCount++
                }
            }

            Log.d(TAG, "Успешно мигрировано товаров: $migratedCount из ${products.size}, пропущено: $skippedCount")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка миграции товаров: ${e.message}", e)
            false
        }
    }

    private fun migrateInventoryReports(): Boolean {
        return try {
            val reportsJson = sharedPreferences.getString("inventory_reports", "[]")
            val type = object : TypeToken<List<InventoryReport>>() {}.type
            val reports = gson.fromJson<List<InventoryReport>>(reportsJson, type) ?: emptyList()

            Log.d(TAG, "Найдено отчетов для миграции: ${reports.size}")

            var migratedCount = 0
            var skippedCount = 0

            reports.forEach { report ->
                if (isValidReport(report)) {
                    if (databaseManager.saveInventoryReport(report)) {
                        migratedCount++
                    } else {
                        Log.w(TAG, "Не удалось мигрировать отчет: ${report.id} от ${report.dateTime}")
                        skippedCount++
                    }
                } else {
                    Log.w(TAG, "Пропущен невалидный отчет: ${report.id}")
                    skippedCount++
                }
            }

            Log.d(TAG, "Успешно мигрировано отчетов: $migratedCount из ${reports.size}, пропущено: $skippedCount")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка миграции отчетов: ${e.message}", e)
            false
        }
    }

    private fun isValidReport(report: InventoryReport): Boolean {
        return report.id.isNotBlank() &&
                report.dateTime.isNotBlank() &&
                report.totalProducts >= 0 &&
                report.totalDiscrepancies >= 0 &&
                report.missingProducts >= 0 &&
                report.countMismatches >= 0 &&
                report.userId.isNotBlank() &&
                report.discrepancies.all { isValidDiscrepancy(it) }
    }

    private fun isValidDiscrepancy(discrepancy: Discrepancy): Boolean {
        return discrepancy.productId.isNotBlank() &&
                discrepancy.productName.isNotBlank() &&
                discrepancy.systemCount >= 0 &&
                discrepancy.actualCount >= 0
    }

    private fun isMigrationCompleted(): Boolean {
        return sharedPreferences.getBoolean(MIGRATION_COMPLETED_KEY, false)
    }

    private fun markMigrationCompleted() {
        sharedPreferences.edit().putBoolean(MIGRATION_COMPLETED_KEY, true).apply()
        Log.d(TAG, "Миграция помечена как завершенная")
    }

    fun resetMigrationStatus() {
        sharedPreferences.edit().remove(MIGRATION_COMPLETED_KEY).apply()
        Log.d(TAG, "Статус миграции сброшен")
    }
}
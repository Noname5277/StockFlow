package com.example.stockflow.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.stockflow.R
import com.example.stockflow.model.ProductStatus
import com.example.stockflow.utils.DataMigrationHelper
import com.example.stockflow.utils.SharedPreferencesHelper

class MainActivity : AppCompatActivity() {

    private var debugClickCount = 0
    private var lastClickTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация миграции данных из SharedPreferences в SQLite
        val migrationHelper = DataMigrationHelper(this)
        migrationHelper.migrateData()

        val btnAcceptance = findViewById<Button>(R.id.btnAcceptance)
        val btnInventory = findViewById<Button>(R.id.btnInventory)
        val btnReservation = findViewById<Button>(R.id.btnReservation)
        val btnShipping = findViewById<Button>(R.id.btnShipping)
        val btnReports = findViewById<Button>(R.id.btnReports)

        btnAcceptance.setOnClickListener {
            startActivity(Intent(this, AcceptanceActivity::class.java))
        }

        btnInventory.setOnClickListener {
            startActivity(Intent(this, InventoryActivity::class.java))
        }

        btnReservation.setOnClickListener {
            startActivity(Intent(this, ReservationActivity::class.java))
        }

        btnShipping.setOnClickListener {
            startActivity(Intent(this, ShippingActivity::class.java))
        }

        btnReports.setOnClickListener {
            startActivity(Intent(this, InventoryReportsActivity::class.java))
        }

        // Скрытая кнопка отладки по 5-кратному нажатию на заголовок
        val title = findViewById<View>(android.R.id.title)
        title?.setOnClickListener {
            checkDebugClick()
        }

        // Или по 5-кратному нажатию на фон
        val rootLayout = findViewById<View>(android.R.id.content)
        rootLayout.setOnClickListener {
            checkDebugClick()
        }
    }

    private fun checkDebugClick() {
        val currentTime = System.currentTimeMillis()

        if (currentTime - lastClickTime < 1000) { // 1 секунда между кликами
            debugClickCount++
        } else {
            debugClickCount = 1
        }

        lastClickTime = currentTime

        if (debugClickCount >= 5) {
            debugClickCount = 0
            showDebugMenu()
            Toast.makeText(this, "🔧 Отладочное меню открыто", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDebugMenu() {
        val items = arrayOf(
            "🗑️ Очистить все данные",
            "📊 Показать статистику данных",
            "🔄 Сбросить статус миграции",
            "❌ Закрыть"
        )

        AlertDialog.Builder(this)
            .setTitle("🔧 Отладочное меню")
            .setItems(items) { dialog, which ->
                when (which) {
                    0 -> showClearDataConfirmationDialog()
                    1 -> showDataStatistics()
                    2 -> resetMigrationStatus()
                    3 -> dialog.dismiss()
                }
            }
            .setNegativeButton("Отмена") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showClearDataConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ ОЧИСТКА ВСЕХ ДАННЫХ")
            .setMessage("Вы уверены, что хотите удалить ВСЕ данные?\n\n" +
                    "Это действие удалит:\n" +
                    "• Все товары\n" +
                    "• Все отчеты инвентаризации\n" +
                    "• Всю историю приемки\n" +
                    "• Все резервации и отгрузки\n" +
                    "• Всех пользователей\n\n" +
                    "Действие НЕОБРАТИМО!")
            .setPositiveButton("🗑️ УДАЛИТЬ ВСЁ") { dialog, _ ->
                clearAllData()
                dialog.dismiss()
            }
            .setNegativeButton("❌ ОТМЕНА") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun clearAllData() {
        val prefsHelper = SharedPreferencesHelper(this)
        prefsHelper.clearAllData()

        Toast.makeText(this, "✅ Все данные успешно очищены!", Toast.LENGTH_LONG).show()

        // Перезапускаем активность для обновления интерфейса
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun showDataStatistics() {
        val prefsHelper = SharedPreferencesHelper(this)
        val products = prefsHelper.getProducts()
        val reports = prefsHelper.getInventoryReports()
        val history = prefsHelper.getProductsHistory()
        val users = prefsHelper.getUsers()

        val message = """
            📊 Статистика данных:
            
            👥 Пользователи: ${users.size}
            
            📦 Товары: ${products.size}
            ├── На складе: ${products.count { it.status == ProductStatus.IN_STOCK }}
            ├── Ожидают приемки: ${products.count { it.status == ProductStatus.PENDING_ACCEPTANCE }}
            ├── Зарезервированы: ${products.count { it.status == ProductStatus.RESERVED }}
            └── Отгружены: ${products.count { it.status == ProductStatus.SHIPPED }}
            
            📋 Отчеты инвентаризации: ${reports.size}
            
            📚 История приемки: ${history.size}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Статистика данных")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun resetMigrationStatus() {
        val migrationHelper = DataMigrationHelper(this)
        migrationHelper.resetMigrationStatus()

        Toast.makeText(this, "✅ Статус миграции сброшен!", Toast.LENGTH_SHORT).show()

        AlertDialog.Builder(this)
            .setTitle("Сброс миграции")
            .setMessage("Статус миграции был сброшен. При следующем запуске данные будут мигрированы заново.")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
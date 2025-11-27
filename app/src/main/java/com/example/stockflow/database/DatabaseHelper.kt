package com.example.stockflow.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.stockflow.model.*
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "StockFlow.db"
        private const val DATABASE_VERSION = 1

        // Таблица пользователей
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_LOGIN = "login"
        private const val COLUMN_USER_PASSWORD = "password"

        // Таблица товаров
        private const val TABLE_PRODUCTS = "products"
        private const val COLUMN_PRODUCT_ID = "id"
        private const val COLUMN_PRODUCT_NAME = "name"
        private const val COLUMN_PRODUCT_COUNT = "count"
        private const val COLUMN_PRODUCT_PRICE = "price"
        private const val COLUMN_PRODUCT_STATUS = "status"
        private const val COLUMN_PRODUCT_MIN_STOCK = "min_stock"
        private const val COLUMN_PRODUCT_DATE_ADDED = "date_added"

        // Таблица отчетов инвентаризации
        private const val TABLE_INVENTORY_REPORTS = "inventory_reports"
        private const val COLUMN_REPORT_ID = "id"
        private const val COLUMN_REPORT_DATE_TIME = "date_time"
        private const val COLUMN_REPORT_TOTAL_PRODUCTS = "total_products"
        private const val COLUMN_REPORT_TOTAL_DISCREPANCIES = "total_discrepancies"
        private const val COLUMN_REPORT_MISSING_PRODUCTS = "missing_products"
        private const val COLUMN_REPORT_COUNT_MISMATCHES = "count_mismatches"
        private const val COLUMN_REPORT_USER_ID = "user_id"

        // Таблица расхождений
        private const val TABLE_DISCREPANCIES = "discrepancies"
        private const val COLUMN_DISCREPANCY_ID = "id"
        private const val COLUMN_DISCREPANCY_REPORT_ID = "report_id"
        private const val COLUMN_DISCREPANCY_PRODUCT_ID = "product_id"
        private const val COLUMN_DISCREPANCY_PRODUCT_NAME = "product_name"
        private const val COLUMN_DISCREPANCY_SYSTEM_COUNT = "system_count"
        private const val COLUMN_DISCREPANCY_ACTUAL_COUNT = "actual_count"
        private const val COLUMN_DISCREPANCY_DIFFERENCE = "difference"
        private const val COLUMN_DISCREPANCY_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Создание таблицы пользователей
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_LOGIN TEXT PRIMARY KEY,
                $COLUMN_USER_PASSWORD TEXT NOT NULL
            )
        """.trimIndent()

        // Создание таблицы товаров
        val createProductsTable = """
            CREATE TABLE $TABLE_PRODUCTS (
                $COLUMN_PRODUCT_ID TEXT PRIMARY KEY,
                $COLUMN_PRODUCT_NAME TEXT NOT NULL,
                $COLUMN_PRODUCT_COUNT INTEGER NOT NULL,
                $COLUMN_PRODUCT_PRICE REAL NOT NULL,
                $COLUMN_PRODUCT_STATUS TEXT NOT NULL,
                $COLUMN_PRODUCT_MIN_STOCK INTEGER DEFAULT 0,
                $COLUMN_PRODUCT_DATE_ADDED INTEGER NOT NULL
            )
        """.trimIndent()

        // Создание таблицы отчетов
        val createReportsTable = """
            CREATE TABLE $TABLE_INVENTORY_REPORTS (
                $COLUMN_REPORT_ID TEXT PRIMARY KEY,
                $COLUMN_REPORT_DATE_TIME TEXT NOT NULL,
                $COLUMN_REPORT_TOTAL_PRODUCTS INTEGER NOT NULL,
                $COLUMN_REPORT_TOTAL_DISCREPANCIES INTEGER NOT NULL,
                $COLUMN_REPORT_MISSING_PRODUCTS INTEGER NOT NULL,
                $COLUMN_REPORT_COUNT_MISMATCHES INTEGER NOT NULL,
                $COLUMN_REPORT_USER_ID TEXT NOT NULL
            )
        """.trimIndent()

        // Создание таблицы расхождений
        val createDiscrepanciesTable = """
            CREATE TABLE $TABLE_DISCREPANCIES (
                $COLUMN_DISCREPANCY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DISCREPANCY_REPORT_ID TEXT NOT NULL,
                $COLUMN_DISCREPANCY_PRODUCT_ID TEXT NOT NULL,
                $COLUMN_DISCREPANCY_PRODUCT_NAME TEXT NOT NULL,
                $COLUMN_DISCREPANCY_SYSTEM_COUNT INTEGER NOT NULL,
                $COLUMN_DISCREPANCY_ACTUAL_COUNT INTEGER NOT NULL,
                $COLUMN_DISCREPANCY_DIFFERENCE INTEGER NOT NULL,
                $COLUMN_DISCREPANCY_STATUS TEXT NOT NULL,
                FOREIGN KEY ($COLUMN_DISCREPANCY_REPORT_ID) REFERENCES $TABLE_INVENTORY_REPORTS($COLUMN_REPORT_ID)
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createProductsTable)
        db.execSQL(createReportsTable)
        db.execSQL(createDiscrepanciesTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_INVENTORY_REPORTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DISCREPANCIES")
        onCreate(db)
    }

    // Методы для работы с пользователями
    fun addUser(user: User): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_LOGIN, user.login)
            put(COLUMN_USER_PASSWORD, user.password)
        }
        return db.insert(TABLE_USERS, null, values) != -1L
    }

    fun getUser(login: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_LOGIN, COLUMN_USER_PASSWORD),
            "$COLUMN_USER_LOGIN = ?",
            arrayOf(login),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            User(
                login = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_LOGIN)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun validateUser(login: String, password: String): Boolean {
        val user = getUser(login)
        return user?.password == password
    }

    // Методы для работы с товарами
    fun addProduct(product: Product): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_ID, product.id)
            put(COLUMN_PRODUCT_NAME, product.name)
            put(COLUMN_PRODUCT_COUNT, product.count)
            put(COLUMN_PRODUCT_PRICE, product.price)
            put(COLUMN_PRODUCT_STATUS, product.status.name)
            put(COLUMN_PRODUCT_MIN_STOCK, product.minStock)
            put(COLUMN_PRODUCT_DATE_ADDED, product.dateAdded.time)
        }
        return db.insert(TABLE_PRODUCTS, null, values) != -1L
    }

    fun getProducts(): List<Product> {
        val products = mutableListOf<Product>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PRODUCTS,
            null, null, null, null, null, null
        )

        while (cursor.moveToNext()) {
            products.add(
                Product(
                    id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
                    count = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_COUNT)),
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE)),
                    status = ProductStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_STATUS))),
                    minStock = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_MIN_STOCK)),
                    dateAdded = Date(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DATE_ADDED)))
                )
            )
        }
        cursor.close()
        return products
    }

    fun updateProductStatus(productId: String, status: ProductStatus): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_STATUS, status.name)
        }
        return db.update(TABLE_PRODUCTS, values, "$COLUMN_PRODUCT_ID = ?", arrayOf(productId)) > 0
    }

    fun updateProductCount(productId: String, count: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_COUNT, count)
        }
        return db.update(TABLE_PRODUCTS, values, "$COLUMN_PRODUCT_ID = ?", arrayOf(productId)) > 0
    }

    fun updateProductMinStock(productId: String, minStock: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_MIN_STOCK, minStock)
        }
        return db.update(TABLE_PRODUCTS, values, "$COLUMN_PRODUCT_ID = ?", arrayOf(productId)) > 0
    }

    fun deleteProduct(productId: String): Boolean {
        val db = writableDatabase
        return db.delete(TABLE_PRODUCTS, "$COLUMN_PRODUCT_ID = ?", arrayOf(productId)) > 0
    }

    fun findProductByNameAndStatus(productName: String, status: ProductStatus): Product? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PRODUCTS,
            null,
            "$COLUMN_PRODUCT_NAME = ? AND $COLUMN_PRODUCT_STATUS = ?",
            arrayOf(productName, status.name),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            Product(
                id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
                count = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_COUNT)),
                price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE)),
                status = ProductStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_STATUS))),
                minStock = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_MIN_STOCK)),
                dateAdded = Date(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DATE_ADDED)))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    // Методы для работы с отчетами
    fun addInventoryReport(report: InventoryReport): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Сохраняем отчет
            val reportValues = ContentValues().apply {
                put(COLUMN_REPORT_ID, report.id)
                put(COLUMN_REPORT_DATE_TIME, report.dateTime)
                put(COLUMN_REPORT_TOTAL_PRODUCTS, report.totalProducts)
                put(COLUMN_REPORT_TOTAL_DISCREPANCIES, report.totalDiscrepancies)
                put(COLUMN_REPORT_MISSING_PRODUCTS, report.missingProducts)
                put(COLUMN_REPORT_COUNT_MISMATCHES, report.countMismatches)
                put(COLUMN_REPORT_USER_ID, report.userId)
            }

            if (db.insert(TABLE_INVENTORY_REPORTS, null, reportValues) == -1L) {
                return false
            }

            // Сохраняем расхождения
            for (discrepancy in report.discrepancies) {
                val discrepancyValues = ContentValues().apply {
                    put(COLUMN_DISCREPANCY_REPORT_ID, report.id)
                    put(COLUMN_DISCREPANCY_PRODUCT_ID, discrepancy.productId)
                    put(COLUMN_DISCREPANCY_PRODUCT_NAME, discrepancy.productName)
                    put(COLUMN_DISCREPANCY_SYSTEM_COUNT, discrepancy.systemCount)
                    put(COLUMN_DISCREPANCY_ACTUAL_COUNT, discrepancy.actualCount)
                    put(COLUMN_DISCREPANCY_DIFFERENCE, discrepancy.difference)
                    put(COLUMN_DISCREPANCY_STATUS, discrepancy.status.name)
                }
                if (db.insert(TABLE_DISCREPANCIES, null, discrepancyValues) == -1L) {
                    return false
                }
            }

            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun getInventoryReports(): List<InventoryReport> {
        val reports = mutableListOf<InventoryReport>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_INVENTORY_REPORTS,
            null, null, null, null, null, "$COLUMN_REPORT_DATE_TIME DESC"
        )

        while (cursor.moveToNext()) {
            val reportId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REPORT_ID))
            val discrepancies = getDiscrepanciesForReport(reportId)

            reports.add(
                InventoryReport(
                    id = reportId,
                    dateTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REPORT_DATE_TIME)),
                    totalProducts = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPORT_TOTAL_PRODUCTS)),
                    totalDiscrepancies = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPORT_TOTAL_DISCREPANCIES)),
                    missingProducts = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPORT_MISSING_PRODUCTS)),
                    countMismatches = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPORT_COUNT_MISMATCHES)),
                    discrepancies = discrepancies,
                    userId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REPORT_USER_ID))
                )
            )
        }
        cursor.close()
        return reports
    }

    private fun getDiscrepanciesForReport(reportId: String): List<Discrepancy> {
        val discrepancies = mutableListOf<Discrepancy>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_DISCREPANCIES,
            null,
            "$COLUMN_DISCREPANCY_REPORT_ID = ?",
            arrayOf(reportId),
            null, null, null
        )

        while (cursor.moveToNext()) {
            discrepancies.add(
                Discrepancy(
                    productId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DISCREPANCY_PRODUCT_ID)),
                    productName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DISCREPANCY_PRODUCT_NAME)),
                    systemCount = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DISCREPANCY_SYSTEM_COUNT)),
                    actualCount = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DISCREPANCY_ACTUAL_COUNT)),
                    difference = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DISCREPANCY_DIFFERENCE)),
                    status = DiscrepancyStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DISCREPANCY_STATUS)))
                )
            )
        }
        cursor.close()
        return discrepancies
    }
}
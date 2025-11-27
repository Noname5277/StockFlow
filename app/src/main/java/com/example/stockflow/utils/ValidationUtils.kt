package com.example.stockflow.utils

import android.content.Context
import android.widget.Toast

object ValidationUtils {

    fun validateProductName(name: String, context: Context): Boolean {
        return when {
            name.isBlank() -> {
                Toast.makeText(context, "Название товара не может быть пустым", Toast.LENGTH_SHORT).show()
                false
            }
            name.length < 2 -> {
                Toast.makeText(context, "Название товара должно содержать минимум 2 символа", Toast.LENGTH_SHORT).show()
                false
            }
            name.length > 100 -> {
                Toast.makeText(context, "Название товара слишком длинное", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    fun validateProductCount(count: Int, context: Context): Boolean {
        return if (count < 0) {
            Toast.makeText(context, "Количество не может быть отрицательным", Toast.LENGTH_SHORT).show()
            false
        } else if (count > 1_000_000) {
            Toast.makeText(context, "Слишком большое количество", Toast.LENGTH_SHORT).show()
            false
        } else {
            true
        }
    }

    fun validateProductPrice(price: Double, context: Context): Boolean {
        return if (price < 0) {
            Toast.makeText(context, "Цена не может быть отрицательной", Toast.LENGTH_SHORT).show()
            false
        } else if (price > 1_000_000_000) {
            Toast.makeText(context, "Слишком высокая цена", Toast.LENGTH_SHORT).show()
            false
        } else {
            true
        }
    }

    fun validateMinStock(minStock: Int, context: Context): Boolean {
        return if (minStock < 0) {
            Toast.makeText(context, "Минимальный запас не может быть отрицательным", Toast.LENGTH_SHORT).show()
            false
        } else {
            true
        }
    }
}
package com.agrosoft.movil.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.agrosoft.movil.db.AgroSoftDB

actual class DriverFactory(private val context: Context) {
    actual fun crearDriver(): SqlDriver =
        AndroidSqliteDriver(AgroSoftDB.Schema, context, "agrosoft.db")
}

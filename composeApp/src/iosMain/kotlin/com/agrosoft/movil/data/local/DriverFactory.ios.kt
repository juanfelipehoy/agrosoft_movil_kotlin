package com.agrosoft.movil.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.agrosoft.movil.db.AgroSoftDB

actual class DriverFactory {
    actual fun crearDriver(): SqlDriver =
        NativeSqliteDriver(AgroSoftDB.Schema, "agrosoft.db")
}

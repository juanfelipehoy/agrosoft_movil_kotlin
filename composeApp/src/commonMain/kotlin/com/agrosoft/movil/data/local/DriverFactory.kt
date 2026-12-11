package com.agrosoft.movil.data.local

import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory {
    fun crearDriver(): SqlDriver
}

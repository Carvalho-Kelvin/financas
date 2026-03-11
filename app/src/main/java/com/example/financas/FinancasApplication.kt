package com.example.financas

import android.app.Application
import com.example.financas.data.AppDatabase
import com.example.financas.domain.FinanceRepository

class FinancasApplication : Application() {
    
    lateinit var database: AppDatabase
        private set
        
    lateinit var repository: FinanceRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        repository = FinanceRepository(database.appDao())
    }
}

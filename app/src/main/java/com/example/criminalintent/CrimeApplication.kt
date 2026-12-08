package com.example.criminalintent

import android.app.Application

class CrimeApplication : Application() {

    lateinit var repository: CrimeRepository
        private set

    override fun onCreate() {
        super.onCreate()

        val database = CrimeDatabase.getDatabase(this)

        repository = CrimeRepository(database.crimeDao())
    }
}
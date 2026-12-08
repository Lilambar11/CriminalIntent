package com.example.criminalintent

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CrimeRepository(
    private val crimeDao: CrimeDao
) {

    val crimes: Flow<List<Crime>> = crimeDao.getCrimes()

    suspend fun getCrime(id: UUID): Crime? {
        return crimeDao.getCrime(id)
    }

    suspend fun addCrime(crime: Crime) {
        crimeDao.insertCrime(crime)
    }

    suspend fun updateCrime(crime: Crime) {
        crimeDao.updateCrime(crime)
    }

    suspend fun deleteCrime(crime: Crime) {
        crimeDao.deleteCrime(crime)
    }
}
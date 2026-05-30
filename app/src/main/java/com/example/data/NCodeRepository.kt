package com.example.data

import kotlinx.coroutines.flow.Flow

class NCodeRepository(private val nCodeDao: NCodeDao) {
    val allNCodes: Flow<List<NCode>> = nCodeDao.getAllNCodes()

    suspend fun insert(nCode: NCode) {
        nCodeDao.insertNCode(nCode)
    }

    suspend fun deleteById(id: Int) {
        nCodeDao.deleteNCodeById(id)
    }

    suspend fun clearAll() {
        nCodeDao.clearAllNCodes()
    }
}

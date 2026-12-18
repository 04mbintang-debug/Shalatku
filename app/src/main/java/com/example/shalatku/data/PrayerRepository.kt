package com.example.shalatku.data

import com.example.shalatku.Prayer
import com.example.shalatku.samplePrayers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.io.IOException

class PrayerRepository {

    suspend fun getPrayers(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(2000L) // simulated network latency
            samplePrayers
        }

    suspend fun getPrayersWithFailure(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(1000L)
            throw IOException("No connection")
        }

    suspend fun getReminder(): String =
        withContext(Dispatchers.IO) {
            try {
                val reminder = RetrofitClient.api.getReminder(1)
                reminder.title
            } catch (e: IOException) {
                throw e // let the ViewModel's existing catch(IOException) handle it - no change needed there
            }
        }

    suspend fun getQiblaDirection(): Double =
        withContext(Dispatchers.IO) {
            delay(1500L) // a third, independent slow call
            295.0 // approximate Qibla bearing (degrees from North) from Indonesia
        }
}

package com.example.shalatku.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class TimingsResponse(val data: TimingsData)
data class TimingsData(val timings: Map<String, String>) // keys: Fajr, Dhuhr, Asr, Maghrib, Isha, ...

interface PrayerScheduleApiService {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") date: String, // DD-MM-YYYY
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 2 // 2 = ISNA; try 4 for Umm Al-Qura (Makkah)
    ): TimingsResponse
}

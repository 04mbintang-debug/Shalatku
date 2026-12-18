package com.example.shalatku.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [PrayerLogEntry::class], version = 1)
abstract class SalatKuDatabase : RoomDatabase() {
    abstract fun prayerLogDao(): PrayerLogDao
}

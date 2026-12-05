package com.example.shalatku

import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
object Tracker

@Serializable
object Tasbih

@Serializable
data class PrayerDetail(val name: String)

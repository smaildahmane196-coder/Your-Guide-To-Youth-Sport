package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fullName: String,
    val phone: String,
    val facilityId: String,
    val facilityNameAr: String,
    val facilityNameEn: String,
    val bookingDate: String,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis()
)

package com.example.data.local

import kotlinx.coroutines.flow.Flow

class BookingRepository(private val bookingDao: BookingDao) {
    val bookings: Flow<List<BookingEntity>> = bookingDao.observeAllBookings()

    suspend fun saveBooking(booking: BookingEntity) {
        bookingDao.insertBooking(booking)
    }

    suspend fun deleteBooking(id: Long) {
        bookingDao.deleteBookingById(id)
    }

    suspend fun clearAll() {
        bookingDao.clearAllBookings()
    }
}

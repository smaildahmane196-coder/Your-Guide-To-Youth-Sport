package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BecharGuideData
import com.example.data.LocalizedStrings
import com.example.data.local.BookingEntity
import com.example.ui.theme.BecharBorder
import com.example.ui.theme.BecharDeepTeal
import com.example.ui.theme.BecharError
import com.example.ui.theme.BecharGreen
import com.example.ui.theme.BecharGreenDark
import com.example.ui.theme.BecharLine
import com.example.ui.theme.BecharMintSoft
import com.example.ui.theme.BecharMuted
import com.example.ui.theme.BecharWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(
    isArabic: Boolean,
    strings: LocalizedStrings,
    selectedFacilityId: String,
    bookings: List<BookingEntity>,
    onSelectFacility: (String) -> Unit,
    onSaveBooking: (fullName: String, phone: String, facilityId: String, date: String, notes: String) -> Unit,
    onDeleteBooking: (Long) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bookingDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedFacility = BecharGuideData.facilities.firstOrNull { it.id == selectedFacilityId }
        ?: BecharGuideData.facilities.first()

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = BecharWhite,
        unfocusedContainerColor = BecharWhite,
        focusedBorderColor = BecharGreen,
        unfocusedBorderColor = BecharBorder
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                            bookingDate = formatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.confirm, color = BecharGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel, color = BecharMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(top = 14.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = strings.bookingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BecharDeepTeal
                )
                Text(
                    text = strings.bookingsSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = BecharMuted
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = BecharWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(strings.fullName) },
                        placeholder = { Text(strings.fullNameHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(strings.phone) },
                        placeholder = { Text(strings.phoneHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedFacility.name(isArabic),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.chooseFacility) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("booking_facility_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            BecharGuideData.facilities.forEach { facility ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${facility.name(isArabic)} (${facility.municipality(isArabic)})",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    onClick = {
                                        onSelectFacility(facility.id)
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BecharWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BecharBorder),
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("booking_date_picker_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (bookingDate.isBlank()) strings.selectDate else bookingDate,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (bookingDate.isBlank()) BecharMuted else BecharDeepTeal
                            )
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = strings.bookingDate,
                                tint = BecharGreen
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(strings.notes) },
                        placeholder = { Text(strings.notesHint) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_notes_input")
                    )

                    Button(
                        onClick = {
                            onSaveBooking(fullName, phone, selectedFacility.id, bookingDate, notes)
                            if (fullName.isNotBlank() && phone.isNotBlank() && bookingDate.isNotBlank()) {
                                fullName = ""
                                phone = ""
                                bookingDate = ""
                                notes = ""
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BecharGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("booking_save_button")
                    ) {
                        Text(
                            text = strings.sendBooking,
                            style = MaterialTheme.typography.titleMedium,
                            color = BecharWhite
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BecharMintSoft.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = BecharGreenDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.localNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = BecharDeepTeal
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "${strings.myBookings} (${bookings.size})",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = BecharDeepTeal,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (bookings.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BecharWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BecharLine),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = strings.noBookings,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BecharMuted,
                        modifier = Modifier.padding(24.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            items(bookings, key = { it.id }) { booking ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BecharWhite,
                    shadowElevation = 2.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BecharLine),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("booking_item_${booking.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isArabic) booking.facilityNameAr else booking.facilityNameEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BecharDeepTeal
                            )
                            Text(
                                text = booking.fullName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = BecharGreen, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(booking.phone, style = MaterialTheme.typography.bodySmall, color = BecharMuted)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = BecharGreen, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(booking.bookingDate, style = MaterialTheme.typography.bodySmall, color = BecharMuted)
                                }
                            }
                            if (booking.notes.isNotBlank()) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = BecharGreenDark, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(booking.notes, style = MaterialTheme.typography.bodySmall, color = BecharMuted)
                                }
                            }
                        }
                        IconButton(
                            onClick = { onDeleteBooking(booking.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("delete_booking_${booking.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = BecharError
                            )
                        }
                    }
                }
            }
        }
    }
}

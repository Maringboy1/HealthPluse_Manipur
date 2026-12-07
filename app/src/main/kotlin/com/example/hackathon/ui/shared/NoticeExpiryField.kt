package com.example.hackathon.ui.shared

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.alerts.CommunityAlertsManager
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun NoticeExpiryField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String = "End date"
) {
  val context = LocalContext.current
  val parsed = remember(value) { CommunityAlertsManager.parseEndDateMillis(value) }
  val storedFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label, fontFamily = ModernDisplayFontFamily) },
    singleLine = true,
    shape = RoundedCornerShape(16.dp),
    trailingIcon = {
      IconButton(
        onClick = {
          showNoticeDatePicker(context, parsed, storedFormat, onValueChange)
        }
      ) {
        Icon(Icons.Default.CalendarMonth, contentDescription = "Choose end date")
      }
    },
    supportingText = {
      Text(
        text = if (parsed != null) {
          "Visible ${CommunityAlertsManager.expiryCountdown(parsed)}. You can also type a date."
        } else {
          "Choose a date or type YYYY-MM-DD. The notice disappears after this date."
        },
        fontFamily = ModernDisplayFontFamily,
        fontSize = 10.5.sp
      )
    },
    modifier = modifier.fillMaxWidth()
  )
}

@Composable
fun NoticeDateField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String = "Event date"
) {
  val context = LocalContext.current
  val parsed = remember(value) { CommunityAlertsManager.parseEndDateMillis(value) }
  val storedFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label, fontFamily = ModernDisplayFontFamily) },
    singleLine = true,
    shape = RoundedCornerShape(16.dp),
    trailingIcon = {
      IconButton(onClick = { showNoticeDatePicker(context, parsed, storedFormat, onDateSelected = onValueChange) }) {
        Icon(Icons.Default.CalendarMonth, contentDescription = "Choose $label")
      }
    },
    supportingText = { Text("Choose a date or type YYYY-MM-DD.", fontFamily = ModernDisplayFontFamily, fontSize = 10.5.sp) },
    modifier = modifier.fillMaxWidth()
  )
}

@Composable
fun NoticeTimeField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String = "Event time"
) {
  val context = LocalContext.current
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label, fontFamily = ModernDisplayFontFamily) },
    singleLine = true,
    shape = RoundedCornerShape(16.dp),
    trailingIcon = {
      IconButton(onClick = {
        val calendar = Calendar.getInstance()
        runCatching {
          val parsed = SimpleDateFormat("HH:mm", Locale.US).parse(value)
          if (parsed != null) calendar.time = parsed
        }
        TimePickerDialog(
          context,
          { _, hour, minute -> onValueChange(String.format(Locale.US, "%02d:%02d", hour, minute)) },
          calendar.get(Calendar.HOUR_OF_DAY),
          calendar.get(Calendar.MINUTE),
          true
        ).show()
      }) {
        Icon(Icons.Default.Schedule, contentDescription = "Choose $label")
      }
    },
    supportingText = { Text("Use 24-hour time, for example 09:30 or 14:00.", fontFamily = ModernDisplayFontFamily, fontSize = 10.5.sp) },
    modifier = modifier.fillMaxWidth()
  )
}

private fun showNoticeDatePicker(
  context: android.content.Context,
  currentValue: Long?,
  storedFormat: SimpleDateFormat,
  onDateSelected: (String) -> Unit
) {
  val initial = Calendar.getInstance().apply {
    currentValue?.let { timeInMillis = it }
  }
  val dialog = DatePickerDialog(
    context,
    { _, year, month, dayOfMonth ->
      val selected = Calendar.getInstance().apply {
        clear()
        set(year, month, dayOfMonth, 23, 59, 59)
        set(Calendar.MILLISECOND, 999)
      }
      onDateSelected(storedFormat.format(selected.time))
    },
    initial.get(Calendar.YEAR),
    initial.get(Calendar.MONTH),
    initial.get(Calendar.DAY_OF_MONTH)
  )
  dialog.datePicker.minDate = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
  }.timeInMillis
  dialog.show()
}

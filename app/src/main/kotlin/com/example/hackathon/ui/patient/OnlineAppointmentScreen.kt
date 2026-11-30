package com.example.hackathon.ui.patient

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPhone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hackathon.data.appointment.BookingTicket
import com.example.hackathon.data.appointment.BookingTicketStore
import com.example.hackathon.data.model.HealthcareFacility
import com.example.hackathon.data.repository.FacilitiesRepository
import com.example.hackathon.ui.animation.scrollReveal
import com.example.hackathon.ui.shared.HealthPrimaryButton
import com.example.hackathon.ui.shared.HealthSecondaryButton
import com.example.hackathon.ui.shared.HealthSectionHeader
import com.example.hackathon.ui.shared.HealthStateCard
import com.example.hackathon.ui.shared.HealthStatusPill
import com.example.hackathon.ui.shared.HealthSurfaceCard
import com.example.hackathon.ui.shared.HealthTone
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val APPOINTMENT_TIME_SLOTS = listOf(
  "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
  "14:00", "14:30", "15:00", "15:30"
)

data class AppointmentRequest(
  val facilityId: String,
  val facilityName: String,
  val facilityDistrict: String,
  val doctorName: String,
  val date: String,
  val dateIso: String = date,
  val time: String,
  val mode: String,
  val reason: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineAppointmentScreen(
  modifier: Modifier = Modifier,
  initialFacilityId: String? = null,
  initialFacilityName: String? = null,
  initialFacilityDistrict: String? = null,
  onBack: () -> Unit,
  onSubmit: (AppointmentRequest) -> Unit = {},
  onPaymentOpenChange: (Boolean) -> Unit = {}
) {
  val context = LocalContext.current
  val facilities = remember(context) {
    FacilitiesRepository.getFacilities(context)
      .sortedWith(
        compareBy<HealthcareFacility> { it.district.lowercase(Locale.getDefault()) }
          .thenBy { it.name.lowercase(Locale.getDefault()) }
      )
  }
  val initialSelectedFacility = remember(facilities, initialFacilityId, initialFacilityName) {
    facilities.firstOrNull { facility ->
      !initialFacilityId.isNullOrBlank() && facility.id == initialFacilityId
    } ?: facilities.firstOrNull { facility ->
      !initialFacilityName.isNullOrBlank() && facility.name.equals(initialFacilityName, ignoreCase = true)
    }
  }
  var facilityQuery by remember {
    mutableStateOf(
      initialSelectedFacility?.let { "${it.name} · ${it.district}" }
        ?: initialFacilityName.orEmpty()
    )
  }
  var selectedFacility by remember { mutableStateOf(initialSelectedFacility) }
  var showFacilityOptions by remember { mutableStateOf(false) }
  var doctorName by remember { mutableStateOf("") }
  var appointmentDate by remember { mutableStateOf("") }
  var appointmentTime by remember { mutableStateOf("") }
  var reason by remember { mutableStateOf("") }
  var consultationMode by remember { mutableStateOf("Video") }
  var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showTimeOptions by remember { mutableStateOf(false) }
  var submittedRequest by remember { mutableStateOf<AppointmentRequest?>(null) }
  var confirmedTicket by remember(context) { mutableStateOf(BookingTicketStore.latest(context)) }
  var paymentServerUrl by remember { mutableStateOf("") }
  var paymentUrl by remember { mutableStateOf<String?>(null) }

  val trimmedBookingUrl = paymentServerUrl.trim()
  val bookingUrlReady = trimmedBookingUrl.startsWith("https://", ignoreCase = true)
  val bookingUrlNeedsAttention = trimmedBookingUrl.isNotBlank() && !bookingUrlReady

  LaunchedEffect(paymentUrl != null) {
    onPaymentOpenChange(paymentUrl != null)
  }

  val matchingFacilities = remember(facilities, facilityQuery) {
    val query = facilityQuery.trim()
    if (query.length < 2) {
      facilities.take(8)
    } else {
      facilities.filter { facility ->
        listOf(facility.name, facility.district, facility.address, facility.type)
          .any { it.contains(query, ignoreCase = true) }
      }.take(8)
    }
  }

  val datePickerState = rememberDatePickerState()
  val canSubmit = selectedFacility != null && doctorName.isNotBlank() &&
    appointmentDate.isNotBlank() && appointmentTime in APPOINTMENT_TIME_SLOTS && reason.isNotBlank()

  if (showDatePicker) {
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            selectedDateMillis = datePickerState.selectedDateMillis
            selectedDateMillis?.let {
              SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
              }.format(Date(it))
            }
            showDatePicker = false
          }
        ) {
          Text("OK")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text("Cancel")
        }
      }
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimeOptions) {
    AlertDialog(
      onDismissRequest = { showTimeOptions = false },
      title = { Text("Choose a slot") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
          APPOINTMENT_TIME_SLOTS.forEach { slot ->
            TextButton(
              onClick = {
                appointmentTime = slot
                showTimeOptions = false
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(slot)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showTimeOptions = false }) { Text("Close") }
      }
    )
  }

  val activePaymentUrl = paymentUrl
  if (activePaymentUrl != null) {
    PaymentWebView(
      url = activePaymentUrl,
      onClose = { paymentUrl = null },
      onTicketConfirmed = { payload ->
        val ticket = BookingTicketStore.saveJson(context, payload)
        if (ticket != null) {
          confirmedTicket = ticket
          paymentUrl = null
          Toast.makeText(context, "Ticket saved from the booking service.", Toast.LENGTH_SHORT).show()
        } else {
          Toast.makeText(context, "Ticket details could not be saved. View it in the booking service.", Toast.LENGTH_LONG).show()
        }
      }
    )
    return
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Online Appointment",
      subtitle = "Request a consultation from your phone",
      onBack = onBack
    )

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        start = AppSpacing.lg,
        end = AppSpacing.lg,
        top = AppSpacing.md,
        bottom = 104.dp
      ),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      item {
        AppointmentIntroCard(
          detailsReady = canSubmit,
          bookingUrlReady = bookingUrlReady
        )
      }

      confirmedTicket?.let { ticket ->
        item {
          TicketSummaryCard(
            ticket = ticket,
            onOpenService = if (paymentServerUrl.isBlank()) null else {
              {
                paymentUrl = Uri.parse(paymentServerUrl.trim().trimEnd('/'))
                  .buildUpon()
                  .appendQueryParameter("embedded", "1")
                  .build()
                  .toString()
              }
            }
          )
        }
      }

      submittedRequest?.let { request ->
        item {
          HealthSurfaceCard(modifier = Modifier.scrollReveal(), tonalElevation = 0.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
              Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
              ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                  )
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Draft prepared on this phone",
                    fontFamily = ModernDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  HealthStatusPill(text = "Draft", tone = HealthTone.INFO)
                }
                Text(
                  text = "${request.facilityName}${if (request.facilityDistrict.isBlank()) "" else " · ${request.facilityDistrict}"}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "${request.doctorName} • ${request.date} • ${request.time}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = "Booking and payment continue in the linked service. Nothing is confirmed until that service shows a confirmed ticket.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(top = AppSpacing.xs)
                )
              }
            }
          }
        }
      }

      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(AppRadius.section),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
          Column(
            modifier = Modifier.padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
          ) {
            HealthSectionHeader(
              title = "Appointment details",
              subtitle = "Choose a centre and preferred slot"
            )

            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
              OutlinedTextField(
                value = facilityQuery,
                onValueChange = { value ->
                  facilityQuery = value
                  selectedFacility = null
                  showFacilityOptions = true
                },
                label = { Text("Hospital / health centre") },
                placeholder = { Text("Search by name, district or address") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Default.LocalHospital,
                    contentDescription = null
                  )
                },
                trailingIcon = {
                  IconButton(
                    onClick = { showFacilityOptions = !showFacilityOptions },
                    modifier = Modifier.size(AppTouchTarget.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.ExpandMore,
                      contentDescription = if (showFacilityOptions) "Hide centres" else "Show centres"
                    )
                  }
                },
                supportingText = {
                  Text("Directory listing only. Call the centre to confirm appointments and hours.")
                },
                singleLine = true,
                shape = RoundedCornerShape(AppRadius.control),
                modifier = Modifier.fillMaxWidth()
              )

              if (showFacilityOptions) {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(AppRadius.control),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Column(modifier = Modifier.padding(AppSpacing.sm)) {
                    if (matchingFacilities.isEmpty()) {
                      Text(
                        text = "No listed centre matches this search. You can still call the facility directly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(AppSpacing.sm)
                      )
                    } else {
                      matchingFacilities.forEach { facility ->
                        Surface(
                          modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = AppTouchTarget.dp)
                            .clickable(
                              onClickLabel = "Select ${facility.name}",
                              role = Role.Button
                            ) {
                              selectedFacility = facility
                              facilityQuery = "${facility.name} · ${facility.district}"
                              showFacilityOptions = false
                            },
                          shape = RoundedCornerShape(AppRadius.control),
                          color = if (selectedFacility?.id == facility.id) {
                            MaterialTheme.colorScheme.primaryContainer
                          } else {
                            MaterialTheme.colorScheme.surface
                          }
                        ) {
                          Column(
                            modifier = Modifier.padding(
                              horizontal = AppSpacing.md,
                              vertical = AppSpacing.sm
                            )
                          ) {
                            Text(
                              text = facility.name,
                              fontFamily = ModernDisplayFontFamily,
                              fontWeight = FontWeight.Bold,
                              style = MaterialTheme.typography.bodyMedium,
                              color = MaterialTheme.colorScheme.onSurface,
                              maxLines = 2
                            )
                            Text(
                              text = listOf(facility.district, facility.type)
                                .filter(String::isNotBlank)
                                .joinToString(" · "),
                              style = MaterialTheme.typography.labelSmall,
                              color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            OutlinedTextField(
              value = doctorName,
              onValueChange = { doctorName = it },
              label = { Text("Doctor name") },
              placeholder = { Text("e.g. Dr. Meera Sharma") },
              singleLine = true,
              shape = RoundedCornerShape(AppRadius.control),
              modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
              OutlinedTextField(
                value = appointmentDate,
                onValueChange = {},
                label = { Text("Preferred date") },
                readOnly = true,
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null
                  )
                },
                trailingIcon = {
                  IconButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.size(AppTouchTarget.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.CalendarToday,
                      contentDescription = "Choose date"
                    )
                  }
                },
                shape = RoundedCornerShape(AppRadius.control),
                modifier = Modifier.weight(1f)
              )
              OutlinedTextField(
                value = appointmentTime,
                onValueChange = {},
                label = { Text("Preferred time") },
                readOnly = true,
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null
                  )
                },
                trailingIcon = {
                  IconButton(
                    onClick = { showTimeOptions = true },
                    modifier = Modifier.size(AppTouchTarget.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.Schedule,
                      contentDescription = "Choose time"
                    )
                  }
                },
                shape = RoundedCornerShape(AppRadius.control),
                modifier = Modifier.weight(1f)
              )
            }

            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
              Text(
                text = "Consultation mode",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                FilterChip(
                  selected = consultationMode == "Video",
                  onClick = { consultationMode = "Video" },
                  label = { Text("Video") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Default.VideoCall,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                )
                FilterChip(
                  selected = consultationMode == "Voice",
                  onClick = { consultationMode = "Voice" },
                  label = { Text("Voice") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Default.LocalPhone,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                )
              }
            }

            OutlinedTextField(
              value = reason,
              onValueChange = { reason = it },
              label = { Text("Reason for appointment") },
              placeholder = { Text("Briefly describe what you need help with") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Description,
                  contentDescription = null
                )
              },
              maxLines = 4,
              shape = RoundedCornerShape(AppRadius.control),
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }

      item {
        HealthSurfaceCard(tonalElevation = 0.dp) {
          Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            HealthSectionHeader(
              title = "Booking service",
              subtitle = "Admin-supplied HTTPS address"
            )
            OutlinedTextField(
              value = paymentServerUrl,
              onValueChange = { paymentServerUrl = it },
              label = { Text("Booking service URL") },
              placeholder = { Text("Paste the address supplied by your administrator") },
              supportingText = {
                Text(
                  text = when {
                    trimmedBookingUrl.isBlank() ->
                      "No demo URL is built in. Ask your administrator for the https:// address."
                    bookingUrlNeedsAttention ->
                      "Use a full https:// address. Short or http:// addresses are not accepted."
                    else -> "Booking service address ready."
                  },
                  color = if (bookingUrlNeedsAttention) {
                    LocalHealthColors.current.danger
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  }
                )
              },
              singleLine = true,
              shape = RoundedCornerShape(AppRadius.control),
              modifier = Modifier.fillMaxWidth()
            )
            if (!canSubmit) {
              Text(
                text = "Choose a listed centre and fill the doctor name, date, time, and reason to continue to booking and payment.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            HealthPrimaryButton(
              text = "Continue to booking & payment",
              onClick = {
                val facility = selectedFacility ?: return@HealthPrimaryButton
                val rawBase = paymentServerUrl.trim()
                if (rawBase.isBlank()) {
                  Toast.makeText(
                    context,
                    "Add the booking service URL provided by your administrator.",
                    Toast.LENGTH_SHORT
                  ).show()
                  return@HealthPrimaryButton
                }
                if (!rawBase.startsWith("https://", ignoreCase = true)) {
                  Toast.makeText(
                    context,
                    "Enter a full https:// booking service URL provided by your administrator.",
                    Toast.LENGTH_SHORT
                  ).show()
                  return@HealthPrimaryButton
                }
                val isoDate = selectedDateMillis?.let {
                  SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                  }.format(Date(it))
                } ?: appointmentDate
                val request = AppointmentRequest(
                  facilityId = facility.id,
                  facilityName = facility.name,
                  facilityDistrict = facility.district,
                  doctorName = doctorName.trim(),
                  date = appointmentDate,
                  dateIso = isoDate,
                  time = appointmentTime,
                  mode = consultationMode,
                  reason = reason.trim()
                )
                submittedRequest = request
                onSubmit(request)
                paymentUrl = Uri.parse(rawBase.trimEnd('/'))
                  .buildUpon()
                  .appendQueryParameter("facility", request.facilityName)
                  .appendQueryParameter("district", request.facilityDistrict)
                  .appendQueryParameter("code", request.facilityId)
                  .appendQueryParameter("doctor", request.doctorName)
                  .appendQueryParameter("date", request.dateIso)
                  .appendQueryParameter("time", request.time)
                  .appendQueryParameter("reason", request.reason)
                  .appendQueryParameter("embedded", "1")
                  .build()
                  .toString()
              },
              enabled = canSubmit,
              leadingIcon = Icons.Default.CalendarToday,
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }

      if (confirmedTicket == null && submittedRequest == null) {
        item {
          HealthStateCard(
            title = "No appointments yet",
            message = "Tickets saved from the booking service appear above.",
            icon = Icons.Default.CalendarToday,
            tone = HealthTone.NEUTRAL,
            modifier = Modifier.scrollReveal()
          )
        }
      }
    }
  }
}

@Composable
private fun AppointmentIntroCard(
  modifier: Modifier = Modifier,
  detailsReady: Boolean = false,
  bookingUrlReady: Boolean = false
) {
  HealthSurfaceCard(modifier = modifier, tonalElevation = 0.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer
      ) {
        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.CalendarToday,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(22.dp)
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Request a consultation",
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Details stay on this phone until you continue to the booking service.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      HealthStatusPill(text = "Not confirmed", tone = HealthTone.INFO)
    }
    Spacer(modifier = Modifier.height(AppSpacing.md))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      AppointmentStep(
        number = "1",
        label = "Details",
        complete = detailsReady,
        modifier = Modifier.weight(1f)
      )
      AppointmentStep(
        number = "2",
        label = "Booking URL",
        complete = bookingUrlReady,
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun AppointmentStep(
  number: String,
  label: String,
  complete: Boolean,
  modifier: Modifier = Modifier
) {
  val container = if (complete) {
    MaterialTheme.colorScheme.primaryContainer
  } else {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
  }
  val content = if (complete) {
    MaterialTheme.colorScheme.onPrimaryContainer
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }
  Surface(
    modifier = modifier.heightIn(min = AppTouchTarget.dp),
    shape = RoundedCornerShape(AppRadius.control),
    color = container,
    contentColor = content,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    ),
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier.padding(
        horizontal = AppSpacing.md,
        vertical = AppSpacing.sm
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      Surface(
        modifier = Modifier.size(22.dp),
        shape = CircleShape,
        color = if (complete) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        },
        contentColor = if (complete) {
          MaterialTheme.colorScheme.onPrimary
        } else {
          MaterialTheme.colorScheme.onSurface
        }
      ) {
        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
          Text(
            text = number,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
          )
        }
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun TicketSummaryCard(
  ticket: BookingTicket,
  onOpenService: (() -> Unit)? = null
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .scrollReveal(),
    shape = RoundedCornerShape(AppRadius.section),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.lg),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          modifier = Modifier.size(40.dp),
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        ) {
          androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (ticket.demo) "Demo ticket from booking service" else "Ticket from booking service",
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
          )
          Text(
            text = "Ticket details",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
          )
        }
        HealthStatusPill(
          text = if (ticket.demo) "Demo" else "Ticket",
          tone = if (ticket.demo) HealthTone.WARNING else HealthTone.SUCCESS
        )
      }

      Text(
        text = ticket.ticketNumber,
        fontFamily = ModernDisplayFontFamily,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSecondaryContainer
      )
      Text(
        text = "${ticket.hospital}${if (ticket.district.isBlank()) "" else " · ${ticket.district}"}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer
      )
      Text(
        text = "${ticket.date} · ${ticket.time}${if (ticket.amount.isBlank()) "" else " · ₹${ticket.amount}"}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer
      )
      Text(
        text = if (ticket.demo) {
          "Demo — no payment taken. QR and PDF remain in the booking service."
        } else {
          "QR and PDF remain in the booking service. Verify details with the facility before travel."
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer
      )
      if (onOpenService != null) {
        HealthSecondaryButton(
          text = "Open booking service",
          onClick = onOpenService,
          tonal = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

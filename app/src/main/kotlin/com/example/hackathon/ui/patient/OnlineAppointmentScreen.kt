package com.example.hackathon.ui.patient

<<<<<<< HEAD
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
=======
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
>>>>>>> origin/main
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Wc
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.VoiceChat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
=======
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
>>>>>>> origin/main
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
<<<<<<< HEAD
=======
import androidx.compose.material3.FilterChip
>>>>>>> origin/main
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
<<<<<<< HEAD
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
=======
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
>>>>>>> origin/main
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
<<<<<<< HEAD
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.hackathon.R
import com.example.hackathon.data.appointment.BookingTicket
import com.example.hackathon.data.appointment.BookingTicketStore
import com.example.hackathon.data.export.AppointmentTicketExporter
=======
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
>>>>>>> origin/main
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
<<<<<<< HEAD
import com.example.hackathon.ui.shared.assetFileUri
=======
>>>>>>> origin/main
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
<<<<<<< HEAD
import java.util.UUID
import kotlinx.coroutines.delay

// Demo ticket from booking service
=======

>>>>>>> origin/main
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
<<<<<<< HEAD
  val reason: String,
  val patientName: String = "",
  val patientPhone: String = "",
  val patientGender: String = "",
  val patientAge: String = ""
)

private fun createDemoTicket(
  request: AppointmentRequest,
  transactionId: String = "",
  amount: String = ""
): BookingTicket {
  val now = System.currentTimeMillis()
  val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date(now))
  val number = "HP-DEMO-$stamp-${UUID.randomUUID().toString().take(6).uppercase(Locale.US)}"
  return BookingTicket(
    ticketNumber = number,
    hash = UUID.randomUUID().toString().replace("-", "").take(16),
    hospital = request.facilityName,
    district = request.facilityDistrict,
    date = request.date,
    time = request.time,
    patientName = request.patientName,
    patientPhone = request.patientPhone,
    patientGender = request.patientGender,
    patientAge = request.patientAge,
    reason = request.reason,
    amount = amount,
    receivedAt = now,
    demo = true,
    transactionId = transactionId.trim()
  )
}

=======
  val reason: String
)

>>>>>>> origin/main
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
<<<<<<< HEAD
  var patientName by remember { mutableStateOf("") }
  var patientPhone by remember { mutableStateOf("") }
  var patientGender by remember { mutableStateOf("") }
  var patientAge by remember { mutableStateOf("") }
=======
>>>>>>> origin/main
  var consultationMode by remember { mutableStateOf("Video") }
  var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showTimeOptions by remember { mutableStateOf(false) }
  var submittedRequest by remember { mutableStateOf<AppointmentRequest?>(null) }
  var confirmedTicket by remember(context) { mutableStateOf(BookingTicketStore.latest(context)) }
<<<<<<< HEAD
  var savedTickets by remember(context) { mutableStateOf(BookingTicketStore.all(context)) }
  var showTicketScreen by remember { mutableStateOf(false) }
  var paymentServerUrl by remember { mutableStateOf("") }
  var paymentUrl by remember { mutableStateOf<String?>(null) }
  var showDemoPayment by remember { mutableStateOf(false) }
  var pendingDemoRequest by remember { mutableStateOf<AppointmentRequest?>(null) }
  var showPaymentScreen by remember { mutableStateOf(false) }
  var showPaymentSuccess by remember { mutableStateOf(false) }
  var ticketPendingDownload by remember { mutableStateOf<BookingTicket?>(null) }
  val demoTicketSavedText = stringResource(R.string.demo_ticket_saved)
  val cancelText = stringResource(android.R.string.cancel)
  val exitPaymentFlow = {
    showPaymentScreen = false
    showPaymentSuccess = false
    showTicketScreen = false
    onBack()
  }

  val saveTicketPdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf")
  ) { uri ->
    val ticket = ticketPendingDownload
    val saved = if (uri != null && ticket != null) {
      runCatching {
        val source = AppointmentTicketExporter.generatePdf(context, ticket)
          ?: error("Ticket PDF could not be generated")
        try {
          context.contentResolver.openOutputStream(uri)?.use { output ->
            source.inputStream().use { input -> input.copyTo(output) }
          } ?: error("Ticket PDF destination could not be opened")
        } finally {
          source.delete()
        }
      }.isSuccess
    } else {
      false
    }
    ticketPendingDownload = null
    if (uri != null) {
      Toast.makeText(
        context,
        context.getString(
          if (saved) R.string.ticket_download_success else R.string.ticket_download_failed
        ),
        Toast.LENGTH_SHORT
      ).show()
    }
  }
=======
  var paymentServerUrl by remember { mutableStateOf("") }
  var paymentUrl by remember { mutableStateOf<String?>(null) }
>>>>>>> origin/main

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
<<<<<<< HEAD
  val canSubmit = selectedFacility != null &&
    appointmentDate.isNotBlank() && appointmentTime in APPOINTMENT_TIME_SLOTS && reason.isNotBlank()

  fun buildRequest(): AppointmentRequest? {
    val facility = selectedFacility ?: return null
    val isoDate = selectedDateMillis?.let {
      SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
      }.format(Date(it))
    } ?: appointmentDate
    return AppointmentRequest(
      facilityId = facility.id,
      facilityName = facility.name,
      facilityDistrict = facility.district,
      doctorName = doctorName.trim(),
      date = appointmentDate,
      dateIso = isoDate,
      time = appointmentTime,
      mode = consultationMode,
      reason = reason.trim(),
      patientName = patientName.trim(),
      patientPhone = patientPhone.trim(),
      patientGender = patientGender.trim(),
      patientAge = patientAge.trim()
    )
  }

=======
  val canSubmit = selectedFacility != null && doctorName.isNotBlank() &&
    appointmentDate.isNotBlank() && appointmentTime in APPOINTMENT_TIME_SLOTS && reason.isNotBlank()

>>>>>>> origin/main
  if (showDatePicker) {
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            selectedDateMillis = datePickerState.selectedDateMillis
<<<<<<< HEAD
            appointmentDate = selectedDateMillis?.let {
              SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
              }.format(Date(it))
            } ?: appointmentDate
            showDatePicker = false
          }
        ) { Text(stringResource(android.R.string.ok)) }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(cancelText) }
      }
    ) { DatePicker(state = datePickerState) }
=======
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
>>>>>>> origin/main
  }

  if (showTimeOptions) {
    AlertDialog(
      onDismissRequest = { showTimeOptions = false },
      title = { Text("Choose a slot") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
          APPOINTMENT_TIME_SLOTS.forEach { slot ->
<<<<<<< HEAD
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { appointmentTime = slot; showTimeOptions = false },
              shape = RoundedCornerShape(AppRadius.control),
              color = if (appointmentTime == slot) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            ) {
              Row(
                modifier = Modifier.padding(AppSpacing.md),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(slot, modifier = Modifier.weight(1f))
                if (appointmentTime == slot) Icon(Icons.Rounded.Check, contentDescription = null)
              }
=======
            TextButton(
              onClick = {
                appointmentTime = slot
                showTimeOptions = false
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(slot)
>>>>>>> origin/main
            }
          }
        }
      },
<<<<<<< HEAD
      confirmButton = { TextButton(onClick = { showTimeOptions = false }) { Text("Close") } }
    )
  }

  if (showDemoPayment && pendingDemoRequest != null) {
    AlertDialog(
      onDismissRequest = { showDemoPayment = false; pendingDemoRequest = null },
      title = { Text(stringResource(R.string.demo_payment_title)) },
      text = { Text(stringResource(R.string.demo_payment_body)) },
      confirmButton = {
        TextButton(
          onClick = {
            val request = pendingDemoRequest ?: return@TextButton
            val ticket = createDemoTicket(request)
            BookingTicketStore.save(context, ticket)
            confirmedTicket = ticket
            savedTickets = BookingTicketStore.all(context)
            submittedRequest = request
            onSubmit(request)
            showDemoPayment = false
            pendingDemoRequest = null
            Toast.makeText(context, demoTicketSavedText, Toast.LENGTH_SHORT).show()
          }
        ) { Text(stringResource(R.string.demo_ticket_create)) }
      },
      dismissButton = {
        TextButton(onClick = { showDemoPayment = false; pendingDemoRequest = null }) { Text(cancelText) }
=======
      confirmButton = {
        TextButton(onClick = { showTimeOptions = false }) { Text("Close") }
>>>>>>> origin/main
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
<<<<<<< HEAD
          savedTickets = BookingTicketStore.all(context)
=======
>>>>>>> origin/main
          paymentUrl = null
          Toast.makeText(context, "Ticket saved from the booking service.", Toast.LENGTH_SHORT).show()
        } else {
          Toast.makeText(context, "Ticket details could not be saved. View it in the booking service.", Toast.LENGTH_LONG).show()
        }
      }
    )
    return
  }

<<<<<<< HEAD
  if (showPaymentScreen) {
    PaymentScreen(
      request = buildRequest(),
      onBack = { showPaymentScreen = false },
      onPaid = { request, transactionId ->
        val amountText = context.getString(
          R.string.payment_amount_display,
          context.getString(R.string.payment_amount_value)
        )
        val ticket = createDemoTicket(request, transactionId, amountText)
        BookingTicketStore.save(context, ticket)
        confirmedTicket = ticket
        savedTickets = BookingTicketStore.all(context)
        submittedRequest = request
        onSubmit(request)
        showPaymentScreen = false
        showTicketScreen = false
        showPaymentSuccess = true
      }
    )
    return
  }

  if (showPaymentSuccess && confirmedTicket != null) {
    // Crossfade so the success check dissolves into the ticket instead of a hard cut.
    Crossfade(
      targetState = showTicketScreen,
      animationSpec = tween(durationMillis = 320),
      label = "payment_success_to_ticket"
    ) { ticketVisible ->
      if (ticketVisible) {
        MyTicketScreen(
          tickets = savedTickets,
          onBack = exitPaymentFlow,
          onDownload = { ticket ->
            ticketPendingDownload = ticket
            saveTicketPdfLauncher.launch(
              context.getString(R.string.ticket_file_name, ticket.ticketNumber)
            )
          },
          onDelete = { ticket ->
            BookingTicketStore.delete(context, ticket.ticketNumber)
            val remaining = BookingTicketStore.all(context)
            savedTickets = remaining
            confirmedTicket = remaining.firstOrNull()
            if (remaining.isEmpty()) {
              showTicketScreen = false
              showPaymentSuccess = false
            }
            Toast.makeText(
              context,
              context.getString(R.string.ticket_deleted),
              Toast.LENGTH_SHORT
            ).show()
          },
          onOpenService = if (paymentServerUrl.isBlank()) null else {
            {
              paymentUrl = Uri.parse(paymentServerUrl.trim().trimEnd('/'))
                .buildUpon().appendQueryParameter("embedded", "1").build().toString()
            }
          }
        )
      } else {
        PaymentSuccessScreen(
          ticket = confirmedTicket!!,
          onContinue = { showTicketScreen = true },
          onBackHome = exitPaymentFlow
        )
      }
    }
    return
  }

  if (showTicketScreen) {
    MyTicketScreen(
      tickets = savedTickets,
      onBack = exitPaymentFlow,
      onDownload = { ticket ->
        ticketPendingDownload = ticket
        saveTicketPdfLauncher.launch(
          context.getString(R.string.ticket_file_name, ticket.ticketNumber)
        )
      },
      onDelete = { ticket ->
        BookingTicketStore.delete(context, ticket.ticketNumber)
        val remaining = BookingTicketStore.all(context)
        savedTickets = remaining
        confirmedTicket = remaining.firstOrNull()
        if (remaining.isEmpty()) showTicketScreen = false
        Toast.makeText(
          context,
          context.getString(R.string.ticket_deleted),
          Toast.LENGTH_SHORT
        ).show()
      },
      onOpenService = if (paymentServerUrl.isBlank()) null else {
        {
          paymentUrl = Uri.parse(paymentServerUrl.trim().trimEnd('/'))
            .buildUpon().appendQueryParameter("embedded", "1").build().toString()
        }
      }
    )
    return
  }

  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Online Appointment",
      subtitle = "Book a real appointment with a listed centre",
=======
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Online Appointment",
      subtitle = "Request a consultation from your phone",
>>>>>>> origin/main
      onBack = onBack
    )

    LazyColumn(
<<<<<<< HEAD
      modifier = Modifier
        .fillMaxSize()
        .imePadding(),
      contentPadding = PaddingValues(start = AppSpacing.lg, end = AppSpacing.lg, top = AppSpacing.md, bottom = 112.dp),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      item {
        HealthSurfaceCard(tonalElevation = 0.dp) {
          Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            HealthSectionHeader(title = "Visit details", subtitle = "Choose a centre, clinician and slot")
            OutlinedTextField(
              value = facilityQuery,
              onValueChange = { value -> facilityQuery = value; selectedFacility = null; showFacilityOptions = true },
              label = { Text("Hospital / health centre") },
              placeholder = { Text("Search by name, district or address") },
              leadingIcon = { Icon(Icons.Rounded.LocalHospital, contentDescription = null) },
              trailingIcon = {
                IconButton(onClick = { showFacilityOptions = !showFacilityOptions }, modifier = Modifier.size(AppTouchTarget.dp)) {
                  Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = if (showFacilityOptions) "Hide centres" else "Show centres")
                }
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
                    Text("No listed centre matches this search. You can still call the facility directly.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(AppSpacing.sm))
                  } else {
                    matchingFacilities.forEach { facility ->
                      Surface(
                        modifier = Modifier.fillMaxWidth().heightIn(min = AppTouchTarget.dp).clickable(onClickLabel = "Select ${facility.name}", role = Role.Button) {
                          selectedFacility = facility
                          facilityQuery = "${facility.name} · ${facility.district}"
                          showFacilityOptions = false
                        },
                        shape = RoundedCornerShape(AppRadius.control),
                        color = if (selectedFacility?.id == facility.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                      ) {
                        Column(modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm)) {
                          Text(facility.name, fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                          Text(listOf(facility.district, facility.type).filter(String::isNotBlank).joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
=======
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
>>>>>>> origin/main
                        }
                      }
                    }
                  }
                }
              }
            }
<<<<<<< HEAD
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
              OutlinedTextField(
                value = appointmentDate, onValueChange = {}, label = { Text("Date") }, readOnly = true, singleLine = true,
                trailingIcon = { IconButton(onClick = { showDatePicker = true }, modifier = Modifier.size(AppTouchTarget.dp)) { Icon(Icons.Rounded.CalendarToday, contentDescription = "Choose date") } },
                shape = RoundedCornerShape(AppRadius.control), modifier = Modifier.weight(1f)
              )
              OutlinedTextField(
                value = appointmentTime, onValueChange = {}, label = { Text("Time") }, readOnly = true, singleLine = true,
                trailingIcon = { IconButton(onClick = { showTimeOptions = true }, modifier = Modifier.size(AppTouchTarget.dp)) { Icon(Icons.Rounded.Schedule, contentDescription = "Choose time") } },
                shape = RoundedCornerShape(AppRadius.control), modifier = Modifier.weight(1f)
              )
            }
            OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason for appointment") }, placeholder = { Text("Briefly describe what you need help with") }, leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null) }, maxLines = 4, shape = RoundedCornerShape(AppRadius.control), modifier = Modifier.fillMaxWidth())
          }
        }
      }
      item {
        HealthSurfaceCard(tonalElevation = 0.dp) {
          Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            HealthSectionHeader(title = "Patient details", subtitle = "Optional contact details for the clinic")
            OutlinedTextField(value = patientName, onValueChange = { patientName = it }, label = { Text("Patient name") }, placeholder = { Text("Enter patient name") }, singleLine = true, shape = RoundedCornerShape(AppRadius.control), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = patientPhone, onValueChange = { patientPhone = it }, label = { Text("Patient phone") }, placeholder = { Text("Enter patient phone") }, singleLine = true, shape = RoundedCornerShape(AppRadius.control), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
              OutlinedTextField(value = patientGender, onValueChange = { patientGender = it }, label = { Text("Gender") }, placeholder = { Text("Male / Female / Other") }, singleLine = true, shape = RoundedCornerShape(AppRadius.control), modifier = Modifier.weight(1f))
              OutlinedTextField(value = patientAge, onValueChange = { patientAge = it }, label = { Text("Age") }, placeholder = { Text("Years") }, singleLine = true, shape = RoundedCornerShape(AppRadius.control), modifier = Modifier.weight(1f))
            }
            // Paste the address supplied by your administrator
          }
        }
      }
      item {
        HealthPrimaryButton(
          text = "Continue to payment",
          onClick = {
            val request = buildRequest() ?: return@HealthPrimaryButton
            submittedRequest = request
            onSubmit(request)
            showPaymentScreen = true
          },
          enabled = canSubmit, leadingIcon = Icons.Rounded.CalendarToday, modifier = Modifier.fillMaxWidth()
        )
      }
      item {
        Surface(
          onClick = {
            val tickets = BookingTicketStore.all(context)
            savedTickets = tickets
            confirmedTicket = tickets.firstOrNull()
            if (tickets.isNotEmpty()) showTicketScreen = true
            else Toast.makeText(context, "No saved ticket yet.", Toast.LENGTH_SHORT).show()
          },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
          tonalElevation = 2.dp
        ) {
          Row(
            modifier = Modifier.padding(AppSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
          ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
              Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text("My tickets", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
              Text("View your saved booking ticket", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f))
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
          }
        }
      }
    }
  }

}

@Composable
private fun PaymentScreen(
  request: AppointmentRequest?,
  onBack: () -> Unit,
  onPaid: (AppointmentRequest, String) -> Unit
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val upiId = stringResource(R.string.payment_upi_id_value)
  val payeeName = stringResource(R.string.payment_payee_name)
  val amountValue = stringResource(R.string.payment_amount_value)
  val amountLabel = stringResource(R.string.payment_amount_display, amountValue)
  val paymentNote = stringResource(R.string.payment_qr_note)
  val notProvided = stringResource(R.string.ticket_not_provided)
  val upiUri = remember(upiId, payeeName, amountValue, paymentNote) {
    AppointmentTicketExporter.upiPaymentUri(
      vpa = upiId,
      payeeName = payeeName,
      amount = "$amountValue.00",
      note = paymentNote
    )
  }
  val qrBitmap = remember(upiUri) {
    AppointmentTicketExporter.qrBitmapForPayload(upiUri, size = 768)
  }
  var transactionId by rememberSaveable { mutableStateOf("") }
  var submittedTransactionId by rememberSaveable { mutableStateOf<String?>(null) }
  val normalizedTransaction = transactionId.trim()
  val transactionSubmitted = submittedTransactionId != null &&
    submittedTransactionId == normalizedTransaction
  val canPay = request != null && transactionSubmitted
  val hospitalSummary = request?.let {
    listOf(it.facilityName, it.facilityDistrict).filter(String::isNotBlank).joinToString(" · ")
  }.orEmpty().ifBlank { notProvided }
  val dateSummary = request?.let {
    listOf(it.date, it.time).filter(String::isNotBlank).joinToString(" · ")
  }.orEmpty().ifBlank { notProvided }
  val doctorSummary = request?.doctorName?.ifBlank { notProvided } ?: notProvided
  val modeSummary = request?.mode?.ifBlank { notProvided } ?: notProvided
  val gpayName = stringResource(R.string.payment_app_gpay)
  val phonePeName = stringResource(R.string.payment_app_phonepe)
  val naviName = stringResource(R.string.payment_app_navi)
  val paymentApps = listOf(
    PaymentApp(gpayName, "gpay.png", "com.google.android.apps.nbu.paisa.user"),
    PaymentApp(phonePeName, "phone-pe.jpg", "com.phonepe.app"),
    PaymentApp(naviName, "navi.png", "com.naviapp")
  )

  fun copyUpiId() {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(
      ClipData.newPlainText(context.getString(R.string.payment_upi_id_label), upiId)
    )
    Toast.makeText(context, context.getString(R.string.payment_upi_copied), Toast.LENGTH_SHORT).show()
  }

  fun openUpiApp(packageName: String, name: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)).apply {
      setPackage(packageName)
    }
    runCatching { context.startActivity(intent) }.onFailure {
      Toast.makeText(
        context,
        context.getString(R.string.payment_app_not_installed, name),
        Toast.LENGTH_SHORT
      ).show()
    }
  }

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    ModernScreenHeader(
      title = stringResource(R.string.payment_header_title),
      subtitle = stringResource(R.string.payment_header_subtitle),
      onBack = onBack
    )
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        start = AppSpacing.lg,
        end = AppSpacing.lg,
        top = AppSpacing.md,
        bottom = 112.dp
      ),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      item {
        HealthSurfaceCard(tonalElevation = 0.dp) {
          Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.payment_amount_label),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = amountLabel,
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 38.sp,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1
                )
              }
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
              ) {
                Text(
                  text = stringResource(R.string.payment_amount_badge),
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 11.sp,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Text(
              text = stringResource(R.string.payment_summary_title),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleMedium
            )
            if (request == null) {
              Text(
                text = stringResource(R.string.payment_summary_missing),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
              )
            } else {
              PaymentSummaryLine(stringResource(R.string.payment_summary_hospital), hospitalSummary)
              PaymentSummaryLine(stringResource(R.string.payment_summary_doctor), doctorSummary)
              PaymentSummaryLine(stringResource(R.string.payment_summary_datetime), dateSummary)
              PaymentSummaryLine(stringResource(R.string.payment_summary_mode), modeSummary)
            }
          }
        }
      }

      item {
        HealthSurfaceCard(tonalElevation = 0.dp) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            Text(
              text = stringResource(R.string.payment_scan_title),
              fontFamily = ModernDisplayFontFamily,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = stringResource(R.string.payment_scan_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(AppSpacing.xs))
            Surface(
              shape = RoundedCornerShape(26.dp),
              color = Color.White,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
              shadowElevation = 5.dp,
              modifier = Modifier.size(232.dp)
            ) {
              if (qrBitmap != null) {
                Image(
                  bitmap = qrBitmap.asImageBitmap(),
                  contentDescription = stringResource(R.string.payment_qr_description),
                  modifier = Modifier.fillMaxSize().padding(12.dp),
                  contentScale = ContentScale.Fit
                )
              } else {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.QrCode,
                    contentDescription = stringResource(R.string.payment_qr_description),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp)
                  )
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(AppRadius.control),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(start = AppSpacing.md, end = AppSpacing.sm, top = AppSpacing.sm, bottom = AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(R.string.payment_upi_id_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = upiId,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                TextButton(onClick = ::copyUpiId) {
                  Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = stringResource(R.string.payment_copy_upi),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                  )
                }
              }
            }
          }
        }
      }

      item {
        HealthSurfaceCard(tonalElevation = 0.dp) {
          Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            Text(
              text = stringResource(R.string.payment_pay_with_app),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleMedium
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
              paymentApps.forEach { app ->
                Surface(
                  onClick = { openUpiApp(app.packageName, app.name) },
                  shape = RoundedCornerShape(20.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                  tonalElevation = 1.dp,
                  modifier = Modifier.weight(1f)
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = AppSpacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                  ) {
                    Surface(
                      shape = CircleShape,
                      color = Color.White,
                      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                      modifier = Modifier.size(48.dp)
                    ) {
                      AsyncImage(
                        model = assetFileUri("upi_icons", app.assetName),
                        contentDescription = app.name,
                        modifier = Modifier
                          .fillMaxSize()
                          .padding(8.dp)
                          .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                      )
                    }
                    Text(
                      text = app.name,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }
              }
            }
=======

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
>>>>>>> origin/main
          }
        }
      }

      item {
        HealthSurfaceCard(tonalElevation = 0.dp) {
<<<<<<< HEAD
          Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Text(
              text = stringResource(R.string.payment_transaction_title),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleMedium
            )
            Text(
              text = stringResource(R.string.payment_transaction_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
              value = transactionId,
              onValueChange = { transactionId = it },
              label = { Text(stringResource(R.string.payment_transaction_label)) },
              placeholder = { Text(stringResource(R.string.payment_transaction_placeholder)) },
              minLines = 3,
              maxLines = 5,
              keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
              shape = RoundedCornerShape(AppRadius.control),
              modifier = Modifier.fillMaxWidth()
            )
            if (transactionSubmitted) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = LocalHealthColors.current.success,
                  modifier = Modifier.size(18.dp)
                )
                Text(
                  text = stringResource(R.string.payment_transaction_submitted),
                  style = MaterialTheme.typography.bodySmall,
                  color = LocalHealthColors.current.success,
                  fontWeight = FontWeight.SemiBold
                )
              }
            } else {
              HealthSecondaryButton(
                text = stringResource(R.string.payment_transaction_submit),
                onClick = {
                  when {
                    normalizedTransaction.isBlank() -> Toast.makeText(
                      context,
                      context.getString(R.string.payment_transaction_required),
                      Toast.LENGTH_SHORT
                    ).show()
                    normalizedTransaction.length < 6 -> Toast.makeText(
                      context,
                      context.getString(R.string.payment_transaction_short),
                      Toast.LENGTH_SHORT
                    ).show()
                    else -> {
                      submittedTransactionId = normalizedTransaction
                      transactionId = normalizedTransaction
                      focusManager.clearFocus()
                    }
                  }
                },
                enabled = normalizedTransaction.isNotBlank(),
                tonal = true
              )
            }
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = stringResource(R.string.payment_honest_note),
=======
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
>>>>>>> origin/main
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
<<<<<<< HEAD
            Spacer(Modifier.height(AppSpacing.xs))
            HealthPrimaryButton(
              text = stringResource(R.string.payment_done),
              onClick = { if (request != null) onPaid(request, submittedTransactionId.orEmpty()) },
              enabled = canPay,
              leadingIcon = Icons.Rounded.CheckCircle,
=======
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
>>>>>>> origin/main
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }
<<<<<<< HEAD
    }
  }
}

private data class PaymentApp(
  val name: String,
  val assetName: String,
  val packageName: String
)

@Composable
private fun PaymentSummaryLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
    verticalAlignment = Alignment.Top
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.38f)
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(0.62f),
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun MyTicketScreen(
  tickets: List<BookingTicket>,
  onBack: () -> Unit,
  onDownload: (BookingTicket) -> Unit,
  onDelete: (BookingTicket) -> Unit,
  onOpenService: (() -> Unit)?
) {
  val context = LocalContext.current
  var deleteTarget by remember { mutableStateOf<BookingTicket?>(null) }

  deleteTarget?.let { pending ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      title = { Text(stringResource(R.string.ticket_delete)) },
      text = {
        Text("Delete ticket ${pending.ticketNumber}? This cannot be undone.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            onDelete(pending)
            deleteTarget = null
          }
        ) {
          Text(stringResource(R.string.ticket_delete), color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) {
          Text(stringResource(android.R.string.cancel))
        }
      }
    )
  }

  Column(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = stringResource(R.string.ticket_header_title),
      subtitle = stringResource(R.string.ticket_header_subtitle),
      onBack = onBack
    )
    if (tickets.isNotEmpty()) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = AppSpacing.lg, end = AppSpacing.lg, top = AppSpacing.md, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)
      ) {
        item {
          Text(
            text = "${tickets.size} booked ${if (tickets.size == 1) "ticket" else "tickets"}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        items(tickets, key = { it.ticketNumber }) { ticket ->
          TicketSummaryCard(
            ticket = ticket,
            onShare = { AppointmentTicketExporter.generateAndSharePdf(context, ticket) },
            onDownload = { onDownload(ticket) },
            onDelete = { deleteTarget = ticket },
            onOpenService = onOpenService
          )
        }
      }
    } else {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        HealthStateCard(
          title = "No ticket",
          message = "No saved ticket is available.",
          icon = Icons.Rounded.CheckCircle,
          tone = HealthTone.NEUTRAL,
          modifier = Modifier.fillMaxWidth()
        )
=======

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
>>>>>>> origin/main
      }
    }
  }
}

@Composable
<<<<<<< HEAD
private fun PaymentSuccessScreen(
  ticket: BookingTicket,
  onContinue: () -> Unit,
  onBackHome: () -> Unit
) {
  val ringProgress = remember { Animatable(0f) }
  val checkScale = remember { Animatable(0f) }
  val successColor = LocalHealthColors.current.success
  val successContainer = LocalHealthColors.current.successContainer

  LaunchedEffect(Unit) {
    ringProgress.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing))
    checkScale.animateTo(
      1f,
      spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
      )
    )
    delay(1400)
    onContinue()
  }

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    ModernScreenHeader(
      title = stringResource(R.string.payment_success_title),
      onBack = onBackHome
    )
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(start = AppSpacing.lg, end = AppSpacing.lg, top = AppSpacing.xl, bottom = 112.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      Box(modifier = Modifier.size(136.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawCircle(color = successContainer)
          drawArc(
            color = successColor,
            startAngle = -90f,
            sweepAngle = 360f * ringProgress.value,
            useCenter = false,
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
          )
        }
        Box(
          modifier = Modifier
            .size(86.dp)
            .scale(checkScale.value)
            .clip(CircleShape)
            .background(successColor),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(48.dp)
          )
        }
      }
      Text(
        text = stringResource(R.string.payment_success_title),
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )
      Text(
        text = stringResource(R.string.payment_success_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      Spacer(Modifier.height(AppSpacing.xs))
      HealthSurfaceCard(tonalElevation = 0.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
          PaymentSummaryLine(
            stringResource(R.string.payment_success_amount),
            ticket.amount.ifBlank { "-" }
          )
          PaymentSummaryLine(
            stringResource(R.string.payment_success_transaction),
            ticket.transactionId.ifBlank { stringResource(R.string.ticket_not_provided) }
          )
          PaymentSummaryLine(
            stringResource(R.string.payment_summary_hospital),
            listOf(ticket.hospital, ticket.district)
              .filter(String::isNotBlank)
              .joinToString(" · ")
              .ifBlank { stringResource(R.string.ticket_not_provided) }
          )
        }
      }
      Text(
        text = stringResource(R.string.payment_success_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      Spacer(Modifier.height(AppSpacing.sm))
      HealthPrimaryButton(
        text = stringResource(R.string.payment_view_ticket),
        onClick = onContinue,
        leadingIcon = Icons.Rounded.ReceiptLong
      )
      HealthSecondaryButton(
        text = stringResource(R.string.payment_back_home),
        onClick = onBackHome,
        tonal = true
      )
    }
  }
}

@Composable
private fun AppointmentIntroCard(detailsReady: Boolean, bookingUrlReady: Boolean, ticketReady: Boolean) {
  HealthSurfaceCard(modifier = Modifier.scrollReveal(), tonalElevation = 0.dp) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.md), verticalAlignment = Alignment.CenterVertically) {
      Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp)) }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text("Request a consultation", fontFamily = ModernDisplayFontFamily, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Details stay on this phone until you continue to the booking service.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
=======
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
>>>>>>> origin/main
      }
      HealthStatusPill(text = "Not confirmed", tone = HealthTone.INFO)
    }
    Spacer(modifier = Modifier.height(AppSpacing.md))
<<<<<<< HEAD
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
      AppointmentStep(number = "1", label = "Details", complete = detailsReady, active = !detailsReady, modifier = Modifier.weight(1f))
      AppointmentStep(number = "2", label = stringResource(R.string.appointment_step_payment), complete = bookingUrlReady || ticketReady, active = detailsReady && !ticketReady, modifier = Modifier.weight(1f))
      AppointmentStep(number = "3", label = stringResource(R.string.appointment_step_ticket), complete = ticketReady, active = ticketReady, modifier = Modifier.weight(1f))
    }
  }
}

@Composable
private fun AppointmentStep(number: String, label: String, complete: Boolean, active: Boolean = false, modifier: Modifier = Modifier) {
  val container = when {
    complete -> MaterialTheme.colorScheme.primaryContainer
    active -> MaterialTheme.colorScheme.secondaryContainer
    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
  }
  val content = when {
    complete -> MaterialTheme.colorScheme.onPrimaryContainer
    active -> MaterialTheme.colorScheme.onSecondaryContainer
    else -> MaterialTheme.colorScheme.onSurfaceVariant
  }
  Surface(modifier = modifier.heightIn(min = 44.dp), shape = RoundedCornerShape(AppRadius.control), color = container, contentColor = content, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)), tonalElevation = 0.dp) {
    Row(modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
      Surface(modifier = Modifier.size(22.dp), shape = CircleShape, color = if (complete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), contentColor = if (complete) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface) {
        Box(contentAlignment = Alignment.Center) {
          if (complete) Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp)) else Text(number, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
      }
      Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}

@Composable
private fun TicketSummaryCard(
  ticket: BookingTicket,
  onShare: () -> Unit,
  onDownload: () -> Unit,
  onDelete: () -> Unit,
  onOpenService: (() -> Unit)? = null
) {
  val qrBitmap = remember(ticket) { AppointmentTicketExporter.qrBitmap(ticket) }
  val navy = Color(0xFF0B2C6B)
  val healthcareBlue = Color(0xFF1E6FB8)
  val teal = Color(0xFF1FA97A)

  Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(18.dp, RoundedCornerShape(34.dp))
        .clip(RoundedCornerShape(34.dp))
    ) {
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(Brush.verticalGradient(listOf(Color(0xFFF5FAFF), Color.White)))
      )
      Image(
        painter = painterResource(R.drawable.lily_bg),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize().alpha(0.12f).blur(12.dp)
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
           .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "TICKET",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            color = navy.copy(alpha = 0.55f)
          )
          Spacer(Modifier.weight(1f))
          TicketActionButton(
            icon = Icons.Rounded.Share,
            contentDescription = "Share ticket",
            tint = navy,
            onClick = onShare
          )
          Spacer(Modifier.width(6.dp))
          TicketActionButton(
            icon = Icons.Rounded.Download,
            contentDescription = "Download ticket PDF",
            tint = healthcareBlue,
            onClick = onDownload
          )
          Spacer(Modifier.width(6.dp))
          TicketActionButton(
            icon = Icons.Rounded.Delete,
            contentDescription = "Delete ticket",
            tint = MaterialTheme.colorScheme.error,
            onClick = onDelete
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(navy, healthcareBlue)))
            .padding(18.dp)
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Image(
                painter = painterResource(R.drawable.ticket_logo),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                contentScale = ContentScale.Fit
              )
              Text(
                text = "HealthPulse Manipur",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = Color.White
              )
            }
            Text(
              text = "Patient Ticket",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 28.sp,
              color = Color.White
            )
            Text(
              text = "Consultation Receipt",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color.White.copy(alpha = 0.86f)
            )
          }
        }

        Box(
          modifier = Modifier
            .shadow(6.dp, RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.horizontalGradient(listOf(navy, healthcareBlue)))
            .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
          Text(
            text = ticket.ticketNumber,
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = Color.White
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            ModernDetailRow(Icons.Rounded.Person, "Patient Name", ticket.patientName.ifBlank { "Not provided" }, healthcareBlue, navy)
            ModernDetailRow(Icons.Rounded.Phone, "Phone No.", ticket.patientPhone.ifBlank { "Not provided" }, healthcareBlue, navy)
            ModernDetailRow(Icons.Rounded.Wc, "Gender", ticket.patientGender.ifBlank { "Not provided" }, healthcareBlue, navy)
            ModernDetailRow(Icons.Rounded.Cake, "Age", ticket.patientAge.ifBlank { "Not provided" }, healthcareBlue, navy)
            ModernDetailRow(Icons.Rounded.LocalHospital, "Hospital", listOf(ticket.hospital, ticket.district).filter(String::isNotBlank).joinToString(" · ").ifBlank { "Not provided" }, healthcareBlue, navy)
            ModernDetailRow(Icons.Rounded.CalendarToday, "Date & Time to Visit", listOf(ticket.date, ticket.time).filter(String::isNotBlank).joinToString(" · ").ifBlank { "Not provided" }, healthcareBlue, navy)
            ModernDetailRow(Icons.Rounded.Description, "Reason of Appointment", ticket.reason.ifBlank { "Not provided" }, healthcareBlue, navy)
            ModernDetailRow(
              Icons.Rounded.Payments,
              stringResource(R.string.ticket_amount_paid),
              ticket.amount.ifBlank { stringResource(R.string.ticket_not_provided) },
              healthcareBlue,
              navy
            )
            ModernDetailRow(
              Icons.Rounded.ReceiptLong,
              stringResource(R.string.ticket_transaction_id),
              ticket.transactionId.ifBlank { stringResource(R.string.ticket_not_provided) },
              healthcareBlue,
              navy
            )
          }

          if (qrBitmap != null) {
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = Color.White,
              border = BorderStroke(1.dp, Color(0xFFDCEBFA)),
              shadowElevation = 8.dp,
              modifier = Modifier.size(152.dp)
            ) {
              Image(
                bitmap = qrBitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.ticket_qr_description),
                modifier = Modifier.fillMaxSize().padding(10.dp),
                contentScale = ContentScale.Fit
              )
            }
          }
        }

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = Color.White,
          border = BorderStroke(1.dp, healthcareBlue.copy(alpha = 0.16f)),
          shadowElevation = 6.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
          ) {
            TransactionColumn("Date", ticket.date.ifBlank { "-" }, healthcareBlue, navy)
            Box(modifier = Modifier.width(1.dp).height(42.dp).background(healthcareBlue.copy(alpha = 0.14f)))
            TransactionColumn("Time", ticket.time.ifBlank { "-" }, healthcareBlue, navy)
            Box(modifier = Modifier.width(1.dp).height(42.dp).background(healthcareBlue.copy(alpha = 0.14f)))
            TransactionColumn(
              stringResource(R.string.ticket_transaction_id),
              ticket.transactionId.ifBlank { ticket.hash.take(12).uppercase() }.take(16).ifBlank { "-" },
              healthcareBlue,
              navy
            )
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
        ) {
          Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val firstWave = Path().apply {
              moveTo(0f, h * 0.46f)
              quadraticBezierTo(w * 0.28f, h * 0.06f, w * 0.58f, h * 0.38f)
              quadraticBezierTo(w * 0.82f, h * 0.62f, w, h * 0.32f)
              lineTo(w, h)
              lineTo(0f, h)
              close()
            }
            drawPath(firstWave, navy.copy(alpha = 0.92f))

            val secondWave = Path().apply {
              moveTo(0f, h * 0.64f)
              quadraticBezierTo(w * 0.25f, h * 0.30f, w * 0.52f, h * 0.56f)
              quadraticBezierTo(w * 0.78f, h * 0.84f, w, h * 0.50f)
              lineTo(w, h)
              lineTo(0f, h)
              close()
            }
            drawPath(secondWave, teal.copy(alpha = 0.88f))
          }
          Text(
            text = "Thank You",
            color = Color.White,
            fontFamily = FontFamily.Cursive,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.Center)
          )
        }
      }
    }

    if (onOpenService != null) {
      HealthSecondaryButton(
        text = stringResource(R.string.open_booking_service),
        onClick = onOpenService,
        tonal = true,
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}

@Composable
private fun TicketActionButton(
  icon: ImageVector,
  contentDescription: String,
  tint: Color,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .size(34.dp)
      .clip(CircleShape)
      .background(tint.copy(alpha = 0.10f))
      .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(17.dp)
    )
  }
}

@Composable
private fun DetailBlock(icon: ImageVector, label: String, value: String, labelColor: Color, valueColor: Color) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = labelColor.copy(alpha = 0.06f),
    border = BorderStroke(1.dp, labelColor.copy(alpha = 0.12f)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = labelColor.copy(alpha = 0.12f),
          modifier = Modifier.size(24.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = labelColor, modifier = Modifier.size(12.dp))
          }
        }
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = labelColor)
      }
      Text(
        text = value,
        fontFamily = FontFamily.Serif,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        lineHeight = 16.sp
      )
    }
  }
}

@Composable
private fun ModernDetailRow(icon: ImageVector, label: String, value: String, labelColor: Color, valueColor: Color) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = labelColor.copy(alpha = 0.10f),
      modifier = Modifier.size(30.dp)
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = labelColor, modifier = Modifier.size(15.dp))
      }
    }
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = labelColor)
      Text(
        text = value.ifBlank { "Not provided" },
        fontFamily = FontFamily.Serif,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        lineHeight = 17.sp
      )
    }
  }
}

@Composable
private fun TransactionMiniCard(label: String, value: String, labelColor: Color, valueColor: Color, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = Color.White.copy(alpha = 0.82f),
    border = BorderStroke(1.dp, labelColor.copy(alpha = 0.16f)),
    shadowElevation = 2.dp
  ) {
    Column(
      modifier = Modifier.padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = labelColor, textAlign = TextAlign.Center)
      Text(
        text = value,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        textAlign = TextAlign.Center,
        maxLines = 2,
=======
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
>>>>>>> origin/main
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
<<<<<<< HEAD
private fun FullScreenDetail(label: String, value: String, labelColor: Color, valueColor: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = labelColor)
    Text(
      text = value,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = valueColor,
      lineHeight = 17.sp,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun TicketDetailLine(label: String, value: String, labelColor: Color, valueColor: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = labelColor
    )
    Text(
      text = value,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = valueColor,
      lineHeight = 17.sp,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun TransactionColumn(label: String, value: String, labelColor: Color, valueColor: Color) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp)
  ) {
    Text(
      text = label,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = labelColor,
      textAlign = TextAlign.Center
    )
    Text(
      text = value,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = valueColor,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
  }
}
@Composable
private fun PaymentWebView(url: String, onClose: () -> Unit, onTicketConfirmed: (String) -> Unit) {
  // placeholder kept for compatibility; not used in this flow
}
=======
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
>>>>>>> origin/main

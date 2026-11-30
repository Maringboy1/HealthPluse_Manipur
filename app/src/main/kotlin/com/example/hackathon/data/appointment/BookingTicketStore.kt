package com.example.hackathon.data.appointment

import android.content.Context
import org.json.JSONObject

/**
 * Ticket issued by the linked booking service.
 *
 * The app stores only the ticket details returned by that service. It does not
 * issue, confirm or verify a booking locally.
 */
data class BookingTicket(
  val ticketNumber: String,
  val hash: String,
  val hospital: String,
  val district: String,
  val date: String,
  val time: String,
  val patientName: String,
  val patientPhone: String,
  val amount: String,
  val receivedAt: Long,
  val demo: Boolean = false
)

object BookingTicketStore {
  private const val PREFS_NAME = "healthpulse_booking_ticket"
  private const val KEY_LATEST = "latest_ticket"

  fun save(context: Context, ticket: BookingTicket) {
    val json = JSONObject().apply {
      put("ticketNumber", ticket.ticketNumber)
      put("hash", ticket.hash)
      put("hospital", ticket.hospital)
      put("district", ticket.district)
      put("date", ticket.date)
      put("time", ticket.time)
      put("patientName", ticket.patientName)
      put("patientPhone", ticket.patientPhone)
      put("amount", ticket.amount)
      put("receivedAt", ticket.receivedAt)
      put("demo", if (ticket.demo) 1 else 0)
    }
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_LATEST, json.toString())
      .apply()
  }

  fun fromJson(raw: String): BookingTicket? {
    return runCatching {
      val json = JSONObject(raw)
      BookingTicket(
        ticketNumber = json.optString("ticketNumber"),
        hash = json.optString("hash"),
        hospital = json.optString("hospital"),
        district = json.optString("district"),
        date = json.optString("date"),
        time = json.optString("time"),
        patientName = json.optString("patientName"),
        patientPhone = json.optString("patientPhone"),
        amount = json.optString("amount"),
        receivedAt = json.optLong("receivedAt", System.currentTimeMillis()),
        demo = json.optInt("demo", 0) == 1
      )
    }.getOrNull()?.takeIf { it.ticketNumber.isNotBlank() }
  }

  fun saveJson(context: Context, raw: String): BookingTicket? {
    val ticket = fromJson(raw) ?: return null
    save(context, ticket)
    return ticket
  }

  fun latest(context: Context): BookingTicket? {
    val raw = context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(KEY_LATEST, null)
      ?.takeIf { it.isNotBlank() }
      ?: return null
    return runCatching {
      val json = JSONObject(raw)
      BookingTicket(
        ticketNumber = json.optString("ticketNumber"),
        hash = json.optString("hash"),
        hospital = json.optString("hospital"),
        district = json.optString("district"),
        date = json.optString("date"),
        time = json.optString("time"),
        patientName = json.optString("patientName"),
        patientPhone = json.optString("patientPhone"),
        amount = json.optString("amount"),
        receivedAt = json.optLong("receivedAt"),
        demo = json.optInt("demo", 0) == 1
      )
    }.getOrNull()?.takeIf { it.ticketNumber.isNotBlank() }
  }

  fun clear(context: Context) {
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .remove(KEY_LATEST)
      .apply()
  }
}

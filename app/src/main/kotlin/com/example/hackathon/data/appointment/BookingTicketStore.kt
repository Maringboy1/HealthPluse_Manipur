package com.example.hackathon.data.appointment

import android.content.Context
<<<<<<< HEAD
import org.json.JSONArray
=======
>>>>>>> origin/main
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
<<<<<<< HEAD
  val patientGender: String = "",
  val patientAge: String = "",
  val reason: String = "",
  val amount: String,
  val receivedAt: Long,
  val demo: Boolean = false,
  val transactionId: String = ""
=======
  val amount: String,
  val receivedAt: Long,
  val demo: Boolean = false
>>>>>>> origin/main
)

object BookingTicketStore {
  private const val PREFS_NAME = "healthpulse_booking_ticket"
  private const val KEY_LATEST = "latest_ticket"
<<<<<<< HEAD
  private const val KEY_TICKETS = "tickets"

  private fun BookingTicket.toJson(): JSONObject = JSONObject().apply {
    put("ticketNumber", ticketNumber)
    put("hash", hash)
    put("hospital", hospital)
    put("district", district)
    put("date", date)
    put("time", time)
    put("patientName", patientName)
    put("patientPhone", patientPhone)
    put("patientGender", patientGender)
    put("patientAge", patientAge)
    put("reason", reason)
    put("amount", amount)
    put("transactionId", transactionId)
    put("receivedAt", receivedAt)
    put("demo", if (demo) 1 else 0)
  }

  fun save(context: Context, ticket: BookingTicket) {
    val prefs = context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val existing = readTickets(context)
      .filterNot { it.ticketNumber == ticket.ticketNumber }
    val updated = (existing + ticket).sortedByDescending { it.receivedAt }
    val array = JSONArray().apply {
      updated.forEach { put(it.toJson()) }
    }
    prefs.edit()
      .putString(KEY_TICKETS, array.toString())
      .putString(KEY_LATEST, ticket.toJson().toString())
=======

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
>>>>>>> origin/main
      .apply()
  }

  fun fromJson(raw: String): BookingTicket? {
<<<<<<< HEAD
    return runCatching { fromJsonObject(JSONObject(raw)) }.getOrNull()
  }

  private fun fromJsonObject(json: JSONObject): BookingTicket? {
    return BookingTicket(
      ticketNumber = json.optString("ticketNumber"),
      hash = json.optString("hash"),
      hospital = json.optString("hospital"),
      district = json.optString("district"),
      date = json.optString("date"),
      time = json.optString("time"),
      patientName = json.optString("patientName"),
      patientPhone = json.optString("patientPhone"),
      patientGender = json.optString("patientGender"),
      patientAge = json.optString("patientAge"),
      reason = json.optString("reason"),
      amount = json.optString("amount"),
      receivedAt = json.optLong("receivedAt", System.currentTimeMillis()),
      demo = json.optInt("demo", 0) == 1,
      transactionId = json.optString("transactionId")
    ).takeIf { it.ticketNumber.isNotBlank() }
=======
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
>>>>>>> origin/main
  }

  fun saveJson(context: Context, raw: String): BookingTicket? {
    val ticket = fromJson(raw) ?: return null
    save(context, ticket)
    return ticket
  }

<<<<<<< HEAD
  /** All saved tickets, newest first. */
  fun all(context: Context): List<BookingTicket> = readTickets(context)

  private fun readTickets(context: Context): List<BookingTicket> {
    val prefs = context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val fromArray = prefs.getString(KEY_TICKETS, null)
      ?.takeIf { it.isNotBlank() }
      ?.let { raw ->
        runCatching {
          val array = JSONArray(raw)
          buildList {
            for (index in 0 until array.length()) {
              fromJsonObject(array.getJSONObject(index))?.let(::add)
            }
          }
        }.getOrDefault(emptyList())
      }
      .orEmpty()

    if (fromArray.isNotEmpty()) {
      return fromArray.sortedByDescending { it.receivedAt }
    }

    // Migrate a single legacy ticket if the list key is missing.
    val legacy = prefs.getString(KEY_LATEST, null)
      ?.takeIf { it.isNotBlank() }
      ?.let { fromJson(it) }
    return listOfNotNull(legacy)
  }

  fun latest(context: Context): BookingTicket? =
    readTickets(context).maxByOrNull { it.receivedAt }

  fun delete(context: Context, ticketNumber: String) {
    val prefs = context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val updated = readTickets(context)
      .filterNot { it.ticketNumber == ticketNumber }
      .sortedByDescending { it.receivedAt }
    val array = JSONArray().apply {
      updated.forEach { put(it.toJson()) }
    }
    val editor = prefs.edit().putString(KEY_TICKETS, array.toString())
    if (updated.isEmpty()) {
      editor.remove(KEY_LATEST)
    } else {
      editor.putString(KEY_LATEST, updated.first().toJson().toString())
    }
    editor.apply()
=======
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
>>>>>>> origin/main
  }

  fun clear(context: Context) {
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .remove(KEY_LATEST)
<<<<<<< HEAD
      .remove(KEY_TICKETS)
=======
>>>>>>> origin/main
      .apply()
  }
}

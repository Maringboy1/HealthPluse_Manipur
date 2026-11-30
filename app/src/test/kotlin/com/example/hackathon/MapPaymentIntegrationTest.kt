package com.example.hackathon

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MapPaymentIntegrationTest {
  private fun file(path: String): File =
    listOf(File(path), File("app/$path"), File("../$path"), File(path.removePrefix("app/")))
      .firstOrNull { it.exists() }
      ?: File(path)

  private fun source(path: String): String = file(path).readText()

  @Test
  fun mapKeepsBundledHtmlParityAndNativeBoundaries() {
    val mapHtml = source("map/manipur_healthcare_map.html")
    val assetHtml = source("app/src/main/assets/manipur_healthcare_map.html")
    val style = source("app/src/main/assets/native_map_style.json")

    assertTrue("Map HTML must be copied to assets byte-for-byte", mapHtml == assetHtml)
    assertTrue("MapLibre engine must be bundled", mapHtml.contains("src=\"./maplibre-gl.js\""))
    assertTrue("MapLibre CSS must be bundled", mapHtml.contains("href=\"./maplibre-gl.css\""))
    assertTrue("LGD boundaries must be embedded", mapHtml.contains("window.MANIPUR_BOUNDARIES"))
    assertTrue("Standard style must be local", mapHtml.contains("'carto-light'"))
    assertTrue("Map pins must still be published only", mapHtml.contains("coordinateStatus"))
    assertTrue("Bundled MapLibre script must exist", file("map/maplibre-gl.js").length() > 100_000)
    assertTrue("Bundled worker must exist", file("map/maplibre-gl-csp-worker.js").length() > 100_000)
    assertTrue("Bundled CSS must exist", file("map/maplibre-gl.css").length() > 10_000)

    assertTrue("Native style must use the bundled state boundary", style.contains("asset://manipur_state.geojson"))
    assertTrue("Native style must use all 16 district boundaries", style.contains("asset://manipur_districts.geojson"))
    assertTrue("Native style must keep standard basemap", style.contains("carto-light"))
    assertTrue("Native style must keep satellite basemap", style.contains("satellite"))
    assertTrue("Native style must cluster published pins", style.contains("\"cluster\": true"))
    assertTrue("Native style must draw route layers", style.contains("route-line"))
    assertTrue("Native style must draw the user location", style.contains("user-location-point"))
    assertTrue("Native state boundary must exist", file("app/src/main/assets/manipur_state.geojson").length() > 1_000)
    assertTrue("Native district boundaries must exist", file("app/src/main/assets/manipur_districts.geojson").length() > 10_000)
  }

  @Test
  fun mapScreenUsesNativeMapLibreInsteadOfAWebView() {
    val screen = source("src/main/kotlin/com/example/hackathon/ui/facilities/HealthcareMapScreen.kt")
    val controller = source("src/main/kotlin/com/example/hackathon/ui/facilities/NativeMapController.kt")
    val data = source("src/main/kotlin/com/example/hackathon/ui/facilities/MapDirectoryData.kt")

    assertTrue("Native MapView must be used", screen.contains("org.maplibre.android.maps.MapView"))
    assertTrue("MapLibre must be initialized before MapView", screen.contains("MapLibre.getInstance("))
    assertTrue("MapLibre construction must fail gracefully", screen.contains("Map engine could not start"))
    assertTrue("MapLibre map must be attached", screen.contains("getMapAsync"))
    assertTrue("Native controller must exist", screen.contains("NativeMapController(context)"))
    assertFalse("Map screen must not load the HTML fallback", screen.contains("manipur_healthcare_map.html"))
    assertFalse("Map screen must not create a WebView", screen.contains("WebView("))
    assertFalse("Map screen must not call loadUrl", screen.contains("loadUrl("))
    assertFalse("Map screen must not rely on file URL access", screen.contains("allowFileAccessFromFileURLs"))

    assertTrue("Controller must own the MapLibre map", controller.contains("MapLibreMap"))
    assertTrue("Controller must draw facilities as GeoJSON", controller.contains("GeoJsonSource"))
    assertTrue("Controller must support offline caching", controller.contains("OfflineManager"))
    assertTrue("Controller must support zoom", controller.contains("zoomIn()"))
    assertTrue("Controller must support locate-me", controller.contains("setUserLocation"))
    assertTrue("Controller must support dropped pin", controller.contains("setDroppedPin"))
    assertTrue("Controller must support basemap toggle", controller.contains("applyBasemap"))
    assertTrue("Controller must support theme toggle", controller.contains("applyTheme"))

    assertTrue("Directory must honour published pins only", data.contains("hasUsableMapPin"))
    assertTrue("Directory must reject unverified coordinates", data.contains("isPlausibleFacilityCoordinates"))
    assertTrue("Directory must support search", data.contains("fun filterFacilities"))
    assertTrue("Directory must support saved places", data.contains("\"saved\""))
    assertTrue("Directory must support emergency tier", data.contains("\"emergency\""))
    assertTrue("Directory must support offline plus codes", data.contains("object OpenLocationCode"))
    assertTrue("Directory must support road routing", data.contains("object RoutePlanner"))
    assertTrue("Directory must support place photos", data.contains("object PlacePhotos"))
    assertTrue("Directory must support place lookup", data.contains("fun geocodePlace"))
  }

  @Test
  fun bookingScreensHaveNoHardcodedLocalhost() {
    val appointment = source("src/main/kotlin/com/example/hackathon/ui/patient/OnlineAppointmentScreen.kt")
    val mapHtml = source("map/manipur_healthcare_map.html")
    val assetHtml = source("app/src/main/assets/manipur_healthcare_map.html")
    val all = listOf(appointment, mapHtml, assetHtml)

    all.forEachIndexed { index, text ->
      assertFalse("localhost link must be removed ($index)", text.contains("localhost", ignoreCase = true))
      assertFalse("emulator localhost link must be removed ($index)", text.contains("10.0.2.2"))
      assertFalse("loopback link must be removed ($index)", text.contains("127.0.0.1"))
    }
    assertTrue("Booking URL must start empty", appointment.contains("paymentServerUrl by remember { mutableStateOf(\"\") }"))
    assertTrue("Booking URL must be user supplied", appointment.contains("Paste the address supplied by your administrator"))
  }

  @Test
  fun paymentSavesServiceIssuedTicket() {
    val webView = source("src/main/kotlin/com/example/hackathon/ui/patient/PaymentWebView.kt")
    val appointment = source("src/main/kotlin/com/example/hackathon/ui/patient/OnlineAppointmentScreen.kt")
    val service = source("qrpay/src/app/page.tsx")

    assertTrue("Ticket bridge must exist", webView.contains("AndroidPaymentBridge"))
    assertTrue("Requested URL must be tracked", webView.contains("lastRequestedUrl"))
    assertFalse("Redirect must not be reset by recomposition", webView.contains("webView.url != url"))
    assertTrue("App must save the ticket", appointment.contains("BookingTicketStore.saveJson"))
    assertTrue("Service must hand over the ticket", service.contains("bridge.ticketConfirmed"))
    assertTrue("Preferred doctor must be consumed", service.contains("incomingDoctor"))
    assertTrue("Demo ticket path must exist", source("qrpay/src/app/api/payments/demo-confirm/route.ts").contains("demo-paid"))
    assertTrue("Demo ticket must be labelled", appointment.contains("Demo ticket from booking service"))
    assertFalse("App must not claim payment success locally", appointment.contains("Payment successful"))
  }
}

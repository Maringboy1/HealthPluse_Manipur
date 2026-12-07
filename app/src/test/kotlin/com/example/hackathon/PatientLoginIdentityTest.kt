package com.example.hackathon

import com.example.hackathon.data.firebase.PatientLoginIdentity
import org.junit.Assert.assertEquals
import org.junit.Test

class PatientLoginIdentityTest {

  @Test
  fun normalizesIndianPhoneInputsToE164() {
    assertEquals("+919876543210", PatientLoginIdentity.normalizePhone("98765 43210"))
    assertEquals("+919876543210", PatientLoginIdentity.normalizePhone("+91 98765-43210"))
    assertEquals("+919876543210", PatientLoginIdentity.normalizePhone("09876543210"))
  }

  @Test
  fun derivesStableFirebaseEmailAliasFromPhone() {
    assertEquals(
      "patient_919876543210@healthpulse.invalid",
      PatientLoginIdentity.authEmailForPhone("+919876543210")
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun rejectsInvalidPhoneNumbers() {
    PatientLoginIdentity.normalizePhone("12345")
  }
}

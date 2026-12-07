package com.example.hackathon

import com.example.hackathon.data.model.CareCaseStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CareCaseStatusTest {
  @Test
  fun sentAndSyncedBothMeanSentToCloud() {
    assertEquals(CareCaseStatus.SENT_TO_CLOUD, CareCaseStatus.from("SENT"))
    assertEquals(CareCaseStatus.SENT_TO_CLOUD, CareCaseStatus.from("SYNCED"))
    assertEquals("Sent to cloud", CareCaseStatus.from("SYNCED").label)
  }

  @Test
  fun failedStatesAreNotSent() {
    assertEquals(CareCaseStatus.FAILED, CareCaseStatus.from("FAILED"))
    assertEquals(CareCaseStatus.FAILED, CareCaseStatus.from("ERROR"))
    assertEquals("Not sent", CareCaseStatus.FAILED.label)
  }

  @Test
  fun repliesMeanReviewedButNeverViewed() {
    val reviewed = CareCaseStatus.from("SYNCED", hasReply = true)
    assertEquals(CareCaseStatus.REVIEWED, reviewed)
    assertEquals("Reviewed", reviewed.label)
    assertFalse(CareCaseStatus.values().any { it.label.equals("Viewed", ignoreCase = true) })
    assertFalse(CareCaseStatus.values().any { it.label.equals("Delivered", ignoreCase = true) })
  }
}

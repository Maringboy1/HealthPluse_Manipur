package com.example.hackathon.ui.theme

import androidx.compose.ui.unit.dp

/** Shared spacing rhythm. Screens should use these instead of ad-hoc values. */
object AppSpacing {
  val xs = 4.dp
  val sm = 8.dp
  val md = 12.dp
  val lg = 16.dp
  val xl = 24.dp
  val xxl = 32.dp
}

/** Shared corner language. Cards use [card]; floating surfaces use [floating]. */
object AppRadius {
  val control = 12.dp
  val card = 16.dp
  val section = 20.dp
  val floating = 28.dp
}

/** Minimum interactive target required by Material accessibility guidance. */
const val AppTouchTarget = 48

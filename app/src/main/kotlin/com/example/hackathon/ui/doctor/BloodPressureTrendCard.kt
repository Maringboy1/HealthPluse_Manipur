package com.example.hackathon.ui.doctor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun BloodPressureTrendCard(case: SharedCase) {
  val readings = remember(case.id, case.includedCheckIns) {
    case.includedCheckIns
      .filter { it.systolic > 0 && it.diastolic > 0 }
      .sortedBy { it.timestamp }
      .takeLast(14)
  }
  val dateTimeFormatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
  val axisFormatter = remember { SimpleDateFormat("dd MMM\nHH:mm", Locale.getDefault()) }

  Card(
    shape = RoundedCornerShape(AppRadius.card),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      0.75.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.md),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Blood pressure trend",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "From shared check-ins • ${readings.size} reading${if (readings.size == 1) "" else "s"}",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Surface(
          shape = RoundedCornerShape(AppRadius.control),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          border = BorderStroke(
            0.75.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
          )
        ) {
          Text(
            text = "mmHg",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
          )
        }
      }

      if (readings.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(AppRadius.control),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          border = BorderStroke(
            0.75.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
          ),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "No blood pressure readings shared",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(AppSpacing.md)
          )
        }
        return@Card
      }

      val latest = readings.last()
      val lowValue = readings.minOf { minOf(it.systolic, it.diastolic).toFloat() }
      val highValue = readings.maxOf { maxOf(it.systolic, it.diastolic).toFloat() }
      val minY = minOf(60f, lowValue - 10f).coerceAtLeast(0f)
      val maxY = maxOf(160f, highValue + 10f)
      val yRange = (maxY - minY).coerceAtLeast(1f)
      val yTicks = (0..3).map { maxY - yRange * it / 3f }
      val chartHeight = 210.dp
      val labelWidth = 36.dp
      val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
      val systolicColor = LocalHealthColors.current.danger
      val diastolicColor = MaterialTheme.colorScheme.primary
      val chartDescription =
        "Blood pressure trend. Latest reading ${latest.systolic} over ${latest.diastolic} mmHg across ${readings.size} shared readings."

      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        border = BorderStroke(
          0.75.dp,
          MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(AppSpacing.md),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Latest shared reading",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 10.5.sp,
              color = MaterialTheme.colorScheme.primary
            )
            Text(
              text = "${latest.systolic}/${latest.diastolic}",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 24.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${dateTimeFormatter.format(Date(latest.timestamp))} • patient-entered values",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 10.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(LocalHealthColors.current.dangerContainer.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Default.Favorite,
              contentDescription = null,
              tint = LocalHealthColors.current.danger,
              modifier = Modifier.size(19.dp)
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier
            .width(labelWidth)
            .height(chartHeight),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.End
        ) {
          yTicks.forEach { value ->
            Text(
              text = value.roundToInt().toString(),
              fontFamily = ModernDisplayFontFamily,
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          modifier = Modifier
            .weight(1f)
            .height(chartHeight)
            .clip(RoundedCornerShape(AppRadius.control))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .border(
              BorderStroke(
                0.75.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
              ),
              RoundedCornerShape(AppRadius.control)
            )
            .semantics(mergeDescendants = true) { contentDescription = chartDescription }
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val leftPad = 10.dp.toPx()
            val rightPad = 10.dp.toPx()
            val topPad = 12.dp.toPx()
            val bottomPad = 12.dp.toPx()
            val plotWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            fun xFor(index: Int): Float =
              if (readings.size == 1) leftPad + plotWidth / 2f
              else leftPad + plotWidth * index / (readings.size - 1).toFloat()

            fun yFor(value: Float): Float = topPad + (maxY - value) / yRange * plotHeight

            yTicks.forEach { value ->
              val y = yFor(value)
              drawLine(
                color = gridColor,
                start = Offset(leftPad, y),
                end = Offset(size.width - rightPad, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 5.dp.toPx()))
              )
            }

            listOf(120f to systolicColor, 80f to diastolicColor).forEach { (value, color) ->
              if (value in minY..maxY) {
                val y = yFor(value)
                drawLine(
                  color = color.copy(alpha = 0.5f),
                  start = Offset(leftPad, y),
                  end = Offset(size.width - rightPad, y),
                  strokeWidth = 1.3.dp.toPx(),
                  pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))
                )
              }
            }

            val systolicPoints = readings.mapIndexed { index, item ->
              Offset(xFor(index), yFor(item.systolic.toFloat()))
            }
            val diastolicPoints = readings.mapIndexed { index, item ->
              Offset(xFor(index), yFor(item.diastolic.toFloat()))
            }

            fun drawArea(points: List<Offset>, color: Color) {
              val baseline = size.height - bottomPad
              val area = Path().apply {
                moveTo(points.first().x, baseline)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, baseline)
                close()
              }
              drawPath(
                path = area,
                brush = Brush.verticalGradient(
                  colors = listOf(color.copy(alpha = 0.16f), color.copy(alpha = 0.01f)),
                  startY = topPad,
                  endY = baseline
                )
              )
            }

            fun drawSeries(points: List<Offset>, color: Color, squareMarkers: Boolean) {
              if (points.size > 1) {
                val path = Path().apply {
                  moveTo(points.first().x, points.first().y)
                  points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                  path = path,
                  color = color,
                  style = Stroke(
                    width = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                  )
                )
              }
              val radius = 4.dp.toPx()
              points.forEach { point ->
                if (squareMarkers) {
                  drawRect(
                    color = color,
                    topLeft = Offset(point.x - radius, point.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f)
                  )
                } else {
                  drawCircle(color = color, radius = radius, center = point)
                }
              }
            }

            drawArea(systolicPoints, systolicColor)
            drawArea(diastolicPoints, diastolicColor)
            drawSeries(systolicPoints, systolicColor, false)
            drawSeries(diastolicPoints, diastolicColor, true)

            drawCircle(
              color = systolicColor.copy(alpha = 0.18f),
              radius = 9.dp.toPx(),
              center = systolicPoints.last()
            )
            drawCircle(
              color = systolicColor,
              radius = 4.dp.toPx(),
              center = systolicPoints.last()
            )
          }
        }
      }

      val labelIndices = when {
        readings.size == 1 -> listOf(0)
        readings.size <= 4 -> readings.indices.toList()
        else -> listOf(0, readings.size / 3, readings.size * 2 / 3, readings.lastIndex).distinct()
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = labelWidth + 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        labelIndices.forEach { index ->
          Text(
            text = axisFormatter.format(Date(readings[index].timestamp)),
            fontFamily = ModernDisplayFontFamily,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 11.sp
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        TrendLegendKey(color = systolicColor, label = "Systolic")
        TrendLegendKey(color = diastolicColor, label = "Diastolic")
        Text(
          text = "Dashed: 120/80 limits",
          fontFamily = ModernDisplayFontFamily,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Plotted from BP values the patient chose to share. The app did not measure these values; this is not a diagnosis.",
          fontFamily = ModernDisplayFontFamily,
          fontSize = 10.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(AppSpacing.sm)
        )
      }
    }
  }
}

@Composable
private fun TrendLegendKey(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .width(18.dp)
        .height(3.dp)
        .clip(RoundedCornerShape(percent = 50))
        .background(color)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 10.5.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

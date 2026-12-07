package com.example.hackathon.ui.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val BP_MIN_Y = 30f
private const val BP_MAX_Y = 190f
private val BP_Y_TICKS = listOf(180, 140, 120, 80, 40)
private val BP_CHART_HEIGHT = 208.dp
private val BP_LABEL_WIDTH = 38.dp
private val BP_PLOT_PADDING = 12.dp

@Composable
fun BpTrendReport(
  logs: List<DailyHealthLog>,
  modifier: Modifier = Modifier
) {
  val readings = remember(logs) {
    logs
      .filter { it.systolic > 0 && it.diastolic > 0 }
      .sortedBy { it.timestamp }
      .takeLast(14)
  }
  val dateFormatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
  var showTable by remember { mutableStateOf(false) }
  var selectedIndex by remember { mutableIntStateOf(-1) }

  if (selectedIndex >= readings.size) selectedIndex = -1
  val selected = readings.getOrNull(selectedIndex)
  val systolicAvg = if (readings.isEmpty()) 0 else readings.map { it.systolic }.average().roundToInt()
  val diastolicAvg = if (readings.isEmpty()) 0 else readings.map { it.diastolic }.average().roundToInt()
  val pulseAvg = readings.filter { it.pulse > 0 }.map { it.pulse }.average().let {
    if (it.isNaN()) 0 else it.roundToInt()
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(AppRadius.card),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      0.75.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.md),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(AppRadius.control))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ShowChart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(Modifier.width(AppSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.bp_trend_title),
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = stringResource(R.string.bp_trend_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      if (readings.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(AppRadius.control),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(AppSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
          ) {
            Text(
              text = stringResource(R.string.bp_trend_empty_title),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = stringResource(R.string.bp_trend_empty_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
          }
        }
        return@Card
      }

      Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        FilterChip(
          selected = !showTable,
          onClick = { showTable = false },
          label = { Text(stringResource(R.string.bp_trend_chart)) }
        )
        FilterChip(
          selected = showTable,
          onClick = { showTable = true },
          label = { Text(stringResource(R.string.bp_trend_table)) }
        )
      }

      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          SummaryValue(
            label = stringResource(R.string.bp_trend_average),
            value = "$systolicAvg/$diastolicAvg"
          )
          SummaryValue(
            label = stringResource(R.string.bp_trend_readings),
            value = readings.size.toString()
          )
          SummaryValue(
            label = stringResource(R.string.bp_trend_pulse),
            value = if (pulseAvg == 0) "—" else pulseAvg.toString()
          )
        }
      }

      if (showTable) {
        BpTable(readings, dateFormatter)
      } else {
        BpChart(
          readings = readings,
          selectedIndex = selectedIndex,
          onSelect = { selectedIndex = it },
          dateFormatter = dateFormatter
        )

        BeFastRow(readings)

        if (selected != null) {
          ScrubReadoutCard(
            log = selected,
            dateFormatter = dateFormatter,
            modifier = Modifier.semantics {
              liveRegion = LiveRegionMode.Polite
              contentDescription = "Blood pressure ${selected.systolic} over ${selected.diastolic}, ${dateFormatter.format(Date(selected.timestamp))}"
            }
          )
        } else {
          Text(
            text = stringResource(R.string.bp_trend_scrub_hint),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }

      Text(
        text = stringResource(R.string.bp_trend_disclaimer),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = AppSpacing.xs)
      )
    }
  }
}

@Composable
private fun SummaryValue(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
    )
    Text(
      text = value,
      fontFamily = ModernDisplayFontFamily,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onPrimaryContainer
    )
  }
}

@Composable
private fun BpChart(
  readings: List<DailyHealthLog>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  dateFormatter: SimpleDateFormat
) {
  val healthColors = LocalHealthColors.current
  val systolicColor = healthColors.danger
  val diastolicColor = MaterialTheme.colorScheme.primary
  val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
  val safeColor = healthColors.success
  val plotHeight = BP_CHART_HEIGHT - (BP_PLOT_PADDING * 2)
  val chartDescription = remember(readings) {
    val latest = readings.last()
    "Blood pressure chart. ${readings.size} reading${if (readings.size == 1) "" else "s"}. " +
      "Latest ${latest.systolic} over ${latest.diastolic} mmHg."
  }

  Surface(
    shape = RoundedCornerShape(AppRadius.control),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    border = BorderStroke(
      0.75.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    ),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(modifier = Modifier.padding(vertical = AppSpacing.sm)) {
      Box(
        modifier = Modifier
          .width(BP_LABEL_WIDTH)
          .height(BP_CHART_HEIGHT)
      ) {
        BP_Y_TICKS.forEach { tick ->
          val y = BP_PLOT_PADDING + plotHeight * ((BP_MAX_Y - tick) / (BP_MAX_Y - BP_MIN_Y))
          Text(
            text = tick.toString(),
            fontFamily = ModernDisplayFontFamily,
            fontSize = 9.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .offset(y = y - 7.dp)
              .padding(end = 4.dp)
          )
        }
      }
      Spacer(Modifier.width(4.dp))
      Box(
        modifier = Modifier
          .weight(1f)
          .height(BP_CHART_HEIGHT)
          .clip(RoundedCornerShape(AppRadius.control))
          .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.35f))
          .semantics(mergeDescendants = true) { contentDescription = chartDescription }
          .pointerInput(readings.size) {
            val padPx = BP_PLOT_PADDING.toPx()
            detectTapGestures { offset ->
              onSelect(indexFromOffset(offset.x, size.width.toFloat(), readings.size, padPx))
            }
          }
          .pointerInput(readings.size) {
            val padPx = BP_PLOT_PADDING.toPx()
            detectHorizontalDragGestures { change, _ ->
              onSelect(indexFromOffset(change.position.x, size.width.toFloat(), readings.size, padPx))
            }
          }
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val leftPad = BP_PLOT_PADDING.toPx()
          val rightPad = BP_PLOT_PADDING.toPx()
          val topPad = BP_PLOT_PADDING.toPx()
          val bottomPad = BP_PLOT_PADDING.toPx()
          val plotWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
          val plotHeightPx = (size.height - topPad - bottomPad).coerceAtLeast(1f)

          fun yFor(value: Float): Float =
            topPad + (BP_MAX_Y - value) / (BP_MAX_Y - BP_MIN_Y) * plotHeightPx

          fun xFor(index: Int): Float =
            if (readings.size == 1) leftPad + plotWidth / 2f
            else leftPad + plotWidth * index / (readings.size - 1).toFloat()

          drawRect(
            color = safeColor.copy(alpha = 0.09f),
            topLeft = Offset(leftPad, yFor(120f)),
            size = androidx.compose.ui.geometry.Size(plotWidth, yFor(60f) - yFor(120f))
          )

          BP_Y_TICKS.forEach { tick ->
            val y = yFor(tick.toFloat())
            drawLine(
              color = gridColor,
              start = Offset(leftPad, y),
              end = Offset(size.width - rightPad, y),
              strokeWidth = 1.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 5.dp.toPx()))
            )
          }

          listOf(120f to systolicColor, 80f to diastolicColor).forEach { (value, color) ->
            drawLine(
              color = color.copy(alpha = 0.42f),
              start = Offset(leftPad, yFor(value)),
              end = Offset(size.width - rightPad, yFor(value)),
              strokeWidth = 1.2.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))
            )
          }

          val systolicPoints = readings.mapIndexed { index, item ->
            Offset(xFor(index), yFor(item.systolic.toFloat()))
          }
          val diastolicPoints = readings.mapIndexed { index, item ->
            Offset(xFor(index), yFor(item.diastolic.toFloat()))
          }

          fun drawSeries(points: List<Offset>, color: Color, square: Boolean) {
            if (points.size > 1) {
              drawPath(
                path = Path().apply {
                  moveTo(points.first().x, points.first().y)
                  points.drop(1).forEach { lineTo(it.x, it.y) }
                },
                color = color,
                style = Stroke(
                  width = 2.4.dp.toPx(),
                  cap = StrokeCap.Round,
                  join = StrokeJoin.Round
                )
              )
            }
            points.forEachIndexed { index, point ->
              val radius = if (selectedIndex == index) 6.dp.toPx() else 4.dp.toPx()
              if (square) {
                drawRect(
                  color = color,
                  topLeft = Offset(point.x - radius, point.y - radius),
                  size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f)
                )
              } else {
                drawCircle(color = color, radius = radius, center = point)
              }
              if (selectedIndex == index) {
                drawCircle(
                  color = color.copy(alpha = 0.22f),
                  radius = radius + 4.dp.toPx(),
                  center = point
                )
              }
            }
          }

          fun drawArea(points: List<Offset>, color: Color) {
            val baseline = size.height - bottomPad
            drawPath(
              path = Path().apply {
                moveTo(points.first().x, baseline)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, baseline)
                close()
              },
              brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.14f), color.copy(alpha = 0.01f)),
                startY = topPad,
                endY = baseline
              )
            )
          }

          drawArea(systolicPoints, systolicColor)
          drawArea(diastolicPoints, diastolicColor)
          drawSeries(systolicPoints, systolicColor, square = false)
          drawSeries(diastolicPoints, diastolicColor, square = true)

          readings.forEachIndexed { index, log ->
            val hasBeFast = beFastLetters(log).any { it.second }
            if (hasBeFast) {
              val point = systolicPoints[index]
              drawCircle(
                color = Color.Transparent,
                radius = 1f,
                center = point
              )
              drawCircle(
                color = healthColors.danger.copy(alpha = 0.55f),
                radius = 9.dp.toPx(),
                center = point,
                style = Stroke(width = 2.dp.toPx())
              )
            }
          }
        }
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
      .padding(start = BP_LABEL_WIDTH + 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    labelIndices.forEach { index ->
      Text(
        text = dateFormatter.format(Date(readings[index].timestamp)),
        fontFamily = ModernDisplayFontFamily,
        fontSize = 9.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 2,
        lineHeight = 11.sp,
        modifier = Modifier.weight(1f)
      )
    }
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    verticalAlignment = Alignment.CenterVertically
  ) {
    LegendKey(color = systolicColor, label = stringResource(R.string.bp_trend_systolic))
    LegendKey(color = diastolicColor, label = stringResource(R.string.bp_trend_diastolic))
    LegendKey(
      color = safeColor.copy(alpha = 0.45f),
      label = stringResource(R.string.bp_trend_safe_range)
    )
    LegendKey(
      color = healthColors.danger,
      label = stringResource(R.string.bp_trend_befast)
    )
  }
}

private fun indexFromOffset(x: Float, width: Float, count: Int, padPx: Float): Int {
  if (count <= 0) return -1
  val plotWidth = (width - padPx * 2f).coerceAtLeast(1f)
  val progress = ((x - padPx) / plotWidth).coerceIn(0f, 1f)
  return (progress * (count - 1)).roundToInt().coerceIn(0, count - 1)
}

@Composable
private fun LegendKey(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(width = 16.dp, height = 3.dp)
        .clip(RoundedCornerShape(percent = 50))
        .background(color)
    )
    Spacer(Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1
    )
  }
}

private fun beFastLetters(log: DailyHealthLog): List<Pair<String, Boolean>> {
  val balance = log.balanceDizziness
  val eyes = log.strokeSevereHeadache
  val face = log.strokeFaceDroop
  val arm = log.strokeArmWeakness
  val speech = log.strokeSpeechDifficulty
  return listOf(
    "B" to balance,
    "E" to eyes,
    "F" to face,
    "A" to arm,
    "S" to speech,
    "T" to (balance || eyes || face || arm || speech)
  )
}

@Composable
private fun BeFastRow(readings: List<DailyHealthLog>) {
  val latest = readings.last()
  val letters = beFastLetters(latest)
  val active = letters.filter { it.second }.map { it.first }
  val description = if (active.isEmpty()) {
    "BE-FAST: no flags on latest reading"
  } else {
    "BE-FAST flags on latest reading: ${active.joinToString(", ")}"
  }
  Text(
    text = stringResource(R.string.bp_trend_befast),
    style = MaterialTheme.typography.labelMedium,
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.semantics { contentDescription = description }
  )
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
  ) {
    letters.forEach { (letter, flagged) ->
      val container = if (flagged) LocalHealthColors.current.dangerContainer else MaterialTheme.colorScheme.surfaceVariant
      val content = if (flagged) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurfaceVariant
      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = container,
        border = BorderStroke(
          0.75.dp,
          if (flagged) LocalHealthColors.current.danger.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.weight(1f)
      ) {
        Text(
          text = letter,
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = content,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(vertical = 6.dp)
        )
      }
    }
  }
}

@Composable
private fun ScrubReadoutCard(
  log: DailyHealthLog,
  dateFormatter: SimpleDateFormat,
  modifier: Modifier = Modifier
) {
  val healthColors = LocalHealthColors.current
  val active = beFastLetters(log).filter { it.second }.map { it.first }
  Surface(
    shape = RoundedCornerShape(AppRadius.control),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(
      0.75.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    ),
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(AppSpacing.md),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.bp_trend_selected),
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = "${log.systolic}/${log.diastolic}",
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = dateFormatter.format(Date(log.timestamp)),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
          text = if (active.isEmpty()) {
            stringResource(R.string.bp_trend_befast)
          } else {
            "${stringResource(R.string.bp_trend_befast)}: ${active.joinToString(", ")}"
          },
          style = MaterialTheme.typography.labelSmall,
          color = if (active.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else healthColors.danger
        )
      }
      Surface(
        shape = CircleShape,
        color = healthColors.dangerContainer.copy(alpha = 0.7f),
        modifier = Modifier.size(40.dp)
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Text(
            text = "${log.pulse}",
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = healthColors.danger
          )
        }
      }
    }
  }
}

@Composable
private fun BpTable(
  readings: List<DailyHealthLog>,
  dateFormatter: SimpleDateFormat
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.sm),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = stringResource(R.string.bp_trend_date),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(1.3f)
      )
      Text(
        text = stringResource(R.string.bp_trend_systolic),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(0.8f),
        textAlign = TextAlign.Center
      )
      Text(
        text = stringResource(R.string.bp_trend_diastolic),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(0.8f),
        textAlign = TextAlign.Center
      )
      Text(
        text = stringResource(R.string.bp_trend_befast),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(0.8f),
        textAlign = TextAlign.End
      )
    }
    readings.reversed().forEach { log ->
      val active = beFastLetters(log).filter { it.second }.map { it.first }
      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = dateFormatter.format(Date(log.timestamp)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.weight(1.3f)
          )
          Text(
            text = log.systolic.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = LocalHealthColors.current.danger,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.8f)
          )
          Text(
            text = log.diastolic.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.8f)
          )
          Text(
            text = if (active.isEmpty()) "—" else active.joinToString(","),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (active.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else LocalHealthColors.current.danger,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(0.8f)
          )
        }
      }
    }
  }
}

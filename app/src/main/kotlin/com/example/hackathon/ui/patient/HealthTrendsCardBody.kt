package com.example.hackathon.ui.patient

import android.graphics.Paint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.hackathon.R
import com.example.hackathon.data.health.BpDayPoint
import com.example.hackathon.data.health.BpTrendRange
import com.example.hackathon.data.health.BpTrendState
import com.example.hackathon.ui.theme.LocalAppThemeIsDark
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

private val ChartAxisLabelWidth = 24.dp
private val ChartRightPadding = 2.dp
private val ChartTopPadding = 6.dp
private val ChartBottomPadding = 16.dp
private const val ChartMinPressure = 60f
private const val ChartMaxPressure = 160f
private val ChartGridValues = listOf(150, 120, 90, 60)
private val SbpTealLight = Color(0xFF0F766E)
private val DbpAmberLight = Color(0xFFB45309)
private val SbpTealDark = Color(0xFF5EEAD4)
private val DbpAmberDark = Color(0xFFFBBF24)

private data class ChartSnapshot(
  val range: BpTrendRange,
  val points: List<BpDayPoint>,
  val windowStartMillis: Long
)

/**
 * Body of the existing Health Trends card. It is deliberately given the exact height the old
 * placeholder spacer used, so the surrounding card never changes size.
 */
@Composable
internal fun HealthTrendsBody(
  state: BpTrendState,
  onSelectRange: (BpTrendRange) -> Unit,
  modifier: Modifier = Modifier,
  ranges: List<BpTrendRange> = listOf(BpTrendRange.SEVEN_DAYS, BpTrendRange.THIRTY_DAYS)
) {
  Box(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        LegendRow(modifier = Modifier.padding(end = 8.dp))
        RangeSegmentedControl(selected = state.range, onSelect = onSelectRange, ranges = ranges)
      }
      AnimatedContent(
        targetState = ChartSnapshot(
          range = state.range,
          points = state.points,
          windowStartMillis = state.windowStartMillis
        ),
        modifier = Modifier.fillMaxWidth().weight(1f),
        transitionSpec = {
          fadeIn(tween(durationMillis = 300)) togetherWith fadeOut(tween(durationMillis = 300))
        },
        label = "bp_trend_range"
      ) { snapshot ->
        BloodPressureChart(
          points = snapshot.points,
          range = snapshot.range,
          windowStartMillis = snapshot.windowStartMillis,
          latestSystolic = state.latestSystolic,
          latestDiastolic = state.latestDiastolic,
          averageSystolic = state.averageSystolic,
          averageDiastolic = state.averageDiastolic,
          modifier = Modifier.fillMaxSize()
        )
      }
      SummaryRow(state = state)
    }
  }
}

@Composable
private fun RangeSegmentedControl(
  selected: BpTrendRange,
  onSelect: (BpTrendRange) -> Unit,
  ranges: List<BpTrendRange>
) {
  val isDark = LocalAppThemeIsDark.current
  val trackColor = if (isDark) Color.Black.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.06f)
  val selectedText = SbpTealLight
  val unselectedText = MaterialTheme.colorScheme.onSurfaceVariant

  Surface(
    modifier = Modifier.width(176.dp).height(36.dp),
    shape = RoundedCornerShape(10.dp),
    color = trackColor
  ) {
    Row(modifier = Modifier.fillMaxSize().padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
      ranges.forEach { range ->
        val isSelected = range == selected
        Surface(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Tab) { onSelect(range) },
          shape = RoundedCornerShape(8.dp),
          color = if (isSelected) Color.White else Color.Transparent,
          shadowElevation = 0.dp
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = when (range) {
                BpTrendRange.SEVEN_DAYS -> stringResource(R.string.health_trends_range_7)
                BpTrendRange.THIRTY_DAYS -> stringResource(R.string.health_trends_range_30)
                BpTrendRange.ALL -> stringResource(R.string.health_trends_range_all)
              },
              fontFamily = ModernDisplayFontFamily,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              fontSize = 11.sp,
              color = if (isSelected) selectedText else unselectedText,
              maxLines = 1,
              softWrap = false
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LegendRow(modifier: Modifier = Modifier) {
  val isDark = LocalAppThemeIsDark.current
  val sbpColor = if (isDark) SbpTealDark else SbpTealLight
  val dbpColor = if (isDark) DbpAmberDark else DbpAmberLight
  Row(
    modifier = modifier.height(14.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    LegendItem(text = "SBP", color = sbpColor, dashed = false, circle = true)
    LegendItem(text = "DBP", color = dbpColor, dashed = true, circle = false)
  }
}

@Composable
private fun LegendItem(
  text: String,
  color: Color,
  dashed: Boolean,
  circle: Boolean
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Canvas(modifier = Modifier.width(18.dp).height(10.dp)) {
      val y = size.height / 2f
      drawLine(
        color = color,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = 1.8.dp.toPx(),
        cap = StrokeCap.Round,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.dp.toPx())) else null
      )
      if (circle) {
        drawCircle(color = color, radius = 2.6.dp.toPx(), center = Offset(size.width / 2f, y))
      } else {
        drawRect(
          color = color,
          topLeft = Offset(size.width / 2f - 2.5.dp.toPx(), y - 2.5.dp.toPx()),
          size = Size(5.dp.toPx(), 5.dp.toPx())
        )
      }
    }
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = text,
      fontSize = 9.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun BloodPressureChart(
  points: List<BpDayPoint>,
  range: BpTrendRange,
  windowStartMillis: Long,
  latestSystolic: Int?,
  latestDiastolic: Int?,
  averageSystolic: Int?,
  averageDiastolic: Int?,
  modifier: Modifier = Modifier
) {
  val isDark = LocalAppThemeIsDark.current
  val density = LocalDensity.current
  val sbpColor = if (isDark) SbpTealDark else SbpTealLight
  val dbpColor = if (isDark) DbpAmberDark else DbpAmberLight
  val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.16f else 0.10f)
  val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
  val cardColor = lerp(MaterialTheme.colorScheme.surface, Color(0xFFFFE082), 0.35f)
  val dateFormatter = remember {
    SimpleDateFormat("d MMM", Locale.getDefault()).apply { timeZone = TimeZone.getDefault() }
  }
  val axisDateFormatter = remember(range) {
    SimpleDateFormat(
      if (range == BpTrendRange.SEVEN_DAYS) "d" else "d MMM",
      Locale.getDefault()
    ).apply { timeZone = TimeZone.getDefault() }
  }
  val xLabelPaint = remember(labelColor, density) {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = labelColor.toArgb()
      textAlign = Paint.Align.CENTER
      textSize = with(density) { 8.sp.toPx() }
    }
  }
  val yLabelPaint = remember(labelColor, density) {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = labelColor.toArgb()
      textAlign = Paint.Align.RIGHT
      textSize = with(density) { 8.sp.toPx() }
    }
  }

  val descriptionDays = if (range == BpTrendRange.ALL) {
    if (points.size >= 2) {
      ((points.last().dayStartMillis - points.first().dayStartMillis) / 86_400_000L + 1L)
        .coerceAtLeast(1L)
        .toInt()
    } else {
      1
    }
  } else {
    range.days
  }
  val chartDescription = if (latestSystolic != null && latestDiastolic != null && averageSystolic != null && averageDiastolic != null) {
    stringResource(
      R.string.health_trends_chart_description,
      latestSystolic,
      latestDiastolic,
      descriptionDays,
      averageSystolic,
      averageDiastolic
    )
  } else {
    stringResource(R.string.health_trends_chart_empty_description)
  }
  val scrubHint = stringResource(R.string.health_trends_scrub_hint)

  var selectedIndex by remember(points) { mutableIntStateOf(-1) }
  val selected = points.getOrNull(selectedIndex)
  val selectedDescription = selected?.let {
    stringResource(
      R.string.health_trends_selected_description,
      dateFormatter.format(Date(it.dayStartMillis)),
      it.systolic,
      it.diastolic
    )
  }

  BoxWithConstraints(modifier = modifier) {
    val maxOffset = (range.days - 1).coerceAtLeast(1)
    val minOffset = points.minOfOrNull { it.dayOffset } ?: 0
    val maxDataOffset = points.maxOfOrNull { it.dayOffset } ?: maxOffset
    val spanOffset = (maxDataOffset - minOffset).coerceAtLeast(1)
    val plotWidthDp = (maxWidth - ChartAxisLabelWidth - ChartRightPadding)
      .coerceAtLeast(1.dp)
    val tooltipWidth = 116.dp

    fun fractionFor(offset: Int): Float =
      if (points.size <= 1) 0f
      else ((offset - minOffset).toFloat() / spanOffset).coerceIn(0f, 1f)

    fun selectNearest(x: Float) {
      if (points.isEmpty()) return
      val leftPx = with(density) { ChartAxisLabelWidth.toPx() }
      val widthPx = with(density) { plotWidthDp.toPx() }
      selectedIndex = points.indices.minByOrNull { index ->
        val pointX = leftPx + widthPx * fractionFor(points[index].dayOffset)
        abs(pointX - x)
      } ?: -1
    }

    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .semantics {
          contentDescription = chartDescription
          stateDescription = selectedDescription ?: scrubHint
          liveRegion = LiveRegionMode.Polite
        }
        .pointerInput(points, range) {
          detectTapGestures { offset -> selectNearest(offset.x) }
        }
        .pointerInput(points, range) {
          detectHorizontalDragGestures(
            onDragStart = { offset -> selectNearest(offset.x) }
          ) { change, _ ->
            selectNearest(change.position.x)
          }
        }
    ) {
      val plotLeft = ChartAxisLabelWidth.toPx()
      val plotRight = (size.width - ChartRightPadding.toPx()).coerceAtLeast(plotLeft + 1f)
      val plotTop = ChartTopPadding.toPx()
      val plotBottom = (size.height - ChartBottomPadding.toPx()).coerceAtLeast(plotTop + 1f)
      val plotWidth = plotRight - plotLeft
      val plotHeight = plotBottom - plotTop

      fun xFor(offset: Int): Float =
        plotLeft + plotWidth * fractionFor(offset)

      fun yFor(value: Int): Float =
        (plotBottom - ((value - ChartMinPressure) / (ChartMaxPressure - ChartMinPressure)) * plotHeight)
          .coerceIn(plotTop, plotBottom)

      ChartGridValues.forEach { value ->
        val y = yFor(value)
        drawLine(
          color = gridColor,
          start = Offset(plotLeft, y),
          end = Offset(plotRight, y),
          strokeWidth = 1.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        )
        drawIntoCanvas { canvas ->
          canvas.nativeCanvas.drawText(
            value.toString(),
            plotLeft - 4.dp.toPx(),
            y + yLabelPaint.textSize / 3f,
            yLabelPaint
          )
        }
      }

      if (points.size > 1) {
        drawSeriesPath(points, sbpColor, false, ::xFor, ::yFor, stroke = 2.6f) { it.systolic }
        drawSeriesPath(points, dbpColor, true, ::xFor, ::yFor, stroke = 2.4f) { it.diastolic }
      }

      points.forEach { point ->
        drawSbpMarker(
          center = Offset(xFor(point.dayOffset), yFor(point.systolic)),
          color = sbpColor,
          ringColor = cardColor
        )
        drawDbpMarker(
          center = Offset(xFor(point.dayOffset), yFor(point.diastolic)),
          color = dbpColor,
          ringColor = cardColor
        )
      }

      selected?.let { point ->
        drawCircle(
          color = sbpColor.copy(alpha = 0.22f),
          radius = 8.dp.toPx(),
          center = Offset(xFor(point.dayOffset), yFor(point.systolic))
        )
        drawCircle(
          color = dbpColor.copy(alpha = 0.22f),
          radius = 8.dp.toPx(),
          center = Offset(xFor(point.dayOffset), yFor(point.diastolic))
        )
      }

      val labelPoints = when {
        points.isEmpty() -> emptyList()
        range == BpTrendRange.SEVEN_DAYS -> points
        points.size <= 5 -> points
        else -> {
          val lastIndex = points.lastIndex
          (0..4)
            .map { step -> points[(step * lastIndex / 4f).roundToInt()] }
            .distinctBy { it.dayOffset }
        }
      }
      labelPoints.forEach { point ->
        val label = axisDateFormatter.format(Date(point.dayStartMillis))
        val halfText = xLabelPaint.measureText(label) / 2f
        val labelX = xFor(point.dayOffset).coerceIn(
          halfText + 1.dp.toPx(),
          size.width - halfText - 1.dp.toPx()
        )
        drawIntoCanvas { canvas ->
          canvas.nativeCanvas.drawText(
            label,
            labelX,
            size.height - 4.dp.toPx(),
            xLabelPaint
          )
        }
      }
    }

    if (selected != null) {
      val fraction = fractionFor(selected.dayOffset)
      val rawX = with(density) { ChartAxisLabelWidth.toPx() } +
        with(density) { plotWidthDp.toPx() } * fraction
      val x = with(density) {
        (rawX - tooltipWidth.toPx() / 2f)
          .coerceIn(0f, (maxWidth - tooltipWidth).toPx())
          .toDp()
      }
      Surface(
        modifier = Modifier
          .offset(x = x, y = 2.dp)
          .width(tooltipWidth)
          .zIndex(1f),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp
      ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
          Text(
            text = dateFormatter.format(Date(selected.dayStartMillis)),
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
          )
          Text(
            text = stringResource(
              R.string.health_trends_tooltip,
              selected.systolic,
              selected.diastolic
            ),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

private fun DrawScope.drawSeriesPath(
  points: List<BpDayPoint>,
  color: Color,
  dashed: Boolean,
  xFor: (Int) -> Float,
  yFor: (Int) -> Float,
  stroke: Float = 2.5f,
  value: (BpDayPoint) -> Int
) {
  val path = Path()
  points.forEachIndexed { index, point ->
    val x = xFor(point.dayOffset)
    val y = yFor(value(point))
    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  drawPath(
    path = path,
    color = color,
    style = Stroke(
      width = stroke.dp.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
      pathEffect = if (dashed) {
        PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
      } else {
        null
      }
    )
  )
}

private fun DrawScope.drawSbpMarker(center: Offset, color: Color, ringColor: Color) {
  drawCircle(color = ringColor, radius = 4.dp.toPx(), center = center)
  drawCircle(color = color, radius = 2.dp.toPx(), center = center)
}

private fun DrawScope.drawDbpMarker(center: Offset, color: Color, ringColor: Color) {
  val outer = 8.dp.toPx()
  val inner = 4.dp.toPx()
  drawRect(
    color = ringColor,
    topLeft = Offset(center.x - outer / 2f, center.y - outer / 2f),
    size = Size(outer, outer)
  )
  drawRect(
    color = color,
    topLeft = Offset(center.x - inner / 2f, center.y - inner / 2f),
    size = Size(inner, inner)
  )
}

@Composable
private fun SummaryRow(state: BpTrendState) {
  val isDark = LocalAppThemeIsDark.current
  val latestSys = state.latestSystolic
  val latestDia = state.latestDiastolic
  val averageSys = state.averageSystolic
  val averageDia = state.averageDiastolic
  val hasData = latestSys != null && latestDia != null && averageSys != null && averageDia != null
  val latest = if (hasData) "$latestSys/$latestDia" else "--/--"
  val average = if (hasData) "$averageSys/$averageDia" else "--/--"
  val tileColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.62f)
  val valueColor = MaterialTheme.colorScheme.onSurface

  Row(
    modifier = Modifier.fillMaxWidth().height(44.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    SummaryTile(
      label = stringResource(R.string.health_trends_latest),
      value = latest,
      tileColor = tileColor,
      valueColor = valueColor,
      modifier = Modifier.weight(1f)
    )
    SummaryTile(
      label = stringResource(R.string.health_trends_average),
      value = average,
      tileColor = tileColor,
      valueColor = valueColor,
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
private fun SummaryTile(
  label: String,
  value: String,
  tileColor: Color,
  valueColor: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier.fillMaxHeight(),
    shape = RoundedCornerShape(12.dp),
    color = tileColor
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = label,
        fontSize = 9.5.sp,
        lineHeight = 12.sp,
        color = valueColor.copy(alpha = 0.65f),
        maxLines = 1
      )
      Text(
        text = value,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 17.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        maxLines = 1
      )
    }
  }
}


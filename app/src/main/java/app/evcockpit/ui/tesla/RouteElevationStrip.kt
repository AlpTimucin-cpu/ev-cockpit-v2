package app.evcockpit.ui.tesla

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.evcockpit.navigation.NavigationRoute
import app.evcockpit.planner.route.RouteDistance
import kotlin.math.roundToInt

@Composable
internal fun RouteElevationStrip(route: NavigationRoute, remainingMeters: Double?) {
    val heights = route.elevationsMeters
    if (heights == null || heights.size < 2 || heights.size != route.geometry.size) return
    val distance = remember(route) {
        val values = DoubleArray(heights.size)
        for (i in 1 until values.size) {
            values[i] = values[i - 1] + RouteDistance.haversine(route.geometry[i - 1], route.geometry[i])
        }
        values
    }
    if (distance.last() <= 0) return
    val bounds = remember(heights) {
        if (heights.all { it.isFinite() }) heights.min() to heights.max() else null
    } ?: return
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Text("Rota rakımı  ·  ${bounds.first.roundToInt()} – ${bounds.second.roundToInt()} m",
            style = MaterialTheme.typography.labelMedium, color = TeslaTokens.secondaryText)
        Canvas(Modifier.fillMaxWidth().height(36.dp)) {
            val plot = Path()
            heights.forEachIndexed { i, meters ->
                val x = (distance[i] / distance.last() * size.width).toFloat()
                val y = if (bounds.first == bounds.second) size.height / 2 else
                    (size.height - 2 - (meters - bounds.first) / (bounds.second - bounds.first) * (size.height - 4)).toFloat()
                if (i == 0) plot.moveTo(x, y) else plot.lineTo(x, y)
            }
            drawPath(plot, TeslaTokens.estimate, style = Stroke(width = 2.dp.toPx()))
            if (remainingMeters != null && route.distanceMeters > 0) {
                val x = ((1 - remainingMeters / route.distanceMeters).coerceIn(0.0, 1.0) * size.width).toFloat()
                drawLine(TeslaTokens.text, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            }
        }
    }
}

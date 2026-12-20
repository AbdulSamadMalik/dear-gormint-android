package com.deargormint.android.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.deargormint.android.model.ImpactSeverity
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.tan

data class MapCoordinate(val latitude: Double, val longitude: Double)

data class MapMarker(
    val coordinate: MapCoordinate,
    val severity: ImpactSeverity,
)

private const val TILE_SIZE = 256

// OpenStreetMap tiles are always light, so the map overlays keep their own
// fixed palette instead of following the app theme.
private val MapSurface = Color(0xFFFFFEFA)
private val MapInk = Color(0xFF202124)
private val MapMuted = Color(0xFF565B66)

private data class TileKey(val zoom: Int, val x: Int, val y: Int)

private data class TilePlacement(
    val key: TileKey,
    val left: Int,
    val top: Int,
)

private data class MapViewport(
    val zoom: Int,
    val centerWorldX: Double,
    val centerWorldY: Double,
) {
    fun topLeft(widthPx: Int, heightPx: Int): Pair<Double, Double> =
        (centerWorldX - widthPx / 2.0) to (centerWorldY - heightPx / 2.0)

    fun placements(widthPx: Int, heightPx: Int): List<TilePlacement> {
        val (topLeftX, topLeftY) = topLeft(widthPx, heightPx)
        val tileCount = 1 shl zoom
        val startX = floor(topLeftX / TILE_SIZE).toInt()
        val endX = floor((topLeftX + widthPx - 1) / TILE_SIZE).toInt()
        val startY = floor(topLeftY / TILE_SIZE).toInt().coerceIn(0, tileCount - 1)
        val endY = floor((topLeftY + heightPx - 1) / TILE_SIZE).toInt().coerceIn(0, tileCount - 1)

        val placements = mutableListOf<TilePlacement>()
        for (y in startY..endY) {
            for (x in startX..endX) {
                val wrappedX = ((x % tileCount) + tileCount) % tileCount
                placements += TilePlacement(
                    key = TileKey(zoom, wrappedX, y),
                    left = (x * TILE_SIZE - topLeftX).toInt(),
                    top = (y * TILE_SIZE - topLeftY).toInt(),
                )
            }
        }
        return placements
    }
}

private object OsmTileCache {
    val cache = object : LruCache<TileKey, ImageBitmap>(64) {}
}

@Composable
fun OsmRouteMap(
    route: List<MapCoordinate>,
    markers: List<MapMarker>,
    modifier: Modifier = Modifier,
) {
    val allCoordinates = route + markers.map { it.coordinate }
    if (allCoordinates.isEmpty()) return

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(ReceiptPaper),
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.roundToPx() }
        val heightPx = with(density) { maxHeight.roundToPx() }
        val viewport = remember(allCoordinates, widthPx, heightPx) {
            calculateViewport(allCoordinates, widthPx, heightPx)
        }
        val placements = remember(viewport, widthPx, heightPx) {
            viewport.placements(widthPx, heightPx)
        }
        var tiles by remember(viewport) { mutableStateOf<Map<TileKey, ImageBitmap>>(emptyMap()) }

        LaunchedEffect(placements) {
            val loaded = withContext(Dispatchers.IO) {
                placements
                    .map { it.key }
                    .distinct()
                    .mapNotNull { key ->
                        loadTile(key)?.let { key to it }
                    }
                    .toMap()
            }
            if (loaded.isNotEmpty()) {
                tiles = tiles + loaded
            }
        }

        val markerTints = markers.map { it.severity.tint }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(MapSurface)
            drawTilePlaceholders(placements)

            val (topLeftX, topLeftY) = viewport.topLeft(widthPx, heightPx)
            fun project(coordinate: MapCoordinate): Offset {
                val worldX = longitudeToWorldX(coordinate.longitude, viewport.zoom)
                val worldY = latitudeToWorldY(coordinate.latitude, viewport.zoom)
                return Offset((worldX - topLeftX).toFloat(), (worldY - topLeftY).toFloat())
            }

            placements.forEach { placement ->
                val tile = tiles[placement.key] ?: return@forEach
                drawImage(
                    image = tile,
                    dstOffset = IntOffset(placement.left, placement.top),
                    dstSize = IntSize(TILE_SIZE, TILE_SIZE),
                )
            }

            if (route.size >= 2) {
                val path = Path().apply {
                    val first = project(route.first())
                    moveTo(first.x, first.y)
                    route.drop(1).forEach {
                        val point = project(it)
                        lineTo(point.x, point.y)
                    }
                }
                drawPath(
                    path = path,
                    color = MapInk,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            markers.forEachIndexed { index, marker ->
                val center = project(marker.coordinate)
                drawCircle(Color.White, radius = 8.dp.toPx(), center = center)
                drawCircle(markerTints[index], radius = 6.dp.toPx(), center = center)
            }

            route.firstOrNull()?.let { startCoordinate ->
                val start = project(startCoordinate)
                drawCircle(MapSurface, radius = 7.dp.toPx(), center = start)
                drawCircle(MapInk, radius = 4.dp.toPx(), center = start)
            }
        }

        Text(
            text = "© OpenStreetMap contributors",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .background(MapSurface.copy(alpha = 0.86f))
                .padding(horizontal = 4.dp, vertical = 2.dp),
            style = DearType.caption2,
            color = MapMuted,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTilePlaceholders(
    placements: List<TilePlacement>,
) {
    placements.forEach { placement ->
        drawRect(
            color = Color(0xFFE9EBEE),
            topLeft = Offset(placement.left.toFloat(), placement.top.toFloat()),
            size = Size(TILE_SIZE.toFloat(), TILE_SIZE.toFloat()),
        )
    }
}

private fun calculateViewport(
    coordinates: List<MapCoordinate>,
    widthPx: Int,
    heightPx: Int,
): MapViewport {
    if (coordinates.size == 1) {
        val point = coordinates.first()
        return MapViewport(
            zoom = 15,
            centerWorldX = longitudeToWorldX(point.longitude, 15),
            centerWorldY = latitudeToWorldY(point.latitude, 15),
        )
    }

    for (zoom in 18 downTo 3) {
        val xs = coordinates.map { longitudeToWorldX(it.longitude, zoom) }
        val ys = coordinates.map { latitudeToWorldY(it.latitude, zoom) }
        val spanX = xs.max() - xs.min()
        val spanY = ys.max() - ys.min()
        if (spanX <= widthPx * 0.82 && spanY <= heightPx * 0.82) {
            return MapViewport(
                zoom = zoom,
                centerWorldX = (xs.min() + xs.max()) / 2,
                centerWorldY = (ys.min() + ys.max()) / 2,
            )
        }
    }

    val xs = coordinates.map { longitudeToWorldX(it.longitude, 3) }
    val ys = coordinates.map { latitudeToWorldY(it.latitude, 3) }
    return MapViewport(3, (xs.min() + xs.max()) / 2, (ys.min() + ys.max()) / 2)
}

private fun longitudeToWorldX(longitude: Double, zoom: Int): Double {
    val tileCount = 1 shl zoom
    return (longitude + 180.0) / 360.0 * tileCount * TILE_SIZE
}

private fun latitudeToWorldY(latitude: Double, zoom: Int): Double {
    val clamped = latitude.coerceIn(-85.05112878, 85.05112878)
    val radians = Math.toRadians(clamped)
    val tileCount = (1 shl zoom).toDouble()
    val y = (1.0 - ln(tan(radians) + 1.0 / cos(radians)) / PI) / 2.0
    return y * tileCount * TILE_SIZE
}

private fun loadTile(key: TileKey): ImageBitmap? {
    OsmTileCache.cache.get(key)?.let { return it }
    var connection: HttpURLConnection? = null
    return try {
        connection = URL("https://tile.openstreetmap.org/${key.zoom}/${key.x}/${key.y}.png")
            .openConnection() as HttpURLConnection
        connection.setRequestProperty(
            "User-Agent",
            "DearGormint-Android/1.0 (com.deargormint.android)",
        )
        connection.connectTimeout = 5_000
        connection.readTimeout = 5_000
        val bitmap = connection.inputStream.use { BitmapFactory.decodeStream(it) }
        bitmap?.asImageBitmap()?.also { OsmTileCache.cache.put(key, it) }
    } catch (_: Exception) {
        null
    } finally {
        connection?.disconnect()
    }
}

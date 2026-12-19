package com.mansibit.hafezi.ui.qibla

import com.mansibit.hafezi.util.tr

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mansibit.hafezi.ui.common.GoldCard
import com.mansibit.hafezi.ui.common.ScreenScaffold
import com.mansibit.hafezi.util.toBn
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon

private const val KAABA_LAT = 21.422487
private const val KAABA_LON = 39.826206
private const val EARTH_RADIUS_KM = 6371.0

/** Initial bearing from (lat, lon) to the Kaaba, in degrees clockwise from true north. */
fun qiblaBearing(lat: Double, lon: Double): Double {
    val phi1 = Math.toRadians(lat)
    val phi2 = Math.toRadians(KAABA_LAT)
    val dLambda = Math.toRadians(KAABA_LON - lon)
    val y = sin(dLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}

/** Great-circle distance to the Kaaba in kilometres (haversine). */
fun distanceToKaabaKm(lat: Double, lon: Double): Double {
    val phi1 = Math.toRadians(lat)
    val phi2 = Math.toRadians(KAABA_LAT)
    val dPhi = Math.toRadians(KAABA_LAT - lat)
    val dLambda = Math.toRadians(KAABA_LON - lon)
    val a = sin(dPhi / 2).pow(2) + cos(phi1) * cos(phi2) * sin(dLambda / 2).pow(2)
    return 2 * EARTH_RADIUS_KM * asin(sqrt(a))
}

@Composable
fun QiblaScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var hasPermission by remember { mutableStateOf(hasLocationPermission(ctx)) }
    var location by remember { mutableStateOf<Location?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var azimuth by remember { mutableFloatStateOf(0f) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result.values.any { it }
    }

    LaunchedEffect(hasPermission, refreshTick) {
        if (hasPermission) location = lastKnownLocation(ctx)
    }

    // Device heading from the rotation-vector sensor (fused gyro + accelerometer + magnetometer).
    DisposableEffect(Unit) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val rotation = FloatArray(9)
        val orientation = FloatArray(3)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotation, event.values)
                SensorManager.getOrientation(rotation, orientation)
                val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                azimuth = (deg + 360f) % 360f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }

    val loc = location
    val qibla = loc?.let { qiblaBearing(it.latitude, it.longitude) }
    val distance = loc?.let { distanceToKaabaKm(it.latitude, it.longitude) }

    ScreenScaffold(title = tr("কিবলা কম্পাস"), subtitle = tr("কাবা শরীফের সঠিক দিক ও কোণ"), onBack = onBack) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!hasPermission) {
                GoldCard {
                    Text(tr("সঠিক কিবলা দিক পেতে লোকেশন অনুমতি প্রয়োজন"), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("অনুমতি দিন"), fontWeight = FontWeight.Bold)
                    }
                }
            } else if (loc == null) {
                GoldCard {
                    Text(tr("বর্তমান অবস্থান পাওয়া যায়নি। GPS চালু করে রিফ্রেশ করুন।"), color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { refreshTick++ }) { Text(tr("আবার চেষ্টা করুন")) }
                }
            } else {
                GoldCard {
                    Text(tr("বর্তমান অবস্থান"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "%.4f°, %.4f°".format(loc.latitude, loc.longitude),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            if (qibla != null) {
                CompassDial(azimuth = azimuth, qiblaDegrees = qibla.toFloat())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Stat(tr("বর্তমান কোণ"), "${azimuth.toInt().toBn()}°", Modifier.weight(1f))
                    Stat(tr("কিবলা কোণ"), "${qibla.toInt().toBn()}°", Modifier.weight(1f))
                    Stat(tr("কাবার দূরত্ব"), "${(distance ?: 0.0).toInt().toBn()} কিমি", Modifier.weight(1f))
                }
            }

            GoldCard {
                Text(tr("সঠিক দিক নির্ণয়ের নির্দেশিকা"), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(tr("১. ফোনটি সমতল জায়গায় রাখুন।"), fontSize = 13.sp)
                Text(tr("২. ক্যালিব্রেশনের জন্য ফোনটি ৮-আকৃতিতে ঘোরান।"), fontSize = 13.sp)
                Text(tr("৩. সোনালী কাবা চিহ্নটি কাবার দিক নির্দেশ করবে। উপরের লাল রেখা আপনার ফোনের মুখের দিক।"), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun CompassDial(azimuth: Float, qiblaDegrees: Float) {
    val primary = MaterialTheme.colorScheme.primary
    val gold = Color(0xFFD4AF37)
    val face = MaterialTheme.colorScheme.surfaceVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val kaabaColor = Color(0xFF1B1B1B)
    val pointerColor = Color(0xFFD64545)
    val labelArgb = primary.toArgb()
    val northArgb = pointerColor.toArgb()

    Box(
        modifier = Modifier.fillMaxWidth().height(320.dp).padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(296.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f - 8f
            val labelPaint = android.graphics.Paint().apply {
                color = labelArgb
                textSize = 30f
                textAlign = android.graphics.Paint.Align.CENTER
                isFakeBoldText = true
                isAntiAlias = true
            }
            val northPaint = android.graphics.Paint(labelPaint).apply { color = northArgb }

            // Soft face behind the dial.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(face.copy(alpha = 0.95f), face.copy(alpha = 0.35f)),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )

            // The dial turns opposite to the phone's heading, so the Qibla marker stays on the true bearing.
            rotate(degrees = -azimuth, pivot = c) {
                drawCircle(color = gold, radius = r, center = c, style = Stroke(width = 5f))
                drawCircle(color = gold.copy(alpha = 0.35f), radius = r - 16f, center = c, style = Stroke(width = 2f))
                for (i in 0 until 72) {
                    val angle = Math.toRadians((i * 5).toDouble())
                    val inner = if (i % 6 == 0) r - 28f else r - 14f
                    val start = Offset(c.x + inner * sin(angle).toFloat(), c.y - inner * cos(angle).toFloat())
                    val end = Offset(c.x + (r - 16f) * sin(angle).toFloat(), c.y - (r - 16f) * cos(angle).toFloat())
                    drawLine(
                        color = if (i % 6 == 0) gold else tickColor.copy(alpha = 0.6f),
                        start = start,
                        end = end,
                        strokeWidth = if (i % 6 == 0) 4f else 2f
                    )
                }
                // Cardinal labels; N is red.
                val labelRadius = r - 58f
                listOf("N" to 0.0, "E" to 90.0, "S" to 180.0, "W" to 270.0).forEach { (label, deg) ->
                    val rad = Math.toRadians(deg)
                    val x = c.x + labelRadius * sin(rad).toFloat()
                    val y = c.y - labelRadius * cos(rad).toFloat() + 11f
                    drawContext.canvas.nativeCanvas.drawText(label, x, y, if (label == "N") northPaint else labelPaint)
                }
                // Dashed guide from the centre to the Kaaba.
                val qRad = Math.toRadians(qiblaDegrees.toDouble())
                val dir = Offset(sin(qRad).toFloat(), -cos(qRad).toFloat())
                val markerR = r - 96f
                drawLine(
                    color = gold.copy(alpha = 0.7f),
                    start = c,
                    end = c + dir * (markerR - 24f),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
                // Kaaba marker.
                val marker = c + dir * markerR
                drawRoundRect(
                    color = kaabaColor,
                    topLeft = Offset(marker.x - 18f, marker.y - 18f),
                    size = androidx.compose.ui.geometry.Size(36f, 36f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
                )
                drawRoundRect(
                    color = gold,
                    topLeft = Offset(marker.x - 18f, marker.y - 18f),
                    size = androidx.compose.ui.geometry.Size(36f, 36f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f),
                    style = Stroke(width = 3f)
                )
            }
            // Fixed pointer at the top: the phone's current heading.
            val pointer = Path().apply {
                moveTo(c.x, c.y - r + 2f)
                lineTo(c.x - 13f, c.y - r + 32f)
                lineTo(c.x + 13f, c.y - r + 32f)
                close()
            }
            drawPath(pointer, pointerColor)
            drawCircle(color = primary, radius = 9f, center = c)
        }
        Text("🕋", fontSize = 34.sp)
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    GoldCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

private fun hasLocationPermission(ctx: Context): Boolean =
    ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
private fun lastKnownLocation(ctx: Context): Location? {
    if (!hasLocationPermission(ctx)) return null
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    return providers.mapNotNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }
        .maxByOrNull { it.time }
}

package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.Country
import com.example.data.model.FlagStyle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FlagCanvas(
    country: Country,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1.6f)
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .border(2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val colors = country.colorHexes.map { Color(android.graphics.Color.parseColor(it)) }

            when (country.flagStyle) {
                FlagStyle.HORIZONTAL_STRIPES -> {
                    val count = colors.size
                    val stripeH = h / count
                    for (i in 0 until count) {
                        drawRect(
                            color = colors[i],
                            topLeft = Offset(0f, i * stripeH),
                            size = Size(w, stripeH)
                        )
                    }
                }

                FlagStyle.VERTICAL_STRIPES -> {
                    val count = colors.size
                    val stripeW = w / count
                    for (i in 0 until count) {
                        drawRect(
                            color = colors[i],
                            topLeft = Offset(i * stripeW, 0f),
                            size = Size(stripeW, h)
                        )
                    }
                }

                FlagStyle.JAPAN_STYLE -> {
                    drawRect(color = colors[0]) // White background
                    drawCircle(
                        color = colors[1], // Red circle
                        radius = h * 0.28f,
                        center = center
                    )
                }

                FlagStyle.BRAZIL_STYLE -> {
                    // 1. Green background
                    drawRect(color = colors[0])
                    
                    // 2. Yellow rhombus
                    val yellowRhombusPath = Path().apply {
                        moveTo(w / 2f, 15f)
                        lineTo(w - 15f, h / 2f)
                        lineTo(w / 2f, h - 15f)
                        lineTo(15f, h / 2f)
                        close()
                    }
                    drawPath(yellowRhombusPath, color = colors[1])

                    // 3. Blue sphere
                    val circleCenter = Offset(w / 2f, h / 2f)
                    val circleRadius = h * 0.23f
                    drawCircle(
                        color = colors[2],
                        radius = circleRadius,
                        center = circleCenter
                    )

                    // 4. White arc band (Brazilian stars meridian)
                    val arcPath = Path().apply {
                        moveTo(circleCenter.x - circleRadius, circleCenter.y + 10f)
                        quadraticTo(
                            circleCenter.x, circleCenter.y - 10f,
                            circleCenter.x + circleRadius, circleCenter.y + 10f
                        )
                    }
                    drawPath(
                        arcPath,
                        color = colors[3],
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }

                FlagStyle.USA_STYLE -> {
                    // Red and white stripes (13)
                    val stripeH = h / 13f
                    for (i in 0 until 13) {
                        val color = if (i % 2 == 0) colors[1] else colors[2] // red / white alternate
                        drawRect(
                            color = color,
                            topLeft = Offset(0f, i * stripeH),
                            size = Size(w, stripeH)
                        )
                    }

                    // Blue canton
                    val cantonW = w * 0.45f
                    val cantonH = stripeH * 7f
                    drawRect(
                        color = colors[0], // Navy blue
                        topLeft = Offset.Zero,
                        size = Size(cantonW, cantonH)
                    )

                    // Representative white stars inside the canton
                    val starPath = Path()
                    val rows = 5
                    val cols = 6
                    val starOuterRadius = cantonH * 0.05f
                    val starInnerRadius = starOuterRadius * 0.4f

                    for (r in 1..rows) {
                        for (c in 1..cols) {
                            val cx = cantonW * (c.toFloat() / (cols + 1))
                            val cy = cantonH * (r.toFloat() / (rows + 1))
                            starPath.reset()
                            starPath.addStar(cx, cy, 5, starOuterRadius, starInnerRadius)
                            drawPath(starPath, color = Color.White)
                        }
                    }
                }

                FlagStyle.CANADA_STYLE -> {
                    // Canada uses vertical red/white stripes: 1:2:1 ratio
                    val leftBarW = w * 0.25f
                    val middleBarW = w * 0.5f

                    // Left red bar
                    drawRect(color = colors[0], topLeft = Offset.Zero, size = Size(leftBarW, h))
                    // Middle white bar
                    drawRect(color = colors[1], topLeft = Offset(leftBarW, 0f), size = Size(middleBarW, h))
                    // Right red bar
                    drawRect(color = colors[0], topLeft = Offset(leftBarW + middleBarW, 0f), size = Size(leftBarW, h))

                    // Draw a beautiful geometric maple leaf representation
                    val leafPath = Path().apply {
                        val cx = w / 2f
                        val cy = h / 2f
                        val scale = h * 0.35f
                        moveTo(cx, cy - scale) // top tip
                        lineTo(cx + scale * 0.15f, cy - scale * 0.6f)
                        lineTo(cx + scale * 0.35f, cy - scale * 0.65f) // mid upper
                        lineTo(cx + scale * 0.25f, cy - scale * 0.4f)
                        lineTo(cx + scale * 0.5f, cy - scale * 0.25f) // top right lobe
                        lineTo(cx + scale * 0.4f, cy - scale * 0.05f)
                        lineTo(cx + scale * 0.6f, cy + scale * 0.1f) // right lobe
                        lineTo(cx + scale * 0.25f, cy + scale * 0.2f)
                        lineTo(cx + scale * 0.3f, cy + scale * 0.4f) // bottom right side
                        lineTo(cx + scale * 0.1f, cy + scale * 0.3f)
                        lineTo(cx + scale * 0.05f, cy + scale * 0.6f) // stem upper-right
                        lineTo(cx - scale * 0.05f, cy + scale * 0.6f) // stem upper-left
                        lineTo(cx - scale * 0.1f, cy + scale * 0.3f)
                        lineTo(cx - scale * 0.3f, cy + scale * 0.4f) // bottom left side
                        lineTo(cx - scale * 0.25f, cy + scale * 0.2f)
                        lineTo(cx - scale * 0.6f, cy + scale * 0.1f) // left lobe
                        lineTo(cx - scale * 0.4f, cy - scale * 0.05f)
                        lineTo(cx - scale * 0.5f, cy - scale * 0.25f) // top left lobe
                        lineTo(cx - scale * 0.25f, cy - scale * 0.4f)
                        lineTo(cx - scale * 0.35f, cy - scale * 0.65f) // mid upper
                        lineTo(cx - scale * 0.15f, cy - scale * 0.6f)
                        close()
                    }
                    drawPath(leafPath, color = colors[0])

                    // Stem
                    drawRect(
                        color = colors[0],
                        topLeft = Offset(w/2f - (w * 0.015f), h/2f + h * 0.15f),
                        size = Size(w * 0.03f, h * 0.2f)
                    )
                }

                FlagStyle.CROSS_STYLE -> {
                    // Base canvas tint
                    drawRect(color = colors[0])

                    // Draw Nordic-style cross offset to the left
                    val crossThick = h * 0.18f
                    val xVal = w * 0.32f
                    val yVal = h * 0.5f

                    if (country.code == "GR") {
                        // Special processing for Greece standard: 9 blue-white horizontal stripes + a small blue canton containing cross
                        val stripeH = h / 9f
                        for (i in 0 until 9) {
                            val col = if (i % 2 == 0) colors[0] else colors[1]
                            drawRect(color = col, topLeft = Offset(0f, i * stripeH), size = Size(w, stripeH))
                        }
                        // Canton
                        val cantonW = stripeH * 5 // square-ish
                        val cantonH = stripeH * 5
                        drawRect(color = colors[0], topLeft = Offset.Zero, size = Size(cantonW, cantonH))
                        // White cross inside canton
                        val cThick = stripeH
                        drawRect(color = colors[1], topLeft = Offset(0f, cantonH/2f - cThick/2f), size = Size(cantonW, cThick))
                        drawRect(color = colors[1], topLeft = Offset(cantonW/2f - cThick/2f, 0f), size = Size(cThick, cantonH))
                    } else {
                        // Standard nordic cross (e.g., Sweden or customized cross country)
                        val accentColor = if (colors.size > 1) colors[1] else Color.Yellow
                        // Background is colors[0]
                        // Draw horizontal bar
                        drawRect(
                            color = accentColor,
                            topLeft = Offset(0f, yVal - crossThick / 2f),
                            size = Size(w, crossThick)
                        )
                        // Draw vertical bar (offset to left)
                        drawRect(
                            color = accentColor,
                            topLeft = Offset(xVal - crossThick / 2f, 0f),
                            size = Size(crossThick, h)
                        )
                    }
                }

                FlagStyle.UK_STYLE -> {
                    // Base blue background
                    drawRect(color = colors[0])

                    // Diagonal white lines (wider saltire backing)
                    val strokeW1 = h * 0.08f
                    drawLine(colors[1], Offset(0f, 0f), Offset(w, h), strokeWidth = strokeW1)
                    drawLine(colors[1], Offset(w, 0f), Offset(0f, h), strokeWidth = strokeW1)

                    // Diagonal red lines (narrower red saltires, offset slightly if possible but simple cross is high fidelity too)
                    val strokeR = h * 0.03f
                    drawLine(colors[2], Offset(0f, 0f), Offset(w, h), strokeWidth = strokeR)
                    drawLine(colors[2], Offset(w, 0f), Offset(0f, h), strokeWidth = strokeR)

                    // Thick horizontal and vertical white crosses
                    val crossWhiteW = h * 0.18f
                    drawRect(colors[1], Offset(0f, h/2 - crossWhiteW/2), Size(w, crossWhiteW))
                    drawRect(colors[1], Offset(w/2 - crossWhiteW/2, 0f), Size(crossWhiteW, h))

                    // Inner red horizontal and vertical cross
                    val crossRedW = h * 0.1f
                    drawRect(colors[2], Offset(0f, h/2 - crossRedW/2), Size(w, crossRedW))
                    drawRect(colors[2], Offset(w/2 - crossRedW/2, 0f), Size(crossRedW, h))

                    if (country.code == "AU") {
                        // Australia has Union Jack in the canton (1/4 of total flag) and 6 white stars
                        // To represent Australia clearly on Canvas:
                        // Draw standard blue canvas with canton containing UK flag, plus stars
                        drawRect(color = colors[0]) // Reset with blue canvas
                        // Draw small Union Jack in Top Left Canton (half width, half height)
                        val cW = w * 0.45f
                        val cH = h * 0.48f

                        // Inner canton UK flag
                        drawRect(colors[0], Offset.Zero, Size(cW, cH))
                        drawLine(colors[1], Offset(0f, 0f), Offset(cW, cH), strokeWidth = cH * 0.08f)
                        drawLine(colors[1], Offset(cW, 0f), Offset(0f, cH), strokeWidth = cH * 0.08f)
                        drawLine(colors[2], Offset(0f, 0f), Offset(cW, cH), strokeWidth = cH * 0.03f)
                        drawLine(colors[2], Offset(cW, 0f), Offset(0f, cH), strokeWidth = cH * 0.03f)

                        val crWhiteW = cH * 0.18f
                        drawRect(colors[1], Offset(0f, cH/2 - crWhiteW/2), Size(cW, crWhiteW))
                        drawRect(colors[1], Offset(cW/2 - crWhiteW/2, 0f), Size(crWhiteW, cH))

                        val crRedW = cH * 0.1f
                        drawRect(colors[2], Offset(0f, cH/2 - crRedW/2), Size(cW, crRedW))
                        drawRect(colors[2], Offset(cW/2 - crRedW/2, 0f), Size(crRedW, cH))

                        // Southern Cross stars (White) on the right side
                        val sStarPath = Path()
                        val starRad = h * 0.04f
                        val starIn = starRad * 0.4f

                        // Commonwealth Star (under canton) - large 7-point star
                        sStarPath.reset()
                        sStarPath.addStar(w * 0.22f, h * 0.75f, 7, h * 0.08f, h * 0.035f)
                        drawPath(sStarPath, color = Color.White)

                        // 5 stars of Southern Cross on the right
                        val starPoints = listOf(
                            Offset(w * 0.75f, h * 0.2f),  // Top star
                            Offset(w * 0.65f, h * 0.5f),  // Left star
                            Offset(w * 0.85f, h * 0.48f), // Right star
                            Offset(w * 0.75f, h * 0.8f),  // Bottom star
                            Offset(w * 0.8f, h * 0.6f)    // Tiny star
                        )

                        for (index in starPoints.indices) {
                            val p = starPoints[index]
                            val rad = if (index == 4) starRad * 0.5f else starRad
                            sStarPath.reset()
                            sStarPath.addStar(p.x, p.y, if (index == 4) 5 else 7, rad, rad * 0.4f)
                            drawPath(sStarPath, color = Color.White)
                        }
                    }
                }

                FlagStyle.DIAGONAL_STRIPES -> {
                    // e.g. Seychelles or Bhutan or Kiribati
                    if (country.code == "SC") {
                        // Seychelles: 5 radiating diagonals from bottom-left (0, h)
                        val origin = Offset(0f, h)
                        val path1 = Path().apply {
                            moveTo(origin.x, origin.y)
                            lineTo(0f, 0f)
                            lineTo(w * 0.33f, 0f)
                            close()
                        }
                        val path2 = Path().apply {
                            moveTo(origin.x, origin.y)
                            lineTo(w * 0.33f, 0f)
                            lineTo(w * 0.66f, 0f)
                            close()
                        }
                        val path3 = Path().apply {
                            moveTo(origin.x, origin.y)
                            lineTo(w * 0.66f, 0f)
                            lineTo(w, 0f)
                            lineTo(w, h * 0.33f)
                            close()
                        }
                        val path4 = Path().apply {
                            moveTo(origin.x, origin.y)
                            lineTo(w, h * 0.33f)
                            lineTo(w, h * 0.66f)
                            close()
                        }
                        val path5 = Path().apply {
                            moveTo(origin.x, origin.y)
                            lineTo(w, h * 0.66f)
                            lineTo(w, h)
                            close()
                        }

                        drawPath(path1, color = colors[0]) // Blue
                        drawPath(path2, color = colors[1]) // Yellow
                        drawPath(path3, color = colors[2]) // Red
                        drawPath(path4, color = colors[3]) // White
                        drawPath(path5, color = colors[4]) // Green
                    } else if (country.code == "BT") {
                        // Bhutan: Diagonal split yellow upper-left and orange lower-right
                        val bPath1 = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        val bPath2 = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w, 0f)
                            lineTo(w, h)
                            close()
                        }
                        drawPath(bPath2, color = colors[0]) // Yellow
                        drawPath(bPath1, color = colors[1]) // Orange/Red

                        // Draw a simple white dragon path in the center to represent Bhutan
                        val dragonPath = Path().apply {
                            val cx = w/2f
                            val cy = h/2f
                            val scale = h * 0.15f
                            moveTo(cx - scale * 1.5f, cy + scale)
                            quadraticTo(cx - scale, cy, cx, cy)
                            quadraticTo(cx + scale, cy + scale, cx + scale * 1.5f, cy - scale)
                            lineTo(cx + scale * 1.3f, cy - scale * 0.8f)
                            quadraticTo(cx, cy - scale * 0.4f, cx - scale, cy - scale * 0.2f)
                        }
                        drawPath(dragonPath, color = Color.White, style = Stroke(width = 6f))
                    } else if (country.code == "KI") {
                        // Kiribati: Red top half with gold bird and sun, bottom blue/white waves
                        drawRect(color = colors[0], topLeft = Offset.Zero, size = Size(w, h/2)) // Red
                        drawRect(color = colors[2], topLeft = Offset(0f, h/2), size = Size(w, h/2)) // Blue

                        // Wavy white lines
                        for (i in 0..2) {
                            val waveY = h/2f + (i * h * 0.15f)
                            val wPath = Path().apply {
                                moveTo(0f, waveY)
                                val segments = 8
                                for (j in 1..segments) {
                                    val currX = w * (j.toFloat() / segments)
                                    val prevX = w * ((j - 1).toFloat() / segments)
                                    val midX = (prevX + currX) / 2f
                                    val ctrlY = if (j % 2 == 0) waveY - 8f else waveY + 8f
                                    quadraticTo(ctrlY, ctrlY, currX, waveY)
                                }
                            }
                            drawPath(wPath, color = colors[1], style = Stroke(width = 4f))
                        }

                        // Gold sun rising in center of dividing line
                        drawCircle(
                            color = colors[3],
                            radius = h * 0.12f,
                            center = Offset(w / 2f, h / 2f)
                        )

                        // Gold stylized bird in the sky
                        val birdPath = Path().apply {
                            val cx = w / 2f
                            val cy = h * 0.22f
                            moveTo(cx, cy)
                            quadraticTo(cx - w*0.12f, cy - h*0.08f, cx - w*0.18f, cy - h*0.04f)
                            quadraticTo(cx - w*0.08f, cy + h*0.02f, cx, cy + h*0.04f)
                            quadraticTo(cx + w*0.08f, cy + h*0.02f, cx + w*0.18f, cy - h*0.04f)
                            quadraticTo(cx + w*0.12f, cy - h*0.08f, cx, cy)
                        }
                        drawPath(birdPath, color = colors[3])
                    }
                }

                FlagStyle.SOUTH_AFRICA_STYLE -> {
                    // South Africa or Vanuatu
                    if (country.code == "ZA") {
                        // South Africa flag components:
                        drawRect(color = colors[0], topLeft = Offset.Zero, size = Size(w, h/2)) // Red top
                        drawRect(color = colors[1], topLeft = Offset(0f, h/2), size = Size(w, h/2)) // Blue bottom

                        // Thick green Y-stripe with white/gold borders.
                        // For a clean Canvas vector:
                        val strokeY = h * 0.22f
                        // 1. White border underneath the green
                        val whitePath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.43f, h / 2f)
                            lineTo(0f, h)
                            lineTo(0f, h - strokeY * 0.4f)
                            lineTo(w * 0.22f, h / 2f)
                            lineTo(0f, strokeY * 0.4f)
                            close()
                        }
                        drawPath(whitePath, color = colors[3])
                        // White horizontal band in middle
                        drawRect(colors[3], Offset(0f, h/2f - strokeY*0.6f), Size(w, strokeY * 1.2f))

                        // Green chevron and green band
                        val greenPath = Path().apply {
                            moveTo(0f, 15f)
                            lineTo(w * 0.38f, h / 2f)
                            lineTo(0f, h - 15f)
                            lineTo(0f, h - strokeY * 0.8f)
                            lineTo(w * 0.25f, h / 2f)
                            lineTo(0f, strokeY * 0.8f)
                            close()
                        }
                        drawPath(greenPath, color = colors[2])
                        drawRect(colors[2], Offset(0f, h/2f - strokeY*0.4f), Size(w, strokeY * 0.8f))

                        // Golden chevron bordering black triangle
                        val goldPath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.3f, h / 2f)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(goldPath, color = colors[5])

                        // Black triangle on left
                        val blackPath = Path().apply {
                            moveTo(0f, strokeY * 0.4f)
                            lineTo(w * 0.22f, h / 2f)
                            lineTo(0f, h - strokeY * 0.4f)
                            close()
                        }
                        drawPath(blackPath, color = colors[4])
                    } else if (country.code == "VU") {
                        // Vanuatu: Green bottom, red top, black hoist triangle with golden border and y-stripe
                        drawRect(color = colors[0], topLeft = Offset.Zero, size = Size(w, h/2)) // Red
                        drawRect(color = colors[1], topLeft = Offset(0f, h/2), size = Size(w, h/2)) // Green

                        val yStripeThickness = h * 0.15f
                        // Golden border
                        val gPath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.45f, h/2f)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(gPath, color = colors[3])
                        drawRect(colors[3], Offset(0f, h/2 - yStripeThickness*0.7f), Size(w, yStripeThickness*1.4f))

                        // Black Y chevron and band
                        val bkPath = Path().apply {
                            moveTo(0f, 20f)
                            lineTo(w * 0.38f, h/2f)
                            lineTo(0f, h - 20f)
                            close()
                        }
                        drawPath(bkPath, color = colors[2])
                        drawRect(colors[2], Offset(0f, h/2 - yStripeThickness*0.5f), Size(w, yStripeThickness))

                        // Stylized gold emblem (tusks) inside black triangle
                        drawCircle(color = colors[3], radius = h * 0.08f, center = Offset(w * 0.14f, h / 2f), style = Stroke(width = 4f))
                    }
                }

                FlagStyle.COMPLEX_STAR -> {
                    // e.g. Croatia, Slovakia, India, Suriname, Dominica
                    if (country.code == "IN") {
                        // India: Orange, white, green horizontal stripes. Central Ashoka Chakra circle.
                        val stripeH = h / 3f
                        drawRect(color = colors[0], topLeft = Offset(0f, 0f), size = Size(w, stripeH))
                        drawRect(color = colors[1], topLeft = Offset(0f, stripeH), size = Size(w, stripeH))
                        drawRect(color = colors[2], topLeft = Offset(0f, stripeH * 2f), size = Size(w, stripeH))

                        // Saffron circle border and spoke rays
                        val radius = stripeH * 0.45f
                        val centerPt = Offset(w / 2f, h / 2f)
                        drawCircle(color = colors[3], radius = radius, center = centerPt, style = Stroke(width = 4f))
                        // Draw 24 rays
                        for (i in 0 until 24) {
                            val angle = (i * 360f / 24f) * (Math.PI / 180f).toFloat()
                            val destX = centerPt.x + cos(angle) * radius
                            val destY = centerPt.y + sin(angle) * radius
                            drawLine(color = colors[3], start = centerPt, end = Offset(destX, destY), strokeWidth = 2f)
                        }
                    } else if (country.code == "SR") {
                        // Suriname: Green, white, red, white, green horizontal stripes. Golden central star.
                        val stripeG = h * 0.2f
                        val stripeW = h * 0.1f
                        val stripeR = h * 0.4f
                        
                        drawRect(color = colors[0], topLeft = Offset(0f, 0f), size = Size(w, stripeG))
                        drawRect(color = colors[1], topLeft = Offset(0f, stripeG), size = Size(w, stripeW))
                        drawRect(color = colors[2], topLeft = Offset(0f, stripeG + stripeW), size = Size(w, stripeR))
                        drawRect(color = colors[1], topLeft = Offset(0f, stripeG + stripeW + stripeR), size = Size(w, stripeW))
                        drawRect(color = colors[0], topLeft = Offset(0f, stripeG + stripeW * 2f + stripeR), size = Size(w, stripeG))

                        // Centered Golden Star
                        val starPath = Path()
                        val starRad = stripeR * 0.4f
                        starPath.addStar(w / 2f, h / 2f, 5, starRad, starRad * 0.4f)
                        drawPath(starPath, color = colors[3])
                    } else if (country.code == "SK") {
                        // Slovakia: white, blue, red. Arms shield on hoist.
                        val stripeH = h / 3f
                        drawRect(color = colors[0], topLeft = Offset(0f, 0f), size = Size(w, stripeH))
                        drawRect(color = colors[1], topLeft = Offset(0f, stripeH), size = Size(w, stripeH))
                        drawRect(color = colors[2], topLeft = Offset(0f, stripeH * 2), size = Size(w, stripeH))

                        // Coat of arms (Shield, double cross) on left side
                        val shieldY = h / 2f
                        val shieldX = w * 0.28f
                        val sW = h * 0.25f
                        val sH = h * 0.32f

                        // Simple representation of Slovak Crest
                        val crestPath = Path().apply {
                            moveTo(shieldX - sW/2, shieldY - sH/2)
                            lineTo(shieldX + sW/2, shieldY - sH/2)
                            lineTo(shieldX + sW/2, shieldY + sH/4)
                            quadraticTo(shieldX, shieldY + sH/2 + 10f, shieldX - sW/2, shieldY + sH/4)
                            close()
                        }
                        drawPath(crestPath, color = colors[2]) // Red shield body
                        drawPath(crestPath, color = Color.White, style = Stroke(width = 3f)) // White outline

                        // Double white cross
                        val crossX = shieldX
                        val crossY = shieldY - 5f
                        drawRect(Color.White, Offset(crossX - 3f, crossY - sH/3), Size(6f, sH * 0.6f))
                        // upper crossbar
                        drawRect(Color.White, Offset(crossX - sW/3, crossY - sH/4), Size(sW * 0.6f, 4f))
                        // lower crossbar
                        drawRect(Color.White, Offset(crossX - sW/4, crossY - sH/10), Size(sW * 0.5f, 4f))

                        // Blue triple mount peaks
                        val pPath = Path().apply {
                            moveTo(shieldX - sW/3, shieldY + sH/4)
                            quadraticTo(shieldX - sW/6, shieldY, shieldX, shieldY + sH/8)
                            quadraticTo(shieldX + sW/6, shieldY, shieldX + sW/3, shieldY + sH/4)
                            close()
                        }
                        drawPath(pPath, color = colors[1])
                    } else if (country.code == "HR") {
                        // Croatia: red, white, blue. Red-white chequered crest shield.
                        val stripeH = h / 3f
                        drawRect(color = colors[0], topLeft = Offset(0f, 0f), size = Size(w, stripeH))
                        drawRect(color = colors[1], topLeft = Offset(0f, stripeH), size = Size(w, stripeH))
                        drawRect(color = colors[2], topLeft = Offset(0f, stripeH * 2), size = Size(w, stripeH))

                        // Chequered shield in the center
                        val sX = w / 2f
                        val sY = h / 2f - 10f
                        val sW = h * 0.22f
                        val sH = h * 0.25f

                        // Crest backing
                        val crestB = Path().apply {
                            moveTo(sX - sW/2, sY - sH/2)
                            lineTo(sX + sW/2, sY - sH/2)
                            lineTo(sX + sW/2, sY + sH/4)
                            quadraticTo(sX, sY + sH/2, sX - sW/2, sY + sH/4)
                            close()
                        }
                        drawPath(crestB, color = Color.White)

                        // 3x3 chequers alternating red/white inside crest
                        val sqSize = sW / 5f
                        for (r in 0 until 5) {
                            for (c in 0 until 5) {
                                val cX = sX - sW/2 + c * sqSize
                                val cY = sY - sH/2 + r * sqSize
                                val col = if ((r + c) % 2 == 0) colors[0] else Color.White
                                drawRect(color = col, topLeft = Offset(cX, cY), size = Size(sqSize, sqSize))
                            }
                        }
                    } else if (country.code == "DM") {
                        // Dominica: Green field, cross of yellow/black/white stripes, centered red disk with bird/stars
                        drawRect(color = colors[0]) // Green

                        // Cross stripes
                        val bandW = h * 0.08f
                        drawRect(colors[1], Offset(0f, h/2 - bandW*1.5f), Size(w, bandW))
                        drawRect(colors[2], Offset(0f, h/2 - bandW*0.5f), Size(w, bandW))
                        drawRect(colors[3], Offset(0f, h/2 + bandW*0.5f), Size(w, bandW))

                        drawRect(colors[1], Offset(w/2 - bandW*1.5f, 0f), Size(bandW, h))
                        drawRect(colors[2], Offset(w/2 - bandW*0.5f, 0f), Size(bandW, h))
                        drawRect(colors[3], Offset(w/2 + bandW*0.5f, 0f), Size(bandW, h))

                        // Central red circle
                        val cRadius = h * 0.22f
                        drawCircle(color = colors[4], radius = cRadius, center = center)

                        // Sisserou parrot and purple ring representational shapes in center
                        drawCircle(color = colors[5], radius = cRadius * 0.5f, center = center) // Purple inner
                        // 10 green stars around the disk
                        for (i in 0 until 10) {
                            val angle = (i * 36f) * (Math.PI / 180f).toFloat()
                            val sX = center.x + cos(angle) * (cRadius * 0.75f)
                            val sY = center.y + sin(angle) * (cRadius * 0.75f)
                            val sPath = Path().apply { addStar(sX, sY, 5, 8f, 3f) }
                            drawPath(sPath, color = colors[0])
                        }
                    } else if (country.code == "TV") {
                        // Tuvalu: Light blue with Union jack and 9 gold stars
                        drawRect(color = colors[0]) // Light blue

                        // Union Jack in canton (1/4 of size)
                        val cW = w * 0.45f
                        val cH = h * 0.45f
                        drawRect(Color(android.graphics.Color.parseColor("#00247D")), Offset.Zero, Size(cW, cH))
                        drawLine(colors[1], Offset(0f, 0f), Offset(cW, cH), strokeWidth = cH * 0.08f)
                        drawLine(colors[1], Offset(cW, 0f), Offset(0f, cH), strokeWidth = cH * 0.08f)
                        drawLine(colors[2], Offset(0f, 0f), Offset(cW, cH), strokeWidth = cH * 0.03f)
                        drawLine(colors[2], Offset(cW, 0f), Offset(0f, cH), strokeWidth = cH * 0.03f)

                        val crWhiteW = cH * 0.18f
                        drawRect(colors[1], Offset(0f, cH/2 - crWhiteW/2), Size(cW, crWhiteW))
                        drawRect(colors[1], Offset(cW/2 - crWhiteW/2, 0f), Size(crWhiteW, cH))

                        val crRedW = cH * 0.1f
                        drawRect(colors[2], Offset(0f, cH/2 - crRedW/2), Size(cW, crRedW))
                        drawRect(colors[2], Offset(cW/2 - crRedW/2, 0f), Size(crRedW, cH))

                        // 9 Gold stars representing islands scattered on fly side
                        val starCoords = listOf(
                            Offset(w * 0.62f, h * 0.75f),
                            Offset(w * 0.68f, h * 0.62f),
                            Offset(w * 0.72f, h * 0.85f),
                            Offset(w * 0.76f, h * 0.45f),
                            Offset(w * 0.82f, h * 0.3f),
                            Offset(w * 0.86f, h * 0.65f),
                            Offset(w * 0.9f, h * 0.5f),
                            Offset(w * 0.92f, h * 0.82f),
                            Offset(w * 0.94f, h * 0.22f)
                        )
                        val sPath = Path()
                        for (p in starCoords) {
                            sPath.reset()
                            sPath.addStar(p.x, p.y, 5, 8f, 3f)
                            drawPath(sPath, color = colors[3])
                        }
                    } else if (country.code == "KM") {
                        // Comoros: Yellow, White, Red, Blue horizontal. Green hoist triangle with crescent & 4 stars.
                        val stripeH = h / 4f
                        drawRect(color = colors[0], topLeft = Offset(0f, 0f), size = Size(w, stripeH))
                        drawRect(color = colors[1], topLeft = Offset(0f, stripeH), size = Size(w, stripeH))
                        drawRect(color = colors[2], topLeft = Offset(0f, stripeH * 2), size = Size(w, stripeH))
                        drawRect(color = colors[3], topLeft = Offset(0f, stripeH * 3), size = Size(w, stripeH))

                        // Green triangle at left
                        val greenPath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.42f, h / 2f)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(greenPath, color = colors[4])

                        // White crescent and four stars
                        val cX = w * 0.15f
                        val cY = h / 2f
                        drawCircle(color = Color.White, radius = h * 0.1f, center = Offset(cX, cY))
                        drawCircle(color = colors[4], radius = h * 0.08f, center = Offset(cX + h*0.03f, cY))

                        // 4 stars stacked vertically
                        val sPath = Path()
                        for (i in 0 until 4) {
                            val sY = cY - h*0.1f + (i * h * 0.06f)
                            sPath.reset()
                            sPath.addStar(cX + h*0.05f, sY, 5, 6f, 2.5f)
                            drawPath(sPath, color = Color.White)
                        }
                    }
                }
            }

            // Wave overlay gradient to enhance fabric textures
            val wavyGradient = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.12f),
                    Color.Black.copy(alpha = 0.15f),
                    Color.White.copy(alpha = 0.12f),
                    Color.Black.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.12f)
                ),
                start = Offset.Zero,
                end = Offset(w, h * 0.5f)
            )
            drawRect(
                brush = wavyGradient,
                topLeft = Offset.Zero,
                size = Size(w, h),
                blendMode = BlendMode.Overlay
            )
        }
    }
}

// Extension to construct stars on Compose Path
fun Path.addStar(
    cx: Float,
    cy: Float,
    spikes: Int,
    outerRadius: Float,
    innerRadius: Float
) {
    var rot = -Math.PI / 2
    val step = Math.PI / spikes
    moveTo(cx, cy - outerRadius)
    for (i in 0 until spikes) {
        val x = cx + cos(rot).toFloat() * outerRadius
        val y = cy + sin(rot).toFloat() * outerRadius
        lineTo(x, y)
        rot += step

        val x2 = cx + cos(rot).toFloat() * innerRadius
        val y2 = cy + sin(rot).toFloat() * innerRadius
        lineTo(x2, y2)
        rot += step
    }
    close()
}

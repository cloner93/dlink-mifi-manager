package ir.milad.dlinkmifi.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object ModemIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private val stroke = SolidColor(Color.Black)

    val Dashboard: ImageVector by lazy {
        icon("Dashboard") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 3f); lineTo(10f, 3f); lineTo(10f, 10f); lineTo(3f, 10f); close()
                moveTo(14f, 3f); lineTo(21f, 3f); lineTo(21f, 10f); lineTo(14f, 10f); close()
                moveTo(3f, 14f); lineTo(10f, 14f); lineTo(10f, 21f); lineTo(3f, 21f); close()
                moveTo(14f, 14f); lineTo(21f, 14f); lineTo(21f, 21f); lineTo(14f, 21f); close()
            }
        }
    }

    val Sms: ImageVector by lazy {
        icon("Sms") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 16f); lineTo(9f, 16f); lineTo(4f, 20f); close()
                moveTo(8f, 9f); lineTo(16f, 9f)
                moveTo(8f, 12.5f); lineTo(13f, 12.5f)
            }
        }
    }

    val Dialpad: ImageVector by lazy {
        icon("Dialpad") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 5f); lineTo(7.5f, 5f); moveTo(11.25f, 5f); lineTo(12.75f, 5f); moveTo(16.5f, 5f); lineTo(18f, 5f)
                moveTo(6f, 10f); lineTo(7.5f, 10f); moveTo(11.25f, 10f); lineTo(12.75f, 10f); moveTo(16.5f, 10f); lineTo(18f, 10f)
                moveTo(6f, 15f); lineTo(7.5f, 15f); moveTo(11.25f, 15f); lineTo(12.75f, 15f); moveTo(16.5f, 15f); lineTo(18f, 15f)
                moveTo(11.25f, 19.5f); lineTo(12.75f, 19.5f)
            }
        }
    }

    val Devices: ImageVector by lazy {
        icon("Devices") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 6f); lineTo(15f, 6f); lineTo(15f, 15f); lineTo(3f, 15f); close()
                moveTo(6f, 18.5f); lineTo(12f, 18.5f)
                moveTo(17f, 9f); lineTo(21f, 9f); lineTo(21f, 19f); lineTo(17f, 19f); close()
            }
        }
    }

    val Refresh: ImageVector by lazy {
        icon("Refresh") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, true, true, 17.6f, 6.3f)
                moveTo(20f, 4f); lineTo(20f, 8.5f); lineTo(15.5f, 8.5f)
            }
        }
    }

    val Battery: ImageVector by lazy {
        icon("Battery") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 7f); lineTo(18f, 7f); lineTo(18f, 17f); lineTo(3f, 17f); close()
                moveTo(20.5f, 10f); lineTo(20.5f, 14f)
                moveTo(6.5f, 10.5f); lineTo(14.5f, 10.5f)
                moveTo(6.5f, 13.5f); lineTo(12.5f, 13.5f)
            }
        }
    }

    val Signal: ImageVector by lazy {
        icon("Signal") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 19f); lineTo(4f, 16f)
                moveTo(9f, 19f); lineTo(9f, 13f)
                moveTo(14f, 19f); lineTo(14f, 9f)
                moveTo(19f, 19f); lineTo(19f, 5f)
            }
        }
    }

    val Send: ImageVector by lazy {
        icon("Send") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 3f); lineTo(10f, 14f)
                moveTo(21f, 3f); lineTo(14f, 21f); lineTo(10f, 14f); lineTo(3f, 10f); close()
            }
        }
    }

    val Delete: ImageVector by lazy {
        icon("Delete") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
                moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        icon("Copy") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 9f); lineTo(20f, 9f); lineTo(20f, 20f); lineTo(9f, 20f); close()
                moveTo(5f, 15f); lineTo(4f, 15f); lineTo(4f, 4f); lineTo(15f, 4f); lineTo(15f, 5f)
            }
        }
    }

    val Restart: ImageVector by lazy {
        icon("Restart") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 12f)
                arcTo(8f, 8f, 0f, true, false, 7f, 5.7f)
                moveTo(4f, 4f); lineTo(4f, 8.5f); lineTo(8.5f, 8.5f)
            }
        }
    }

    val PowerOff: ImageVector by lazy {
        icon("PowerOff") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 3f); lineTo(12f, 11f)
                moveTo(6.8f, 6.2f)
                arcTo(8f, 8f, 0f, true, false, 17.2f, 6.2f)
            }
        }
    }

    val ThemeToggle: ImageVector by lazy {
        icon("ThemeToggle") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, false, 21f, 12f)
                arcTo(6.5f, 6.5f, 0f, false, true, 12f, 3f)
                close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        icon("Settings") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 8.5f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 15.5f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 8.5f)
                close()
                moveTo(12f, 2.5f); lineTo(12f, 5f)
                moveTo(12f, 19f); lineTo(12f, 21.5f)
                moveTo(2.5f, 12f); lineTo(5f, 12f)
                moveTo(19f, 12f); lineTo(21.5f, 12f)
                moveTo(5.3f, 5.3f); lineTo(7.1f, 7.1f)
                moveTo(16.9f, 16.9f); lineTo(18.7f, 18.7f)
                moveTo(18.7f, 5.3f); lineTo(16.9f, 7.1f)
                moveTo(7.1f, 16.9f); lineTo(5.3f, 18.7f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        icon("Plus") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        icon("ChevronLeft") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 6f); lineTo(9f, 12f); lineTo(15f, 18f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
            }
        }
    }

    val Wifi: ImageVector by lazy {
        icon("Wifi") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 9f); lineTo(3.3f, 8.7f)
                moveTo(2.5f, 9f)
                arcTo(14f, 14f, 0f, false, true, 21.5f, 9f)
                moveTo(6f, 12.5f)
                arcTo(9f, 9f, 0f, false, true, 18f, 12.5f)
                moveTo(9.5f, 16f)
                arcTo(4.2f, 4.2f, 0f, false, true, 14.5f, 16f)
                moveTo(12f, 19.5f); lineTo(12.01f, 19.5f)
            }
        }
    }

    val Eye: ImageVector by lazy {
        icon("Eye") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2f, 12f)
                curveTo(4.5f, 7.5f, 8f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(19.5f, 16.5f, 16f, 18.5f, 12f, 18.5f)
                curveTo(8f, 18.5f, 4.5f, 16.5f, 2f, 12f)
                close()
                moveTo(12f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 9.5f)
                close()
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        icon("EyeOff") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 3f); lineTo(21f, 21f)
                moveTo(10.6f, 5.7f)
                curveTo(11.1f, 5.55f, 11.55f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(21.1f, 13.6f, 20f, 15f, 18.7f, 16.1f)
                moveTo(6.3f, 7.6f)
                curveTo(4.5f, 8.8f, 3.1f, 10.3f, 2f, 12f)
                curveTo(4.5f, 16.5f, 8f, 18.5f, 12f, 18.5f)
                curveTo(13.6f, 18.5f, 15.1f, 18.1f, 16.4f, 17.4f)
            }
        }
    }

    val QrCode: ImageVector by lazy {
        icon("QrCode") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 3f); lineTo(10f, 3f); lineTo(10f, 10f); lineTo(3f, 10f); close()
                moveTo(14f, 3f); lineTo(21f, 3f); lineTo(21f, 10f); lineTo(14f, 10f); close()
                moveTo(3f, 14f); lineTo(10f, 14f); lineTo(10f, 21f); lineTo(3f, 21f); close()
                moveTo(6.5f, 6.5f); lineTo(6.51f, 6.5f)
                moveTo(17.5f, 6.5f); lineTo(17.51f, 6.5f)
                moveTo(6.5f, 17.5f); lineTo(6.51f, 17.5f)
                moveTo(14f, 14f); lineTo(17f, 14f); lineTo(17f, 17f)
                moveTo(21f, 14f); lineTo(21f, 21f); lineTo(14f, 21f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        icon("Shield") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); lineTo(20f, 6.5f); lineTo(20f, 12f)
                curveTo(20f, 16.8f, 16.6f, 20f, 12f, 21.5f)
                curveTo(7.4f, 20f, 4f, 16.8f, 4f, 12f)
                lineTo(4f, 6.5f); close()
                moveTo(9.5f, 12f); lineTo(14.5f, 12f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        icon("Bell") {
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 10f)
                arcTo(6f, 6f, 0f, false, false, 6f, 10f)
                lineTo(6f, 15f); lineTo(4f, 17f); lineTo(20f, 17f); lineTo(18f, 15f); close()
                moveTo(10f, 20f); lineTo(14f, 20f)
            }
        }
    }
}

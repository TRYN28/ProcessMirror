package com.sondaproc.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object VectorIcons {

    val CpuChip: ImageVector by lazy {
        ImageVector.Builder(
            name = "CpuChip",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Outer chip body
                moveTo(7f, 5f)
                lineTo(17f, 5f)
                quadTo(19f, 5f, 19f, 7f)
                lineTo(19f, 17f)
                quadTo(19f, 19f, 17f, 19f)
                lineTo(7f, 19f)
                quadTo(5f, 19f, 5f, 17f)
                lineTo(5f, 7f)
                quadTo(5f, 5f, 7f, 5f)
                close()
                // Inner core die
                moveTo(9.5f, 9.5f)
                lineTo(14.5f, 9.5f)
                lineTo(14.5f, 14.5f)
                lineTo(9.5f, 14.5f)
                close()
                // Top pins
                moveTo(9f, 2f); lineTo(9f, 5f)
                moveTo(12f, 2f); lineTo(12f, 5f)
                moveTo(15f, 2f); lineTo(15f, 5f)
                // Bottom pins
                moveTo(9f, 19f); lineTo(9f, 22f)
                moveTo(12f, 19f); lineTo(12f, 22f)
                moveTo(15f, 19f); lineTo(15f, 22f)
                // Left pins
                moveTo(2f, 9f); lineTo(5f, 9f)
                moveTo(2f, 12f); lineTo(5f, 12f)
                moveTo(2f, 15f); lineTo(5f, 15f)
                // Right pins
                moveTo(19f, 9f); lineTo(22f, 9f)
                moveTo(19f, 12f); lineTo(22f, 12f)
                moveTo(19f, 15f); lineTo(22f, 15f)
            }
        }.build()
    }

    val SubprocessTree: ImageVector by lazy {
        ImageVector.Builder(
            name = "SubprocessTree",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Root node
                moveTo(4f, 4f); lineTo(9f, 4f); lineTo(9f, 9f); lineTo(4f, 9f); close()
                // Child 1
                moveTo(14f, 5f); lineTo(20f, 5f); lineTo(20f, 10f); lineTo(14f, 10f); close()
                // Child 2
                moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 19f); lineTo(14f, 19f); close()
                // Connector trunk & branches
                moveTo(6.5f, 9f); lineTo(6.5f, 16.5f); lineTo(14f, 16.5f)
                moveTo(6.5f, 11.5f); lineTo(10.5f, 11.5f); lineTo(10.5f, 7.5f); lineTo(14f, 7.5f)
            }
        }.build()
    }

    val AudioWave: ImageVector by lazy {
        ImageVector.Builder(
            name = "AudioWave",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Speaker cone
                moveTo(3f, 9.5f)
                lineTo(6.5f, 9.5f)
                lineTo(11f, 5.5f)
                lineTo(11f, 18.5f)
                lineTo(6.5f, 14.5f)
                lineTo(3f, 14.5f)
                close()
                // Equalizer bars
                moveTo(14.5f, 9f); lineTo(14.5f, 15f)
                moveTo(17.5f, 6.5f); lineTo(17.5f, 17.5f)
                moveTo(20.5f, 10f); lineTo(20.5f, 14f)
            }
        }.build()
    }

    val PowerTerminate: ImageVector by lazy {
        ImageVector.Builder(
            name = "PowerTerminate",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f); lineTo(12f, 11f)
                moveTo(16.95f, 6.05f)
                arcTo(7.5f, 7.5f, 0f, true, true, 7.05f, 6.05f)
            }
        }.build()
    }

    val SweepCategory: ImageVector by lazy {
        ImageVector.Builder(
            name = "SweepCategory",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Stacked layers
                moveTo(3f, 8f); lineTo(12f, 4f); lineTo(21f, 8f); lineTo(12f, 12f); close()
                moveTo(3f, 12.5f); lineTo(12f, 16.5f); lineTo(15f, 15.2f)
                // Cross stop mark
                moveTo(16.5f, 15.5f); lineTo(21f, 20f)
                moveTo(21f, 15.5f); lineTo(16.5f, 20f)
            }
        }.build()
    }

    val SunSoft: ImageVector by lazy {
        ImageVector.Builder(
            name = "SunSoft",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(16.5f, 12f)
                arcTo(4.5f, 4.5f, 0f, true, true, 7.5f, 12f)
                arcTo(4.5f, 4.5f, 0f, true, true, 16.5f, 12f)
                moveTo(12f, 2.5f); lineTo(12f, 4.8f)
                moveTo(12f, 19.2f); lineTo(12f, 21.5f)
                moveTo(2.5f, 12f); lineTo(4.8f, 12f)
                moveTo(19.2f, 12f); lineTo(21.5f, 12f)
                moveTo(5.3f, 5.3f); lineTo(7f, 7f)
                moveTo(17f, 17f); lineTo(18.7f, 18.7f)
                moveTo(18.7f, 5.3f); lineTo(17f, 7f)
                moveTo(7f, 17f); lineTo(5.3f, 18.7f)
            }
        }.build()
    }

    val MoonSoft: ImageVector by lazy {
        ImageVector.Builder(
            name = "MoonSoft",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 14.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 9.5f, 4f)
                arcTo(6.8f, 6.8f, 0f, false, false, 20f, 14.5f)
                close()
            }
        }.build()
    }

    val SearchLens: ImageVector by lazy {
        ImageVector.Builder(
            name = "SearchLens",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(16.5f, 10.5f)
                arcTo(6f, 6f, 0f, true, true, 4.5f, 10.5f)
                arcTo(6f, 6f, 0f, true, true, 16.5f, 10.5f)
                moveTo(15f, 15f); lineTo(20.5f, 20.5f)
            }
        }.build()
    }

    val RefreshScan: ImageVector by lazy {
        ImageVector.Builder(
            name = "RefreshScan",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, true, true, 17.6f, 6.3f)
                moveTo(20f, 4f); lineTo(20f, 8.5f); lineTo(15.5f, 8.5f)
            }
        }.build()
    }

    val ShieldSystem: ImageVector by lazy {
        ImageVector.Builder(
            name = "ShieldSystem",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(19f, 6f)
                lineTo(19f, 11.5f)
                curveTo(19f, 16.2f, 15.8f, 19.6f, 12f, 21f)
                curveTo(8.2f, 19.6f, 5f, 16.2f, 5f, 11.5f)
                lineTo(5f, 6f)
                close()
                moveTo(12f, 8.5f); lineTo(12f, 13.5f)
                moveTo(9.5f, 11f); lineTo(14.5f, 11f)
            }
        }.build()
    }

    val AppGrid: ImageVector by lazy {
        ImageVector.Builder(
            name = "AppGrid",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
                moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
                moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
                moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
            }
        }.build()
    }

    val ServiceGear: ImageVector by lazy {
        ImageVector.Builder(
            name = "ServiceGear",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 12f)
                arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                arcTo(3f, 3f, 0f, true, true, 15f, 12f)
                moveTo(12f, 3.5f); lineTo(12f, 6f)
                moveTo(12f, 18f); lineTo(12f, 20.5f)
                moveTo(3.5f, 12f); lineTo(6f, 12f)
                moveTo(18f, 12f); lineTo(20.5f, 12f)
                moveTo(6f, 6f); lineTo(7.8f, 7.8f)
                moveTo(16.2f, 16.2f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(16.2f, 7.8f)
                moveTo(7.8f, 16.2f); lineTo(6f, 18f)
            }
        }.build()
    }

    val InfoOpen: ImageVector by lazy {
        ImageVector.Builder(
            name = "InfoOpen",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f)
                moveTo(11f, 13f); lineTo(20f, 4f)
                moveTo(18f, 14f); lineTo(18f, 19f); lineTo(5f, 19f); lineTo(5f, 6f); lineTo(10f, 6f)
            }
        }.build()
    }

    val ProcessMirrorLogo: ImageVector by lazy {
        ImageVector.Builder(
            name = "ProcessMirrorLogo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Central mirror axis
                moveTo(12f, 3f); lineTo(12f, 21f)
                // Left process frame
                moveTo(4f, 6f); lineTo(9.5f, 6f); lineTo(9.5f, 18f); lineTo(4f, 18f); close()
                moveTo(5.8f, 9.5f); lineTo(7.8f, 9.5f)
                moveTo(5.8f, 12.5f); lineTo(7.8f, 12.5f)
                // Right mirrored reflection frame
                moveTo(14.5f, 6f); lineTo(20f, 6f); lineTo(20f, 18f); lineTo(14.5f, 18f); close()
                moveTo(16.2f, 9.5f); lineTo(18.2f, 9.5f)
                moveTo(16.2f, 12.5f); lineTo(18.2f, 12.5f)
            }
        }.build()
    }

    val DashboardPulse: ImageVector by lazy {
        ImageVector.Builder(
            name = "DashboardPulse",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 19f); lineTo(3f, 19f); close()
                moveTo(5.5f, 13f); lineTo(8.5f, 13f); lineTo(10.5f, 9f); lineTo(13.5f, 15.5f); lineTo(15.5f, 11.5f); lineTo(18.5f, 11.5f)
            }
        }.build()
    }

    val SettingsSliders: ImageVector by lazy {
        ImageVector.Builder(
            name = "SettingsSliders",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(9f, 7f)
                moveTo(13f, 7f); lineTo(20f, 7f)
                moveTo(11f, 5f); lineTo(11f, 9f)

                moveTo(4f, 12f); lineTo(14f, 12f)
                moveTo(18f, 12f); lineTo(20f, 12f)
                moveTo(16f, 10f); lineTo(16f, 14f)

                moveTo(4f, 17f); lineTo(6f, 17f)
                moveTo(10f, 17f); lineTo(20f, 17f)
                moveTo(8f, 15f); lineTo(8f, 19f)
            }
        }.build()
    }

    val ChevronDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChevronDown",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 9.5f); lineTo(12f, 15f); lineTo(17.5f, 9.5f)
            }
        }.build()
    }

    val SortBars: ImageVector by lazy {
        ImageVector.Builder(
            name = "SortBars",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(7f, 12f); lineTo(17f, 12f)
                moveTo(10f, 17f); lineTo(14f, 17f)
            }
        }.build()
    }

    val CheckMark: ImageVector by lazy {
        ImageVector.Builder(
            name = "CheckMark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 12.5f); lineTo(10f, 17f); lineTo(18.5f, 7.5f)
            }
        }.build()
    }
}

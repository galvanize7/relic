/*
 * Path data copied from androidx.compose.material:material-icons-extended (Apache License 2.0,
 * Copyright The Android Open Source Project). Only the 10 rounded icons Atlas Grid uses are vendored
 * so the ~8 MB material-icons-extended artifact can be dropped; all other icons come from
 * material-icons-core. Declared as extensions on [Icons.Rounded] so call sites stay unchanged.
 */
package com.relicgrid.game.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

val Icons.Rounded.Pause: ImageVector by lazy {
    materialIcon(name = "Rounded.Pause") {
        materialPath {
            moveTo(8.0f, 19.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            lineTo(10.0f, 7.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(10.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            close()
            moveTo(14.0f, 7.0f)
            verticalLineToRelative(10.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            reflectiveCurveToRelative(2.0f, -0.9f, 2.0f, -2.0f)
            lineTo(18.0f, 7.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
            close()
        }
    }
}

val Icons.Rounded.AutoAwesome: ImageVector by lazy {
    materialIcon(name = "Rounded.AutoAwesome") {
        materialPath {
            moveTo(19.46f, 8.0f)
            lineToRelative(0.79f, -1.75f)
            lineTo(22.0f, 5.46f)
            curveToRelative(0.39f, -0.18f, 0.39f, -0.73f, 0.0f, -0.91f)
            lineToRelative(-1.75f, -0.79f)
            lineTo(19.46f, 2.0f)
            curveToRelative(-0.18f, -0.39f, -0.73f, -0.39f, -0.91f, 0.0f)
            lineToRelative(-0.79f, 1.75f)
            lineTo(16.0f, 4.54f)
            curveToRelative(-0.39f, 0.18f, -0.39f, 0.73f, 0.0f, 0.91f)
            lineToRelative(1.75f, 0.79f)
            lineTo(18.54f, 8.0f)
            curveTo(18.72f, 8.39f, 19.28f, 8.39f, 19.46f, 8.0f)
            close()
            moveTo(11.5f, 9.5f)
            lineTo(9.91f, 6.0f)
            curveTo(9.56f, 5.22f, 8.44f, 5.22f, 8.09f, 6.0f)
            lineTo(6.5f, 9.5f)
            lineTo(3.0f, 11.09f)
            curveToRelative(-0.78f, 0.36f, -0.78f, 1.47f, 0.0f, 1.82f)
            lineToRelative(3.5f, 1.59f)
            lineTo(8.09f, 18.0f)
            curveToRelative(0.36f, 0.78f, 1.47f, 0.78f, 1.82f, 0.0f)
            lineToRelative(1.59f, -3.5f)
            lineToRelative(3.5f, -1.59f)
            curveToRelative(0.78f, -0.36f, 0.78f, -1.47f, 0.0f, -1.82f)
            lineTo(11.5f, 9.5f)
            close()
            moveTo(18.54f, 16.0f)
            lineToRelative(-0.79f, 1.75f)
            lineTo(16.0f, 18.54f)
            curveToRelative(-0.39f, 0.18f, -0.39f, 0.73f, 0.0f, 0.91f)
            lineToRelative(1.75f, 0.79f)
            lineTo(18.54f, 22.0f)
            curveToRelative(0.18f, 0.39f, 0.73f, 0.39f, 0.91f, 0.0f)
            lineToRelative(0.79f, -1.75f)
            lineTo(22.0f, 19.46f)
            curveToRelative(0.39f, -0.18f, 0.39f, -0.73f, 0.0f, -0.91f)
            lineToRelative(-1.75f, -0.79f)
            lineTo(19.46f, 16.0f)
            curveTo(19.28f, 15.61f, 18.72f, 15.61f, 18.54f, 16.0f)
            close()
        }
    }
}

val Icons.Rounded.EmojiEvents: ImageVector by lazy {
    materialIcon(name = "Rounded.EmojiEvents") {
        materialPath {
            moveTo(19.0f, 5.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineTo(4.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            horizontalLineTo(8.0f)
            curveTo(7.45f, 3.0f, 7.0f, 3.45f, 7.0f, 4.0f)
            verticalLineToRelative(1.0f)
            horizontalLineTo(5.0f)
            curveTo(3.9f, 5.0f, 3.0f, 5.9f, 3.0f, 7.0f)
            verticalLineToRelative(1.0f)
            curveToRelative(0.0f, 2.55f, 1.92f, 4.63f, 4.39f, 4.94f)
            curveToRelative(0.63f, 1.5f, 1.98f, 2.63f, 3.61f, 2.96f)
            verticalLineTo(19.0f)
            horizontalLineTo(8.0f)
            curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
            verticalLineToRelative(0.0f)
            curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
            horizontalLineToRelative(8.0f)
            curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
            verticalLineToRelative(0.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            horizontalLineToRelative(-3.0f)
            verticalLineToRelative(-3.1f)
            curveToRelative(1.63f, -0.33f, 2.98f, -1.46f, 3.61f, -2.96f)
            curveTo(19.08f, 12.63f, 21.0f, 10.55f, 21.0f, 8.0f)
            verticalLineTo(7.0f)
            curveTo(21.0f, 5.9f, 20.1f, 5.0f, 19.0f, 5.0f)
            close()
            moveTo(5.0f, 8.0f)
            verticalLineTo(7.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(3.82f)
            curveTo(5.84f, 10.4f, 5.0f, 9.3f, 5.0f, 8.0f)
            close()
            moveTo(19.0f, 8.0f)
            curveToRelative(0.0f, 1.3f, -0.84f, 2.4f, -2.0f, 2.82f)
            verticalLineTo(7.0f)
            horizontalLineToRelative(2.0f)
            verticalLineTo(8.0f)
            close()
        }
    }
}

val Icons.Rounded.Explore: ImageVector by lazy {
    materialIcon(name = "Rounded.Explore") {
        materialPath {
            moveTo(12.0f, 10.9f)
            curveToRelative(-0.61f, 0.0f, -1.1f, 0.49f, -1.1f, 1.1f)
            reflectiveCurveToRelative(0.49f, 1.1f, 1.1f, 1.1f)
            curveToRelative(0.61f, 0.0f, 1.1f, -0.49f, 1.1f, -1.1f)
            reflectiveCurveToRelative(-0.49f, -1.1f, -1.1f, -1.1f)
            close()
            moveTo(12.0f, 2.0f)
            curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
            reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
            reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
            reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
            close()
            moveTo(14.19f, 14.19f)
            lineTo(6.0f, 18.0f)
            lineToRelative(3.81f, -8.19f)
            lineTo(18.0f, 6.0f)
            lineToRelative(-3.81f, 8.19f)
            close()
        }
    }
}

val Icons.Rounded.FlightTakeoff: ImageVector by lazy {
    materialIcon(name = "Rounded.FlightTakeoff") {
        materialPath {
            moveTo(20.5f, 19.0f)
            horizontalLineToRelative(-17.0f)
            curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
            reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
            horizontalLineToRelative(17.0f)
            curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
            reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
            close()
            moveTo(22.07f, 9.64f)
            curveToRelative(-0.22f, -0.8f, -1.04f, -1.27f, -1.84f, -1.06f)
            lineTo(14.92f, 10.0f)
            lineTo(8.46f, 3.98f)
            curveToRelative(-0.27f, -0.26f, -0.66f, -0.35f, -1.02f, -0.25f)
            curveToRelative(-0.68f, 0.19f, -1.0f, 0.97f, -0.65f, 1.58f)
            lineToRelative(3.44f, 5.96f)
            lineToRelative(-4.97f, 1.33f)
            lineToRelative(-1.57f, -1.24f)
            curveToRelative(-0.25f, -0.19f, -0.57f, -0.26f, -0.88f, -0.18f)
            lineToRelative(-0.33f, 0.09f)
            curveToRelative(-0.32f, 0.08f, -0.47f, 0.45f, -0.3f, 0.73f)
            lineToRelative(1.88f, 3.25f)
            curveToRelative(0.23f, 0.39f, 0.69f, 0.58f, 1.12f, 0.47f)
            lineTo(21.0f, 11.48f)
            curveToRelative(0.8f, -0.22f, 1.28f, -1.04f, 1.07f, -1.84f)
            close()
        }
    }
}

val Icons.Rounded.GridView: ImageVector by lazy {
    materialIcon(name = "Rounded.GridView") {
        materialPath {
            moveTo(5.0f, 11.0f)
            horizontalLineToRelative(4.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineTo(5.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            horizontalLineTo(5.0f)
            curveTo(3.9f, 3.0f, 3.0f, 3.9f, 3.0f, 5.0f)
            verticalLineToRelative(4.0f)
            curveTo(3.0f, 10.1f, 3.9f, 11.0f, 5.0f, 11.0f)
            close()
        }
        materialPath {
            moveTo(5.0f, 21.0f)
            horizontalLineToRelative(4.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineToRelative(-4.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            horizontalLineTo(5.0f)
            curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(4.0f)
            curveTo(3.0f, 20.1f, 3.9f, 21.0f, 5.0f, 21.0f)
            close()
        }
        materialPath {
            moveTo(13.0f, 5.0f)
            verticalLineToRelative(4.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            horizontalLineToRelative(4.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineTo(5.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            horizontalLineToRelative(-4.0f)
            curveTo(13.9f, 3.0f, 13.0f, 3.9f, 13.0f, 5.0f)
            close()
        }
        materialPath {
            moveTo(15.0f, 21.0f)
            horizontalLineToRelative(4.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineToRelative(-4.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            horizontalLineToRelative(-4.0f)
            curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(4.0f)
            curveTo(13.0f, 20.1f, 13.9f, 21.0f, 15.0f, 21.0f)
            close()
        }
    }
}

val Icons.Rounded.Public: ImageVector by lazy {
    materialIcon(name = "Rounded.Public") {
        materialPath {
            moveTo(12.0f, 2.0f)
            curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
            reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
            reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
            reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
            close()
            moveTo(11.0f, 19.93f)
            curveToRelative(-3.95f, -0.49f, -7.0f, -3.85f, -7.0f, -7.93f)
            curveToRelative(0.0f, -0.62f, 0.08f, -1.21f, 0.21f, -1.79f)
            lineTo(9.0f, 15.0f)
            verticalLineToRelative(1.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            verticalLineToRelative(1.93f)
            close()
            moveTo(17.9f, 17.39f)
            curveToRelative(-0.26f, -0.81f, -1.0f, -1.39f, -1.9f, -1.39f)
            horizontalLineToRelative(-1.0f)
            verticalLineToRelative(-3.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            lineTo(8.0f, 12.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(2.0f)
            curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
            lineTo(11.0f, 7.0f)
            horizontalLineToRelative(2.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineToRelative(-0.41f)
            curveToRelative(2.93f, 1.19f, 5.0f, 4.06f, 5.0f, 7.41f)
            curveToRelative(0.0f, 2.08f, -0.8f, 3.97f, -2.1f, 5.39f)
            close()
        }
    }
}

val Icons.Rounded.RotateRight: ImageVector by lazy {
    materialIcon(name = "Rounded.RotateRight") {
        materialPath {
            moveTo(14.83f, 4.83f)
            lineTo(12.7f, 2.7f)
            curveToRelative(-0.62f, -0.62f, -1.7f, -0.18f, -1.7f, 0.71f)
            verticalLineToRelative(0.66f)
            curveTo(7.06f, 4.56f, 4.0f, 7.92f, 4.0f, 12.0f)
            curveToRelative(0.0f, 3.64f, 2.43f, 6.71f, 5.77f, 7.68f)
            curveToRelative(0.62f, 0.18f, 1.23f, -0.32f, 1.23f, -0.96f)
            verticalLineToRelative(-0.03f)
            curveToRelative(0.0f, -0.43f, -0.27f, -0.82f, -0.68f, -0.94f)
            curveTo(7.82f, 17.03f, 6.0f, 14.73f, 6.0f, 12.0f)
            curveToRelative(0.0f, -2.97f, 2.16f, -5.43f, 5.0f, -5.91f)
            verticalLineToRelative(1.53f)
            curveToRelative(0.0f, 0.89f, 1.07f, 1.33f, 1.7f, 0.71f)
            lineToRelative(2.13f, -2.08f)
            curveToRelative(0.4f, -0.38f, 0.4f, -1.02f, 0.0f, -1.42f)
            close()
            moveTo(19.67f, 9.76f)
            curveToRelative(-0.16f, -0.55f, -0.38f, -1.08f, -0.66f, -1.59f)
            curveToRelative(-0.31f, -0.57f, -1.1f, -0.66f, -1.56f, -0.2f)
            lineToRelative(-0.01f, 0.01f)
            curveToRelative(-0.31f, 0.31f, -0.38f, 0.78f, -0.17f, 1.16f)
            curveToRelative(0.2f, 0.37f, 0.36f, 0.76f, 0.48f, 1.16f)
            curveToRelative(0.12f, 0.42f, 0.51f, 0.7f, 0.94f, 0.7f)
            horizontalLineToRelative(0.02f)
            curveToRelative(0.65f, 0.0f, 1.15f, -0.62f, 0.96f, -1.24f)
            close()
            moveTo(13.0f, 18.68f)
            verticalLineToRelative(0.02f)
            curveToRelative(0.0f, 0.65f, 0.62f, 1.14f, 1.24f, 0.96f)
            curveToRelative(0.55f, -0.16f, 1.08f, -0.38f, 1.59f, -0.66f)
            curveToRelative(0.57f, -0.31f, 0.66f, -1.1f, 0.2f, -1.56f)
            lineToRelative(-0.02f, -0.02f)
            curveToRelative(-0.31f, -0.31f, -0.78f, -0.38f, -1.16f, -0.17f)
            curveToRelative(-0.37f, 0.21f, -0.76f, 0.37f, -1.16f, 0.49f)
            curveToRelative(-0.41f, 0.12f, -0.69f, 0.51f, -0.69f, 0.94f)
            close()
            moveTo(17.44f, 16.03f)
            curveToRelative(0.46f, 0.46f, 1.25f, 0.37f, 1.56f, -0.2f)
            curveToRelative(0.28f, -0.51f, 0.5f, -1.04f, 0.67f, -1.59f)
            curveToRelative(0.18f, -0.62f, -0.31f, -1.24f, -0.96f, -1.24f)
            horizontalLineToRelative(-0.02f)
            curveToRelative(-0.44f, 0.0f, -0.82f, 0.28f, -0.94f, 0.7f)
            curveToRelative(-0.12f, 0.4f, -0.28f, 0.79f, -0.48f, 1.17f)
            curveToRelative(-0.21f, 0.38f, -0.13f, 0.86f, 0.17f, 1.16f)
            close()
        }
    }
}

val Icons.Rounded.SwapHoriz: ImageVector by lazy {
    materialIcon(name = "Rounded.SwapHoriz") {
        materialPath {
            moveTo(6.14f, 11.86f)
            lineToRelative(-2.78f, 2.79f)
            curveToRelative(-0.19f, 0.2f, -0.19f, 0.51f, 0.0f, 0.71f)
            lineToRelative(2.78f, 2.79f)
            curveToRelative(0.31f, 0.32f, 0.85f, 0.09f, 0.85f, -0.35f)
            lineTo(6.99f, 16.0f)
            lineTo(13.0f, 16.0f)
            curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
            reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
            lineTo(6.99f, 14.0f)
            verticalLineToRelative(-1.79f)
            curveToRelative(0.0f, -0.45f, -0.54f, -0.67f, -0.85f, -0.35f)
            close()
            moveTo(20.65f, 8.65f)
            lineToRelative(-2.78f, -2.79f)
            curveToRelative(-0.31f, -0.32f, -0.85f, -0.09f, -0.85f, 0.35f)
            lineTo(17.02f, 8.0f)
            lineTo(11.0f, 8.0f)
            curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
            reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
            horizontalLineToRelative(6.01f)
            verticalLineToRelative(1.79f)
            curveToRelative(0.0f, 0.45f, 0.54f, 0.67f, 0.85f, 0.35f)
            lineToRelative(2.78f, -2.79f)
            curveToRelative(0.2f, -0.19f, 0.2f, -0.51f, 0.01f, -0.7f)
            close()
        }
    }
}

val Icons.Rounded.Undo: ImageVector by lazy {
    materialIcon(name = "Rounded.Undo") {
        materialPath {
            moveTo(12.5f, 8.0f)
            curveToRelative(-2.65f, 0.0f, -5.05f, 0.99f, -6.9f, 2.6f)
            lineTo(3.71f, 8.71f)
            curveTo(3.08f, 8.08f, 2.0f, 8.52f, 2.0f, 9.41f)
            verticalLineTo(15.0f)
            curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
            horizontalLineToRelative(5.59f)
            curveToRelative(0.89f, 0.0f, 1.34f, -1.08f, 0.71f, -1.71f)
            lineToRelative(-1.91f, -1.91f)
            curveToRelative(1.39f, -1.16f, 3.16f, -1.88f, 5.12f, -1.88f)
            curveToRelative(3.16f, 0.0f, 5.89f, 1.84f, 7.19f, 4.5f)
            curveToRelative(0.27f, 0.56f, 0.91f, 0.84f, 1.5f, 0.64f)
            curveToRelative(0.71f, -0.23f, 1.07f, -1.04f, 0.75f, -1.72f)
            curveTo(20.23f, 10.42f, 16.65f, 8.0f, 12.5f, 8.0f)
            close()
        }
    }
}

val Icons.Rounded.Palette: ImageVector by lazy {
    materialIcon(name = "Rounded.Palette") {
        materialPath {
            moveTo(12.0f, 2.0f)
            curveTo(6.49f, 2.0f, 2.0f, 6.49f, 2.0f, 12.0f)
            reflectiveCurveToRelative(4.49f, 10.0f, 10.0f, 10.0f)
            curveToRelative(1.38f, 0.0f, 2.5f, -1.12f, 2.5f, -2.5f)
            curveToRelative(0.0f, -0.61f, -0.23f, -1.2f, -0.64f, -1.67f)
            curveToRelative(-0.08f, -0.1f, -0.13f, -0.21f, -0.13f, -0.33f)
            curveToRelative(0.0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
            horizontalLineTo(16.0f)
            curveToRelative(3.31f, 0.0f, 6.0f, -2.69f, 6.0f, -6.0f)
            curveTo(22.0f, 6.04f, 17.51f, 2.0f, 12.0f, 2.0f)
            close()
            moveTo(6.5f, 12.0f)
            curveTo(5.67f, 12.0f, 5.0f, 11.33f, 5.0f, 10.5f)
            reflectiveCurveTo(5.67f, 9.0f, 6.5f, 9.0f)
            reflectiveCurveTo(8.0f, 9.67f, 8.0f, 10.5f)
            reflectiveCurveTo(7.33f, 12.0f, 6.5f, 12.0f)
            close()
            moveTo(9.5f, 8.0f)
            curveTo(8.67f, 8.0f, 8.0f, 7.33f, 8.0f, 6.5f)
            reflectiveCurveTo(8.67f, 5.0f, 9.5f, 5.0f)
            reflectiveCurveTo(11.0f, 5.67f, 11.0f, 6.5f)
            reflectiveCurveTo(10.33f, 8.0f, 9.5f, 8.0f)
            close()
            moveTo(14.5f, 8.0f)
            curveTo(13.67f, 8.0f, 13.0f, 7.33f, 13.0f, 6.5f)
            reflectiveCurveTo(13.67f, 5.0f, 14.5f, 5.0f)
            reflectiveCurveTo(16.0f, 5.67f, 16.0f, 6.5f)
            reflectiveCurveTo(15.33f, 8.0f, 14.5f, 8.0f)
            close()
            moveTo(17.5f, 12.0f)
            curveToRelative(-0.83f, 0.0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(16.67f, 9.0f, 17.5f, 9.0f)
            reflectiveCurveTo(19.0f, 9.67f, 19.0f, 10.5f)
            reflectiveCurveTo(18.33f, 12.0f, 17.5f, 12.0f)
            close()
        }
    }
}

val Icons.Rounded.LocalFireDepartment: ImageVector by lazy {
    materialIcon(name = "Rounded.LocalFireDepartment") {
        materialPath {
            moveTo(13.5f, 0.67f)
            reflectiveCurveToRelative(0.74f, 2.65f, 0.74f, 4.8f)
            curveToRelative(0.0f, 2.06f, -1.35f, 3.73f, -3.41f, 3.73f)
            curveToRelative(-2.07f, 0.0f, -3.63f, -1.67f, -3.63f, -3.73f)
            lineToRelative(0.03f, -0.36f)
            curveTo(5.21f, 7.51f, 4.0f, 10.62f, 4.0f, 14.0f)
            curveToRelative(0.0f, 4.42f, 3.58f, 8.0f, 8.0f, 8.0f)
            reflectiveCurveToRelative(8.0f, -3.58f, 8.0f, -8.0f)
            curveTo(20.0f, 8.61f, 17.41f, 3.8f, 13.5f, 0.67f)
            close()
            moveTo(11.71f, 19.0f)
            curveToRelative(-1.78f, 0.0f, -3.22f, -1.4f, -3.22f, -3.14f)
            curveToRelative(0.0f, -1.62f, 1.05f, -2.76f, 2.81f, -3.12f)
            curveToRelative(1.77f, -0.36f, 3.6f, -1.21f, 4.62f, -2.58f)
            curveToRelative(0.39f, 1.29f, 0.59f, 2.65f, 0.59f, 4.04f)
            curveTo(16.51f, 16.85f, 14.36f, 19.0f, 11.71f, 19.0f)
            close()
        }
    }
}

val Icons.Rounded.CalendarToday: ImageVector by lazy {
    materialIcon(name = "Rounded.CalendarToday") {
        materialPath {
            moveTo(20.0f, 3.0f)
            horizontalLineToRelative(-1.0f)
            verticalLineTo(2.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
            verticalLineToRelative(1.0f)
            horizontalLineTo(7.0f)
            verticalLineTo(2.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            reflectiveCurveTo(5.0f, 1.45f, 5.0f, 2.0f)
            verticalLineToRelative(1.0f)
            horizontalLineTo(4.0f)
            curveTo(2.9f, 3.0f, 2.0f, 3.9f, 2.0f, 5.0f)
            verticalLineToRelative(16.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            horizontalLineToRelative(16.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineTo(5.0f)
            curveTo(22.0f, 3.9f, 21.1f, 3.0f, 20.0f, 3.0f)
            close()
            moveTo(19.0f, 21.0f)
            horizontalLineTo(5.0f)
            curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
            verticalLineTo(8.0f)
            horizontalLineToRelative(16.0f)
            verticalLineToRelative(12.0f)
            curveTo(20.0f, 20.55f, 19.55f, 21.0f, 19.0f, 21.0f)
            close()
        }
    }
}

package com.pomidorka.scheduleaag.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pomidorka.scheduleaag.ui.Green
import com.pomidorka.scheduleaag.utils.getVibrator

@Composable
fun ShareFloatingActionButton(
    onClick: () -> Unit,
    containerColor: Color = Green
) {
    FloatingActionButton(
        containerColor = containerColor,
        onClick = onClick
    ) {
        Icon(
            imageVector = Icons.Default.Share,
            contentDescription = null,
            tint = Color.White
        )
    }
}

@Composable
fun GreenButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    shadowVisible: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val vibrator = getVibrator()

    Button(
        modifier = if (shadowVisible) modifier
            .dropShadow(
                shape = ButtonDefaults.shape,
                block = {
                    radius = 10f
                }
            ) else modifier,
        onClick = {
            onClick()
            vibrator.vibrateClick()
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = Green,
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp,
        )
    ) {
        content()
    }
}
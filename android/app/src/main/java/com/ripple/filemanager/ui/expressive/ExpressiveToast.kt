package com.ripple.filemanager.ui.expressive

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ripple.filemanager.ui.theme.LocalAppFont

/**
 * Shared Orion-styled Expressive Toast / Snackbar pill.
 */
@Composable
fun ExpressiveToast(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    val colors = ExpressiveTheme.colors
    val toastMeta = remember(message) { getToastMeta(message) }

    Box(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .widthIn(min = 160.dp, max = 380.dp)
            .shadow(12.dp, CircleShape, spotColor = colors.shadow)
            .clip(CircleShape)
            .background(colors.card)
            .border(1.dp, colors.line.copy(alpha = colors.lineAlpha * 1.4f), CircleShape)
            .padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val (badgeBg, badgeFg) = orionTonal(toastMeta.second)
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(badgeBg, OrionShapes.Cookie9Shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = toastMeta.first,
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = message,
                fontFamily = LocalAppFont.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 17.sp,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            if (actionLabel != null && onAction != null) {
                Box(
                    modifier = Modifier
                        .orionSpringClick(CircleShape, onClick = onAction)
                        .background(colors.accent, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = actionLabel,
                        fontFamily = LocalAppFont.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.ink
                    )
                }
            }
        }
    }
}

@Composable
fun ExpressiveToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current

    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data: SnackbarData ->
        AnimatedVisibility(
            visible = true,
            enter = if (reduced) fadeIn() else slideInVertically(
                initialOffsetY = { it },
                animationSpec = ExpressiveMotion.IntOffsetSpringSpec
            ) + fadeIn(ExpressiveMotion.FastTween),
            exit = if (reduced) fadeOut() else slideOutVertically(
                targetOffsetY = { it },
                animationSpec = ExpressiveMotion.IntOffsetFastTween
            ) + fadeOut(ExpressiveMotion.FadeTween)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ExpressiveToast(
                    message = data.visuals.message,
                    actionLabel = data.visuals.actionLabel,
                    onAction = { data.performAction() },
                    onDismiss = { data.dismiss() }
                )
            }
        }
    }
}

private fun getToastMeta(message: String): Pair<ImageVector, Color> {
    val lower = message.lowercase()
    return when {
        lower.contains("success") || lower.contains("installed") || lower.contains("copied") || lower.contains("moved") || lower.contains("updated") || lower.contains("saved") || lower.contains("restored") ->
            Icons.Outlined.Check to ExpressiveTokens.OrionGreen
        lower.contains("error") || lower.contains("fail") || lower.contains("not detected") || lower.contains("denied") ->
            Icons.Outlined.ErrorOutline to ExpressiveTokens.OrionRose
        lower.contains("warning") || lower.contains("warn") || lower.contains("wipe") ->
            Icons.Outlined.WarningAmber to ExpressiveTokens.OrionAmber
        else ->
            Icons.Outlined.Info to ExpressiveTokens.OrionBlue
    }
}

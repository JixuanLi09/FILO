package com.ripple.filemanager.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ripple.filemanager.IconShapeType
import com.ripple.filemanager.R
import com.ripple.filemanager.ThemeMode
import com.ripple.filemanager.ui.expressive.ExpressiveChip
import com.ripple.filemanager.ui.expressive.ExpressiveSlider
import com.ripple.filemanager.ui.expressive.ExpressiveSwitch
import com.ripple.filemanager.ui.expressive.ExpressiveTheme
import com.ripple.filemanager.ui.expressive.ExpressiveTokens
import com.ripple.filemanager.ui.expressive.OrionChoicePill
import com.ripple.filemanager.ui.expressive.orionSegmentedShape
import com.ripple.filemanager.ui.expressive.rememberIconShape
import com.ripple.filemanager.ui.theme.LocalAppFont
import com.ripple.filemanager.ui.theme.hsl
import kotlin.math.abs

@Composable
fun ThemeSettingsContent(
    currentMode: ThemeMode,
    currentHue: Float,
    useDynamicTheme: Boolean,
    themeLightnessOffset: Float,
    onModeChange: (ThemeMode) -> Unit,
    onHueChange: (Float) -> Unit,
    onDynamicThemeChange: (Boolean) -> Unit,
    onThemeLightnessChange: (Float) -> Unit,
    isMonochrome: Boolean = false,
    onMonochromeChange: (Boolean) -> Unit = {},
    currentIconShape: IconShapeType,
    onIconShapeChange: (IconShapeType) -> Unit,
    fontStyle: String,
    textDecorations: Set<String>,
    mainTextScale: Float,
    subTextScale: Float,
    onFontStyleChange: (String) -> Unit,
    onTextDecorationToggle: (String) -> Unit,
    onMainTextScaleChange: (Float) -> Unit,
    onSubTextScaleChange: (Float) -> Unit,
    cornerRoundness: Float,
    onCornerRoundnessChange: (Float) -> Unit,
    gridColumns: Int,
    onGridColumnsChange: (Int) -> Unit
) {
    val colors = ExpressiveTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        val s0 = orionSegmentedShape(0, 4)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(s0)
                .background(colors.container)
                .border(0.5.dp, colors.line.copy(alpha = colors.lineAlpha), s0)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(stringResource(R.string.theme_mode_label), fontFamily = LocalAppFont.current, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeButton("System", Icons.Default.Computer, currentMode == ThemeMode.SYSTEM, cornerRoundness, Modifier.weight(1f)) { onModeChange(ThemeMode.SYSTEM) }
                ModeButton("Light", Icons.Default.LightMode, currentMode == ThemeMode.LIGHT, cornerRoundness, Modifier.weight(1f)) { onModeChange(ThemeMode.LIGHT) }
                ModeButton("Dark", Icons.Default.DarkMode, currentMode == ThemeMode.DARK, cornerRoundness, Modifier.weight(1f)) { onModeChange(ThemeMode.DARK) }
            }
        }

        val s1 = orionSegmentedShape(1, 4)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(s1)
                .background(colors.container)
                .border(0.5.dp, colors.line.copy(alpha = colors.lineAlpha), s1)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.monochrome_black_white), fontFamily = LocalAppFont.current, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = colors.text)
                Text(stringResource(R.string.monochrome_black_white_subtitle), fontFamily = LocalAppFont.current, fontSize = 12.sp, color = colors.muted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            ExpressiveSwitch(checked = isMonochrome, onCheckedChange = onMonochromeChange)
        }

        val s2 = orionSegmentedShape(2, 4)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(s2)
                .background(colors.container)
                .border(0.5.dp, colors.line.copy(alpha = colors.lineAlpha), s2)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.dynamic_color_label), fontFamily = LocalAppFont.current, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = colors.text)
                    Text(stringResource(R.string.use_system_theme_color), fontFamily = LocalAppFont.current, fontSize = 12.sp, color = colors.muted)
                }
                ExpressiveSwitch(checked = useDynamicTheme, onCheckedChange = onDynamicThemeChange)
            }
            ExpressiveSlider(
                value = currentHue,
                onValueChange = onHueChange,
                valueRange = 0f..360f,
                enabled = !useDynamicTheme
            )
            Text(stringResource(R.string.theme_lightness), fontFamily = LocalAppFont.current, fontSize = 12.5.sp, color = colors.muted)
            ExpressiveSlider(
                value = themeLightnessOffset,
                onValueChange = onThemeLightnessChange,
                valueRange = 0f..20f
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val presets = listOf(262f, 14f, 178f, 44f, 340f, 104f)
                val swatchShape = rememberIconShape(lobes = 8, amplitude = 0.08f)
                presets.forEach { hue ->
                    val color = hsl(hue, 65f, 66f)
                    val isActive = abs(currentHue - hue) < 1f && !useDynamicTheme
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(swatchShape)
                            .background(if (useDynamicTheme) color.copy(alpha = 0.35f) else color)
                            .clickable(enabled = !useDynamicTheme) { onHueChange(hue) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isActive) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        val s3 = orionSegmentedShape(3, 4)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(s3)
                .background(colors.container)
                .border(0.5.dp, colors.line.copy(alpha = colors.lineAlpha), s3)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(stringResource(R.string.font_style_label), fontFamily = LocalAppFont.current, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.text)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("System", "Skyline Ledger", "Roboto", "Google Sans", "Poppins", "Monospace").forEach { style ->
                    ExpressiveChip(
                        label = style,
                        selected = fontStyle == style,
                        onClick = { onFontStyleChange(style) }
                    )
                }
            }

            Text(stringResource(R.string.text_formatting_label), fontFamily = LocalAppFont.current, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.muted)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Bold" to "B", "Italics" to "I", "Underline" to "U", "Strikethrough" to "S").forEach { (format, initial) ->
                    val isActive = textDecorations.contains(format)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(if (isActive) RoundedCornerShape(14.dp) else CircleShape)
                            .background(if (isActive) colors.accent else colors.card)
                            .clickable { onTextDecorationToggle(format) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            fontWeight = if (format == "Bold") FontWeight.Bold else FontWeight.Medium,
                            fontStyle = if (format == "Italics") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal,
                            textDecoration = when (format) {
                                "Underline" -> androidx.compose.ui.text.style.TextDecoration.Underline
                                "Strikethrough" -> androidx.compose.ui.text.style.TextDecoration.LineThrough
                                else -> androidx.compose.ui.text.style.TextDecoration.None
                            },
                            color = if (isActive) colors.ink else colors.text
                        )
                    }
                }
            }

            Text(stringResource(R.string.corner_roundness_label), fontFamily = LocalAppFont.current, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.muted)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.square_corners), fontSize = 11.5.sp, color = colors.muted)
                ExpressiveSlider(
                    value = cornerRoundness,
                    onValueChange = onCornerRoundnessChange,
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    valueRange = 0f..1f
                )
                Text(stringResource(R.string.round_corners), fontSize = 11.5.sp, color = colors.muted)
            }

            Text(stringResource(R.string.grid_columns_label), fontFamily = LocalAppFont.current, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.muted)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.grid_columns_value, gridColumns), fontWeight = FontWeight.Bold, color = colors.text, modifier = Modifier.width(28.dp))
                ExpressiveSlider(
                    value = gridColumns.toFloat(),
                    onValueChange = { onGridColumnsChange(it.toInt()) },
                    modifier = Modifier.weight(1f),
                    valueRange = 2f..4f,
                    steps = 1
                )
            }
        }
    }
}

@Composable
fun SecuritySettingsContent(
    cornerRoundness: Float,
    errorMessage: String?,
    onUpdatePassword: (String, String) -> Unit,
    onSetBiometric: (Boolean) -> Unit
) {
    val colors = ExpressiveTheme.colors
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("sift_prefs", Context.MODE_PRIVATE)
    var oldPassword by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var biometricEnabled by remember { mutableStateOf(prefs.getBoolean("lock_biometric_enabled", false)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        val topShape = orionSegmentedShape(0, 2)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(topShape)
                .background(colors.container)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(stringResource(R.string.global_password_label), fontFamily = LocalAppFont.current, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = colors.text)
            Text(stringResource(R.string.global_password_desc), fontFamily = LocalAppFont.current, fontSize = 12.sp, color = colors.muted)

            if (errorMessage != null) {
                Text(text = errorMessage, color = ExpressiveTokens.OrionRose, fontSize = 12.sp)
            }

            OutlinedTextField(
                value = oldPassword,
                onValueChange = { oldPassword = it },
                label = { Text(stringResource(R.string.old_password_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                visualTransformation = PasswordVisualTransformation()
            )

            OutlinedTextField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                label = { Text(stringResource(R.string.set_new_password_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                visualTransformation = PasswordVisualTransformation()
            )
            Button(
                onClick = {
                    if (currentPassword.isNotEmpty() && oldPassword.isNotEmpty()) {
                        onUpdatePassword(oldPassword, currentPassword)
                        oldPassword = ""
                        currentPassword = ""
                    } else {
                        Toast.makeText(context, context.getString(R.string.enter_both_passwords_error), Toast.LENGTH_SHORT).show()
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text("Update password", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
            }
        }

        val bottomShape = orionSegmentedShape(1, 2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(bottomShape)
                .background(colors.container)
                .clickable {
                    val next = !biometricEnabled
                    biometricEnabled = next
                    prefs.edit().putBoolean("lock_biometric_enabled", next).apply()
                    onSetBiometric(next)
                }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.enable_fingerprint_access), fontFamily = LocalAppFont.current, fontSize = 14.5.sp, color = colors.text, modifier = Modifier.weight(1f))
            ExpressiveSwitch(
                checked = biometricEnabled,
                onCheckedChange = {
                    biometricEnabled = it
                    prefs.edit().putBoolean("lock_biometric_enabled", it).apply()
                    onSetBiometric(it)
                }
            )
        }
    }
}

@Composable
fun ModeButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    cornerRoundness: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OrionChoicePill(
        selected = isActive,
        label = label,
        icon = icon,
        onClick = onClick,
        modifier = modifier
    )
}

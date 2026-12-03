package com.ripple.filemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ripple.filemanager.FileItem
import com.ripple.filemanager.R
import com.ripple.filemanager.ui.expressive.ExpressiveTheme
import com.ripple.filemanager.ui.expressive.ExpressiveTokens
import com.ripple.filemanager.ui.expressive.OrionShapes
import com.ripple.filemanager.ui.expressive.OrionTonalIcon
import com.ripple.filemanager.ui.expressive.orionSegmentedShape
import com.ripple.filemanager.ui.expressive.orionSpringClick
import com.ripple.filemanager.ui.theme.LocalAppFont

@Composable
fun DetailsPane(
    file: FileItem?,
    cornerRoundness: Float,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ExpressiveTheme.colors
    Surface(
        modifier = modifier.fillMaxHeight(),
        color = colors.bg,
        contentColor = colors.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        stringResource(R.string.selected_item),
                        fontFamily = LocalAppFont.current,
                        fontSize = 12.sp,
                        color = colors.muted
                    )
                    Text(
                        stringResource(R.string.details_title),
                        fontFamily = LocalAppFont.current,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .orionSpringClick(CircleShape, onClick = onClose)
                        .background(colors.card, CircleShape)
                        .border(1.dp, colors.line.copy(alpha = colors.lineAlpha), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_details), tint = colors.text, modifier = Modifier.size(18.dp))
                }
            }

            if (file != null) {
                val previewShape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(previewShape)
                        .background(colors.container)
                        .border(1.dp, colors.line.copy(alpha = colors.lineAlpha), previewShape)
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FileShapeIcon(file.type, name = file.name, size = 76, path = file.path, thumbnailLink = file.thumbnailLink)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            file.name,
                            fontFamily = LocalAppFont.current,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.text,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            stringResource(R.string.file_size_and_date, file.size, file.changed),
                            fontFamily = LocalAppFont.current,
                            fontSize = 12.5.sp,
                            color = colors.muted
                        )
                    }
                }

                val rows = listOf(
                    "Type" to file.type,
                    "Owner" to file.owner,
                    "Location" to file.path,
                    "Modified" to file.changed
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    rows.forEachIndexed { idx, (label, value) ->
                        val shape = orionSegmentedShape(idx, rows.size)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(colors.container)
                                .border(0.5.dp, colors.line.copy(alpha = colors.lineAlpha * 0.6f), shape)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            InfoRow(label, value)
                        }
                    }
                }

                Text(
                    stringResource(R.string.activity_label),
                    fontFamily = LocalAppFont.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    ActivityItem("Shared", "with Design Team yesterday.", index = 0, total = 3)
                    ActivityItem("Moved", "from Downloads last week.", index = 1, total = 3)
                    ActivityItem("Synced", "to Drive 4 minutes ago.", index = 2, total = 3)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    val colors = ExpressiveTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            fontFamily = LocalAppFont.current,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = colors.muted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            value,
            fontFamily = LocalAppFont.current,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ActivityItem(action: String, desc: String, index: Int = 0, total: Int = 1) {
    val colors = ExpressiveTheme.colors
    val shape = orionSegmentedShape(index, total)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.container)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OrionTonalIcon(
            icon = Icons.Outlined.History,
            accent = ExpressiveTokens.OrionTeal,
            size = 28.dp,
            shape = OrionShapes.Cookie6Shape
        )
        Text(
            action,
            fontFamily = LocalAppFont.current,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp,
            color = colors.text
        )
        Text(
            desc,
            fontFamily = LocalAppFont.current,
            fontSize = 12.sp,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

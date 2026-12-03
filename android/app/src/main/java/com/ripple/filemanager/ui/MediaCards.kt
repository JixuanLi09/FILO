package com.ripple.filemanager.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.ripple.filemanager.FileItem
import com.ripple.filemanager.ui.expressive.ExpressiveTheme
import com.ripple.filemanager.ui.expressive.ExpressiveTokens
import com.ripple.filemanager.ui.expressive.OrionShapes
import com.ripple.filemanager.ui.expressive.OrionSheetTitle
import com.ripple.filemanager.ui.expressive.OrionTonalIcon
import com.ripple.filemanager.ui.expressive.orionTonal
import com.ripple.filemanager.ui.expressive.pressScale
import com.ripple.filemanager.ui.theme.LocalAppFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Immutable
data class MediaFileUiModel(
    val id: Int,
    val path: String,
    val title: String,
    val episodeTrackName: String?,
    val releaseTag: String?,
    val size: String,
    val date: String,
    val duration: String?,
    val extension: String,
    val mediaType: String,
    val thumbnailLink: String?,
    val isPinned: Boolean,
    val isLocked: Boolean,
    val originalFullName: String
)

fun FileItem.toMediaFileUiModel(): MediaFileUiModel {
    val extension = this.name.substringAfterLast('.', "")
    val nameWithoutExt = this.name.substringBeforeLast('.')

    val epRegex = Regex("""(S\d+E\d+|E\d+|Track\s*\d+)""", RegexOption.IGNORE_CASE)
    val epMatch = epRegex.find(nameWithoutExt)

    val tagRegex = Regex("""(\[.*?\]|\(.*?\)|1080p|720p|4K|WEB-DL|BluRay)""", RegexOption.IGNORE_CASE)
    val tagMatches = tagRegex.findAll(nameWithoutExt).toList()

    val episode = epMatch?.value
    val releaseTag = if (tagMatches.isNotEmpty()) tagMatches.joinToString(" ") { it.value } else null

    var title = nameWithoutExt
    epMatch?.let { title = title.replace(it.value, "") }
    tagMatches.forEach { title = title.replace(it.value, "") }
    title = title.replace(Regex("""[-_.]+"""), " ").trim()
    if (title.isEmpty()) title = nameWithoutExt

    return MediaFileUiModel(
        id = this.id,
        path = this.path,
        title = title,
        episodeTrackName = episode,
        releaseTag = releaseTag,
        size = this.size,
        date = this.changed,
        duration = this.duration,
        extension = extension.uppercase(),
        mediaType = this.type,
        thumbnailLink = this.thumbnailLink,
        isPinned = this.isPinned,
        isLocked = this.isLocked,
        originalFullName = this.name
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaFileListCard(
    file: MediaFileUiModel,
    isSelected: Boolean = false,
    imageLoader: coil.ImageLoader,
    cornerRoundness: Float,
    modifier: Modifier = Modifier,
    onExpandFullName: (MediaFileUiModel) -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPinClick: () -> Unit,
    onLockClick: () -> Unit,
    onUnlockClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val colors = ExpressiveTheme.colors
    val accent = ExpressiveTokens.categorySemantic(file.mediaType)
    val (_, accentFg) = orionTonal(accent)
    val outerShape = RoundedCornerShape(22.dp)
    val thumbShape = RoundedCornerShape(14.dp)

    val bgColor = if (isSelected) colors.accent.copy(alpha = 0.14f) else colors.container
    val borderColor = if (isSelected) colors.accent else colors.line.copy(alpha = colors.lineAlpha)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .pressScale(pressedScale = 0.98f)
            .clip(outerShape)
            .background(bgColor)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, outerShape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isAudio = file.mediaType == "audio"
            val isVideo = file.mediaType == "video"

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(if (isAudio) OrionShapes.Cookie9Shape else thumbShape)
                    .background(if (isAudio) orionTonal(accent).first else colors.card),
                contentAlignment = Alignment.Center
            ) {
                if (!isAudio) {
                    val context = LocalContext.current
                    val requestBuilder = remember(file.path) {
                        ImageRequest.Builder(context)
                            .data(file.thumbnailLink ?: File(file.path))
                            .apply {
                                if (isVideo) {
                                    videoFrameMillis(1000)
                                }
                            }
                            .build()
                    }

                    AsyncImage(
                        model = requestBuilder,
                        imageLoader = imageLoader,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                if (isVideo || isAudio) {
                    Icon(
                        imageVector = if (isVideo) Icons.Filled.PlayArrow else Icons.Filled.MusicNote,
                        contentDescription = "Play",
                        tint = if (isAudio) accentFg else Color.White,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isAudio) Color.Transparent else Color.Black.copy(alpha = 0.45f))
                            .padding(4.dp)
                    )
                }

                if (file.duration != null && file.duration.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                            .clip(CircleShape)
                            .background(colors.container.copy(alpha = 0.88f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = file.duration,
                            fontFamily = LocalAppFont.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 8.5.sp,
                            color = colors.text
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = file.title,
                    fontFamily = LocalAppFont.current,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.text,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (file.episodeTrackName != null) {
                    Text(
                        text = file.episodeTrackName,
                        fontFamily = LocalAppFont.current,
                        fontWeight = FontWeight.Medium,
                        color = accentFg,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (file.releaseTag != null) {
                    Text(
                        text = file.releaseTag,
                        fontFamily = LocalAppFont.current,
                        color = colors.muted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onExpandFullName(file) }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = file.size,
                        fontFamily = LocalAppFont.current,
                        color = colors.muted,
                        fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.card)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = file.date,
                            fontFamily = LocalAppFont.current,
                            fontWeight = FontWeight.Medium,
                            color = colors.muted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More",
                        tint = colors.muted
                    )
                }
                if (showMenu) {
                    val density = LocalDensity.current
                    val yOffset = with(density) { (-40).dp.roundToPx() }
                    Popup(
                        alignment = Alignment.TopEnd,
                        offset = IntOffset(0, yOffset),
                        onDismissRequest = { showMenu = false },
                        properties = PopupProperties(focusable = true)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.container,
                            border = BorderStroke(1.dp, colors.line.copy(alpha = colors.lineAlpha)),
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { showMenu = false; onPinClick() }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        if (file.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = null,
                                        tint = if (file.isPinned) colors.accent else colors.text
                                    )
                                }
                                IconButton(
                                    onClick = { showMenu = false; if (file.isLocked) onUnlockClick() else onLockClick() },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        if (file.isLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = colors.text
                                    )
                                }
                                IconButton(onClick = { showMenu = false; onInfoClick() }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.text)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaFileGridCard(
    file: MediaFileUiModel,
    isSelected: Boolean = false,
    columns: Int,
    imageLoader: coil.ImageLoader,
    cornerRoundness: Float,
    modifier: Modifier = Modifier,
    onExpandFullName: (MediaFileUiModel) -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPinClick: () -> Unit,
    onLockClick: () -> Unit,
    onUnlockClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val colors = ExpressiveTheme.colors
    val accent = ExpressiveTokens.categorySemantic(file.mediaType)
    val (audioBg, audioFg) = orionTonal(accent)
    val outerShape = RoundedCornerShape(24.dp)

    val bgColor = if (isSelected) colors.accent.copy(alpha = 0.14f) else colors.container
    val borderColor = if (isSelected) colors.accent else colors.line.copy(alpha = colors.lineAlpha)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(pressedScale = 0.97f)
            .clip(outerShape)
            .background(bgColor)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, outerShape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Column {
            val isAudio = file.mediaType == "audio"
            val isVideo = file.mediaType == "video"

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(if (isAudio) audioBg else colors.card)
            ) {
                if (!isAudio) {
                    val context = LocalContext.current
                    val requestBuilder = remember(file.path) {
                        ImageRequest.Builder(context)
                            .data(file.thumbnailLink ?: File(file.path))
                            .apply {
                                if (isVideo) {
                                    videoFrameMillis(1000)
                                }
                            }
                            .build()
                    }

                    AsyncImage(
                        model = requestBuilder,
                        imageLoader = imageLoader,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                if (isVideo || isAudio) {
                    Icon(
                        imageVector = if (isVideo) Icons.Filled.PlayArrow else Icons.Filled.MusicNote,
                        contentDescription = "Play",
                        tint = if (isAudio) audioFg else Color.White,
                        modifier = Modifier
                            .size(if (columns == 4) 24.dp else 40.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(if (isAudio) Color.Transparent else Color.Black.copy(alpha = 0.45f))
                            .padding(if (columns == 4) 2.dp else 4.dp)
                    )
                }

                if (file.duration != null && file.duration.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(if (columns == 4) 4.dp else 8.dp)
                            .clip(CircleShape)
                            .background(colors.container.copy(alpha = 0.88f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = file.duration,
                            fontFamily = LocalAppFont.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (columns == 4) 7.5.sp else 9.5.sp,
                            color = colors.text
                        )
                    }
                }

                Box(modifier = Modifier.align(Alignment.TopEnd).padding(if (columns == 4) 4.dp else 6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colors.container.copy(alpha = 0.72f))
                            .clickable { showMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "More",
                            tint = colors.text,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (showMenu) {
                        val density = LocalDensity.current
                        val yOffset = with(density) { (-40).dp.roundToPx() }
                        Popup(
                            alignment = Alignment.TopEnd,
                            offset = IntOffset(0, yOffset),
                            onDismissRequest = { showMenu = false },
                            properties = PopupProperties(focusable = true)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.container,
                                border = BorderStroke(1.dp, colors.line.copy(alpha = colors.lineAlpha)),
                                shadowElevation = 6.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { showMenu = false; onPinClick() }, modifier = Modifier.size(36.dp)) {
                                        Icon(
                                            if (file.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                            contentDescription = null,
                                            tint = if (file.isPinned) colors.accent else colors.text
                                        )
                                    }
                                    IconButton(
                                        onClick = { showMenu = false; if (file.isLocked) onUnlockClick() else onLockClick() },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            if (file.isLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = colors.text
                                        )
                                    }
                                    IconButton(onClick = { showMenu = false; onInfoClick() }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.text)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = file.title,
                    fontFamily = LocalAppFont.current,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.text,
                    fontSize = if (columns == 4) 10.5.sp else 13.5.sp,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = if (columns == 4) 13.sp else 17.sp
                )

                if (columns < 4) {
                    Spacer(modifier = Modifier.height(3.dp))

                    if (file.episodeTrackName != null) {
                        Text(
                            text = file.episodeTrackName,
                            fontFamily = LocalAppFont.current,
                            fontWeight = FontWeight.Medium,
                            color = audioFg,
                            fontSize = if (columns == 3) 9.5.sp else 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = file.releaseTag ?: file.originalFullName,
                        fontFamily = LocalAppFont.current,
                        color = colors.muted,
                        fontSize = if (columns == 3) 9.sp else 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clickable { onExpandFullName(file) }
                            .padding(vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = file.size,
                        fontFamily = LocalAppFont.current,
                        color = colors.muted,
                        fontSize = if (columns == 4) 8.5.sp else 10.sp
                    )

                    if (columns < 4) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.card)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = file.date,
                                fontFamily = LocalAppFont.current,
                                fontWeight = FontWeight.Medium,
                                color = colors.muted,
                                fontSize = if (columns == 3) 8.sp else 9.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullFileNameSheet(
    file: MediaFileUiModel,
    cornerRoundness: Float,
    onDismiss: () -> Unit
) {
    val colors = ExpressiveTheme.colors
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    var showCopied by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.container,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(colors.muted.copy(alpha = 0.35f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OrionSheetTitle(
                title = "File Name",
                subtitle = "${file.size} · ${file.extension.ifEmpty { "FILE" }}",
                icon = Icons.Outlined.Description,
                accent = ExpressiveTokens.categorySemantic(file.mediaType)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .border(1.dp, colors.line.copy(alpha = colors.lineAlpha), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = file.originalFullName,
                        fontFamily = LocalAppFont.current,
                        color = colors.text,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(file.originalFullName))
                    showCopied = true
                    coroutineScope.launch {
                        delay(1400)
                        showCopied = false
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.ink
                ),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(48.dp)
            ) {
                AnimatedContent(
                    targetState = showCopied,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "copy_btn"
                ) { copied ->
                    if (copied) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Copied!", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Copy Full Name", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

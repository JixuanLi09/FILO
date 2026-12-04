package com.filo.filemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.filo.filemanager.IconShapeType
import com.filo.filemanager.R
import com.filo.filemanager.ui.expressive.IconShapes
import java.io.File

@Composable
fun FileShapeIcon(
    type: String,
    name: String = "",
    size: Int,
    path: String = "",
    iconShape: IconShapeType = IconShapeType.COOKIE,
    duration: String? = null,
    thumbnailLink: String? = null
) {
    val shapeData = getShapeData(type, name, iconShape)
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(shapeData.bgColor, shapeData.shape)
            .clip(shapeData.shape),
        contentAlignment = Alignment.Center
    ) {
        val isMediaOrDoc = type == "image" ||
            type == "video" ||
            type == "doc" ||
            listOf(".txt", ".json", ".md", ".csv", ".xml", ".log", ".kt", ".java", ".py", ".html")
                .any { name.endsWith(it, ignoreCase = true) }

        if (isMediaOrDoc && path.isNotEmpty()) {
            val context = LocalContext.current
            Box(modifier = Modifier.fillMaxSize()) {
                val requestBuilder = ImageRequest.Builder(context)
                    .data(thumbnailLink ?: File(path))
                if (type == "video") {
                    requestBuilder.videoFrameMillis(1000)
                }

                AsyncImage(
                    model = requestBuilder.build(),
                    contentDescription = name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (type == "video") {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.play),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size((size * 0.4).dp),
                        tint = Color.White
                    )
                    if (duration != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = duration,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        } else {
            Icon(
                shapeData.icon,
                contentDescription = type,
                tint = shapeData.iconColor,
                modifier = Modifier.size((size * 0.4).dp)
            )
        }
    }
}

@Immutable
data class ShapeData(
    val shape: Shape,
    val bgColor: Color,
    val iconColor: Color,
    val icon: ImageVector
)

fun getCustomShape(type: IconShapeType): Shape = IconShapes.forType(type)

@Composable
fun getShapeData(
    type: String,
    name: String,
    iconShape: IconShapeType = IconShapeType.COOKIE
): ShapeData {
    val finalShape = getCustomShape(iconShape)

    return when (type) {
        "folder" -> {
            val icon = when {
                name.contains("movie", ignoreCase = true) || name.contains("video", ignoreCase = true) -> Icons.Default.PlayArrow
                name.contains("music", ignoreCase = true) || name.contains("audio", ignoreCase = true) -> Icons.Default.MusicNote
                name.contains("picture", ignoreCase = true) || name.contains("image", ignoreCase = true) -> Icons.Default.Photo
                name.contains("notification", ignoreCase = true) -> Icons.Default.Notifications
                name.contains("podcast", ignoreCase = true) -> Icons.Default.Podcasts
                name.contains("recording", ignoreCase = true) || name.contains("voice", ignoreCase = true) -> Icons.Default.Mic
                else -> Icons.Outlined.Folder
            }
            ShapeData(finalShape, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, icon)
        }
        "image" -> ShapeData(finalShape, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, Icons.Outlined.Image)
        "video" -> ShapeData(finalShape, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Icons.Outlined.VideoFile)
        "audio" -> ShapeData(finalShape, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Icons.Outlined.Audiotrack)
        "doc" -> ShapeData(finalShape, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, Icons.Outlined.Description)
        "archive" -> ShapeData(finalShape, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Icons.Outlined.Inventory2)
        "apk" -> ShapeData(finalShape, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, Icons.Outlined.Android)
        else -> ShapeData(finalShape, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Icons.Outlined.Folder)
    }
}

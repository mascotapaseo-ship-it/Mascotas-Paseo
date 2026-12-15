package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.ui.theme.LocalPaseaColors

@Composable
fun PaseaCard(
    modifier: Modifier = Modifier,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val sem = LocalPaseaColors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentBorder ?: sem.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun BannerStrip(
    title: String,
    subtitle: String,
    isAdminAccent: Boolean = false,
    actionLabel: String? = null,
    actionTag: String = "banner_action",
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val accent = if (isAdminAccent) sem.sun else MaterialTheme.colorScheme.primary
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, sem.line),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.08f), Color.Transparent)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(64.dp)
                    .background(accent)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = sem.inkMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (actionLabel != null && onAction != null) {
                    Spacer(Modifier.width(10.dp))
                    OutlinedButton(
                        onClick = onAction,
                        modifier = Modifier.testTag(actionTag),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(actionLabel, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

enum class BadgeTone { NEUTRAL, OK, LIVE, WARN, DANGER, SUN }

@Composable
fun StatusBadge(
    text: String,
    tone: BadgeTone = BadgeTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val (bg, fg) = when (tone) {
        BadgeTone.OK, BadgeTone.LIVE -> sem.okBg to sem.ok
        BadgeTone.WARN -> sem.warnBg to sem.warn
        BadgeTone.DANGER -> sem.dangerBg to sem.danger
        BadgeTone.SUN -> sem.sunBg to sem.sunInk
        BadgeTone.NEUTRAL -> sem.surfaceElevated to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bg,
        border = if (tone != BadgeTone.NEUTRAL) BorderStroke(1.dp, fg.copy(alpha = 0.28f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (tone == BadgeTone.LIVE) {
                val inf = rememberInfiniteTransition(label = "live_dot")
                val pulse by inf.animateFloat(
                    initialValue = 0.7f,
                    targetValue = 1.2f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(900),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot_scale"
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(fg)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun KpiTile(
    label: String,
    value: String,
    sub: String,
    accentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, sem.line)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = sem.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DateBadgeBox(dateYmd: String, modifier: Modifier = Modifier) {
    val sem = LocalPaseaColors.current
    val cal = remember(dateYmd) { PaseaFormat.parseYmd(dateYmd) }
    val dayNum = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val monthShort = PaseaCatalog.MONTHS[cal.get(java.util.Calendar.MONTH)].take(3).uppercase()
    Surface(
        modifier = modifier.size(width = 48.dp, height = 50.dp),
        shape = RoundedCornerShape(10.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, sem.line)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayNum.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = monthShort,
                style = MaterialTheme.typography.labelSmall,
                color = sem.inkMuted,
                fontSize = 10.sp
            )
        }
    }
}

private fun parseColorSafe(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Throwable) {
        fallback
    }
}

private fun decodeDataImage(dataUri: String): ImageBitmap? {
    val marker = "base64,"
    val idx = dataUri.indexOf(marker)
    if (idx < 0) return null
    return try {
        val raw = Base64.decode(dataUri.substring(idx + marker.length), Base64.DEFAULT)
        BitmapFactory.decodeByteArray(raw, 0, raw.size)?.asImageBitmap()
    } catch (_: Throwable) {
        null
    }
}

@Composable
fun SmartPhotoContent(
    src: String,
    fallbackText: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val sem = LocalPaseaColors.current
    when {
        src.startsWith("demo://") -> {
            val parts = src.removePrefix("demo://").split("|")
            val emoji = parts.getOrNull(0) ?: "🐾"
            val c1 = parseColorSafe(parts.getOrNull(1) ?: "#0B5D75", primary)
            val c2 = parseColorSafe(parts.getOrNull(2) ?: "#0E8FA8", sem.seaGradientEnd)
            Box(
                modifier = modifier.background(Brush.linearGradient(listOf(c1, c2))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 24.sp)
            }
        }
        src.startsWith("data:image/") -> {
            val bmp = remember(src) { decodeDataImage(src) }
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            } else {
                InitialAvatarBox(fallbackText, modifier)
            }
        }
        src.startsWith("http://") || src.startsWith("https://") || src.startsWith("content://") -> {
            AsyncImage(
                model = src,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        else -> {
            InitialAvatarBox(fallbackText, modifier)
        }
    }
}

@Composable
private fun InitialAvatarBox(text: String, modifier: Modifier = Modifier) {
    val sem = LocalPaseaColors.current
    val initial = text.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "🐾"
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, sem.seaGradientEnd))
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SmartAvatar(
    src: String,
    fallbackName: String,
    size: Dp = 46.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    SmartPhotoContent(
        src = src,
        fallbackText = fallbackName,
        contentDescription = contentDescription ?: "Foto de $fallbackName",
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, sem.line, CircleShape)
    )
}

@Composable
fun PhotoPickerRow(
    photoSrc: String,
    fallbackEmoji: String,
    allowCamera: Boolean = true,
    onPhotoChanged: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bmp = BitmapFactory.decodeStream(stream)
                if (bmp != null) {
                    onPhotoChanged(PaseaFormat.encodeBitmapToDataUri(bmp))
                } else {
                    onError("No se pudo leer esa imagen.")
                }
            }
        } catch (_: Throwable) {
            onError("No se pudo procesar la foto seleccionada.")
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            onPhotoChanged(PaseaFormat.encodeBitmapToDataUri(bmp))
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SmartAvatar(
            src = photoSrc,
            fallbackName = fallbackEmoji,
            size = 66.dp,
            contentDescription = "Vista previa de foto"
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (allowCamera) {
                    OutlinedButton(
                        onClick = { cameraLauncher.launch(null) },
                        modifier = Modifier.testTag("photo_camera_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cámara", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("photo_gallery_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Galería", style = MaterialTheme.typography.labelMedium)
                }
            }
            if (photoSrc.isNotBlank()) {
                val sem = LocalPaseaColors.current
                OutlinedButton(
                    onClick = { onPhotoChanged("") },
                    modifier = Modifier.testTag("photo_clear_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = sem.danger),
                    border = BorderStroke(1.dp, sem.danger.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Quitar foto", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun ZoneSelectorField(
    selectedZone: String,
    onZoneSelected: (String) -> Unit,
    label: String = "Ciudad y zona",
    testTag: String = "zone_selector",
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val sem = LocalPaseaColors.current
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedZone,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = "Seleccionar zona") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.86f)
        ) {
            PaseaCatalog.CITIES.forEachIndexed { idx, group ->
                if (idx > 0) HorizontalDivider(color = sem.line)
                Text(
                    text = group.group.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
                group.zones.forEach { zone ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = zone,
                                fontWeight = if (zone == selectedZone) FontWeight.Bold else FontWeight.Normal,
                                color = if (zone == selectedZone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            onZoneSelected(zone)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

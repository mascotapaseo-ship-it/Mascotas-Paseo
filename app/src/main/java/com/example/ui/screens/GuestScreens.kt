package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ClientTab
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.data.TrackPoint
import com.example.ui.components.BadgeTone
import com.example.ui.components.BannerStrip
import com.example.ui.components.KpiTile
import com.example.ui.components.PaseaCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.WalkerTrustBadges
import com.example.ui.theme.LocalPaseaColors
import kotlin.math.abs
import kotlin.math.floor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuestPetPreviewScreen(
    onRequestSignInForPet: () -> Unit,
    onViewPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BannerStrip(
            title = "Perfil de tu mascota",
            subtitle = "Explora cómo personalizamos cada paseo según su raza, tamaño y cuidados."
        )

        PaseaCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Registra a tu perro en 1 minuto", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Asignamos automáticamente un paseador verificado en tu barrio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuestFeatureRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Paseador fijo y certificado por zona",
                    description = "Con antecedentes policiales verificados y formación en primeros auxilios caninos."
                )
                GuestFeatureRow(
                    icon = Icons.Rounded.LocationOn,
                    title = "Recogida en tu dirección",
                    description = "Indica dirección exacta, teléfono de contacto y recomendaciones de cuidado."
                )
                GuestFeatureRow(
                    icon = Icons.Rounded.CameraAlt,
                    title = "Foto y chat directo",
                    description = "Recibe fotos de cada salida y conversa directo con el paseador asignado."
                )
            }

            Spacer(Modifier.height(14.dp))
            Text("Insignias visibles en cada paseador", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            WalkerTrustBadges(
                policeVerified = true,
                canineFirstAidCertified = true,
                compact = false
            )

            Spacer(Modifier.height(14.dp))
            Text("Ciudades disponibles", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PaseaCatalog.CITIES.forEach { group ->
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = sem.surfaceElevated,
                        border = BorderStroke(1.dp, sem.line)
                    ) {
                        Text(
                            text = group.group,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onRequestSignInForPet,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 14.dp),
                    modifier = Modifier.weight(1f).testTag("guest_pet_sign_in_btn")
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Registrar con Google", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onViewPlans,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
                    modifier = Modifier.testTag("guest_pet_plans_btn")
                ) {
                    Text("Ver planes")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuestWalksPreviewScreen(
    onRequestSignInForWalks: () -> Unit,
    onViewPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BannerStrip(
            title = "Agenda de paseos",
            subtitle = "Programa paseos individuales o repite el mismo horario por 4 semanas."
        )

        PaseaCard {
            Text("Cómo pedir tu servicio", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuestStepTile(
                    step = 1,
                    title = "Elige tu plan mensual o trimestral",
                    subtitle = "Desde ${PaseaFormat.cop(PaseaCatalog.PLANS.first().price)} al mes"
                )
                GuestStepTile(
                    step = 2,
                    title = "Inicia sesión con Google",
                    subtitle = "Para guardar tu mascota y tus reservas"
                )
                GuestStepTile(
                    step = 3,
                    title = "Agenda fecha y horario",
                    subtitle = "Reprogramación flexible y calificación por paseo"
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text("Horarios disponibles todos los días", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaseaCatalog.SLOTS.forEach { slot ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = sem.surfaceElevated,
                        border = BorderStroke(1.dp, sem.line)
                    ) {
                        Text(
                            text = slot.label,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onRequestSignInForWalks,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 14.dp),
                    modifier = Modifier.weight(1f).testTag("guest_walks_sign_in_btn")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Agendar con Google", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onViewPlans,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
                    modifier = Modifier.testTag("guest_walks_plans_btn")
                ) {
                    Text("Elegir plan")
                }
            }
        }
    }
}

@Composable
fun GuestTrackingPreviewScreen(
    onRequestSignInForTracking: () -> Unit,
    onNavigateTab: (ClientTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val primary = MaterialTheme.colorScheme.primary
    val previewRoute = remember {
        listOf(
            TrackPoint(50f, 82f),
            TrackPoint(34f, 68f),
            TrackPoint(22f, 44f),
            TrackPoint(26f, 22f),
            TrackPoint(48f, 16f),
            TrackPoint(72f, 26f),
            TrackPoint(78f, 48f),
            TrackPoint(64f, 70f),
            TrackPoint(50f, 82f)
        )
    }
    val previewTransition = rememberInfiniteTransition(label = "guest_walk_preview")
    val progress by previewTransition.animateFloat(
        initialValue = 0f,
        targetValue = (previewRoute.size - 1).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "guest_walk_progress"
    )
    val segIdx = floor(progress).toInt().coerceIn(0, previewRoute.size - 2)
    val frac = (progress - segIdx).coerceIn(0f, 1f)
    val segStart = previewRoute[segIdx]
    val segEnd = previewRoute[segIdx + 1]
    val dogX = segStart.x + (segEnd.x - segStart.x) * frac
    val dogY = segStart.y + (segEnd.y - segStart.y) * frac
    val dx = segEnd.x - segStart.x
    val facingRight = if (abs(dx) > 0.5f) dx >= 0f else segIdx in 2..5

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PaseaCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Rastreo GPS en vivo", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Así ves el recorrido, tiempo y fotos de tu perro durante cada salida.",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted
                    )
                }
                StatusBadge("Vista previa", BadgeTone.LIVE)
            }

            Spacer(Modifier.height(12.dp))
            LiveWalkMapView(
                route = previewRoute,
                completedWaypointIdx = segIdx,
                dogX = dogX,
                dogY = dogY,
                facingRight = facingRight,
                petLabel = "Rocky",
                homeLabel = "CASA · Vista previa",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiTile(label = "Distancia", value = "1,45", sub = "km promedio", accentColor = primary, modifier = Modifier.weight(1f))
                KpiTile(label = "Duración", value = "30 min", sub = "por paseo", accentColor = sem.sun, modifier = Modifier.weight(1f))
                KpiTile(label = "Reporte", value = "Foto", sub = "al instante", accentColor = sem.ok, modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onRequestSignInForTracking,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 14.dp),
                    modifier = Modifier.weight(1f).testTag("guest_tracking_sign_in_btn")
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Activar con Google", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onNavigateTab(ClientTab.PLANES) },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
                    modifier = Modifier.testTag("guest_tracking_plans_btn")
                ) {
                    Text("Ver planes")
                }
            }
        }
    }
}

@Composable
private fun GuestFeatureRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    val sem = LocalPaseaColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, sem.line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(description, style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
            }
        }
    }
}

@Composable
private fun GuestStepTile(step: Int, title: String, subtitle: String) {
    val sem = LocalPaseaColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, sem.line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    step.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
            }
        }
    }
}

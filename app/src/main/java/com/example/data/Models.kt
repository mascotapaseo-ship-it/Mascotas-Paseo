package com.example.data

import android.graphics.Bitmap
import android.util.Base64
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Keep
@IgnoreExtraProperties
data class UserWorkspace(
    @DocumentId val id: String = "",
    val userId: String = "",
    val theme: String = "light",
    val plan: String? = null,
    val cycle: Long = 1L,
    val startedAt: String? = null,
    val brandName: String = "PaseaCosta",
    val whatsapp: String = "573000000000",
    val adminPin: String = "2398",
    val seeded: Boolean = false,
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Pet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mine: Boolean = false,
    val name: String = "",
    val breed: String = "",
    val size: String = "",
    val age: String = "",
    val ownerName: String = "Cliente",
    val phone: String = "",
    val email: String = "",
    val city: String = "",
    val zone: String = "",
    val address: String = "",
    val notes: String = "",
    val photo: String = "",
    val plan: String? = null,
    val cycle: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Employee(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val photo: String = "",
    val city: String = "",
    val zones: List<String> = emptyList(),
    val status: String = "active",
    val rating: Double = 5.0,
    val walksDone: Long = 0L,
    val notes: String = "",
    val policeVerified: Boolean = true,
    val canineFirstAidCertified: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalkPhoto(
    val id: String = "",
    val src: String = "",
    val at: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class Walk(
    @DocumentId val id: String = "",
    val userId: String = "",
    val petId: String = "",
    val date: String = "",
    val slot: String = "m1",
    val walkerId: String? = null,
    val status: String = "scheduled",
    val photos: List<WalkPhoto> = emptyList(),
    val notes: String = "",
    val rating: Long = 0L,
    val trackIdx: Long = 0L,
    val distance: Double = 0.0,
    val startedAtMs: Long? = null,
    val finishedAtMs: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val text: String = "",
    val atMs: Long = 0L,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = "walker",
    val text: String = "",
    val atMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PlanSpec(
    val id: String,
    val name: String,
    val walks: Int,
    val price: Long,
    val per: String,
    val top: Boolean = false,
    val features: List<String>
)

data class CityGroup(val group: String, val zones: List<String>)
data class WalkSlot(val id: String, val label: String)
data class Testimonial(val name: String, val city: String, val stars: Int, val text: String)
data class FaqItem(val question: String, val answer: String)
data class TrackPoint(val x: Float, val y: Float)

enum class CloudSyncStatus {
    SYNCED,
    SYNCING,
    OFFLINE_CACHE
}

data class CloudSyncInfo(
    val status: CloudSyncStatus = CloudSyncStatus.SYNCED,
    val pendingCollections: Int = 0,
    val lastSyncedAtMs: Long = 0L
)

data class SyncSnapshot<T>(
    val data: T,
    val isFromCache: Boolean = false,
    val hasPendingWrites: Boolean = false
)

enum class ClientTab(val label: String) {
    PLANES("Planes"),
    MASCOTA("Mi mascota"),
    PASEOS("Mis paseos"),
    RASTREO("Rastreo")
}

enum class AdminTab(val label: String) {
    PANEL("Panel"),
    CLIENTES("Clientes"),
    EMPLEADOS("Empleados"),
    PASEOS("Paseos"),
    FOTOS("Fotos"),
    STATS("Estadísticas"),
    AVISOS("Avisos"),
    CONFIG("Configuración")
}

object PaseaCatalog {
    const val DEFAULT_PIN = "2398"

    val PLANS = listOf(
        PlanSpec(
            id = "basico",
            name = "Básico",
            walks = 8,
            price = 160_000L,
            per = "2 paseos / semana",
            features = listOf(
                "Paseador fijo asignado",
                "30 min por paseo",
                "Foto en cada paseo",
                "Chat con tu paseador"
            )
        ),
        PlanSpec(
            id = "estandar",
            name = "Estándar",
            walks = 12,
            price = 230_000L,
            per = "3 paseos / semana",
            top = true,
            features = listOf(
                "Paseador fijo asignado",
                "30 min por paseo",
                "Foto y nota en cada paseo",
                "Reprogramación gratis",
                "Soporte prioritario"
            )
        ),
        PlanSpec(
            id = "premium",
            name = "Premium",
            walks = 20,
            price = 380_000L,
            per = "Lunes a viernes",
            features = listOf(
                "Paseador fijo asignado",
                "30 min por paseo",
                "Foto y video en cada paseo",
                "Reprogramación prioritaria",
                "Cobertura de seguro",
                "Baño de patas al volver"
            )
        )
    )

    val CITIES = listOf(
        CityGroup(
            "Atlántico",
            listOf(
                "Barranquilla · Norte",
                "Barranquilla · Riomar",
                "Barranquilla · Centro",
                "Barranquilla · Ciudad Jardín",
                "Barranquilla · Sur",
                "Soledad · Centro",
                "Soledad · Ciudad Paraíso"
            )
        ),
        CityGroup(
            "Bogotá D.C.",
            listOf(
                "Bogotá · Chapinero",
                "Bogotá · Usaquén",
                "Bogotá · Suba",
                "Bogotá · Engativá",
                "Bogotá · Kennedy",
                "Bogotá · Fontibón",
                "Bogotá · Teusaquillo"
            )
        ),
        CityGroup(
            "Antioquia",
            listOf(
                "Medellín · El Poblado",
                "Medellín · Laureles",
                "Medellín · Belén",
                "Envigado · Centro",
                "Sabaneta · Centro",
                "Bello · Centro"
            )
        ),
        CityGroup(
            "Valle del Cauca",
            listOf(
                "Cali · Sur",
                "Cali · Norte",
                "Cali · Oeste",
                "Palmira · Centro"
            )
        ),
        CityGroup(
            "Bolívar",
            listOf(
                "Cartagena · Bocagrande",
                "Cartagena · Castillogrande",
                "Cartagena · Manga",
                "Cartagena · Getsemaní"
            )
        ),
        CityGroup(
            "Santander",
            listOf(
                "Bucaramanga · Cabecera",
                "Bucaramanga · Cañaveral",
                "Floridablanca · Centro",
                "Bucaramanga · Real de Minas"
            )
        ),
        CityGroup(
            "Risaralda",
            listOf(
                "Pereira · Pinares",
                "Pereira · Álamos",
                "Pereira · Circunvalar",
                "Dosquebradas · Centro"
            )
        )
    )

    val ALL_ZONES: List<String> = CITIES.flatMap { it.zones }

    val SIZES = listOf(
        "Pequeño (hasta 10 kg)",
        "Mediano (10 a 25 kg)",
        "Grande (más de 25 kg)"
    )

    val BREEDS = listOf(
        "Criollo", "Mestizo", "Labrador", "Golden Retriever", "French Poodle",
        "Bulldog francés", "Pastor alemán", "Pitbull", "Beagle", "Schnauzer",
        "Yorkshire", "Rottweiler", "Boxer", "Chihuahua", "Dogo"
    )

    val SLOTS = listOf(
        WalkSlot("m1", "6:00–7:00 a. m."),
        WalkSlot("m2", "7:00–8:00 a. m."),
        WalkSlot("m3", "9:00–10:00 a. m."),
        WalkSlot("t1", "4:00–5:00 p. m."),
        WalkSlot("t2", "5:00–6:00 p. m."),
        WalkSlot("t3", "6:00–7:00 p. m.")
    )

    val TESTIMONIALS = listOf(
        Testimonial("Marcela R.", "Bogotá · Chapinero", 5, "Mi perro espera al paseador en la puerta. Las fotos y el chat me dan tranquilidad todo el día."),
        Testimonial("Andrés G.", "Medellín · Laureles", 5, "Pagué el trimestral y me ahorré un 10 %. La reprogramación es muy fácil desde la app."),
        Testimonial("Paola V.", "Barranquilla · Riomar", 5, "Servicio costeño, serio y con buena atención. El paseador de Rocky es un amor.")
    )

    val FAQ = listOf(
        FaqItem("¿Cobran en toda Colombia?", "Sí. Cubrimos las zonas listadas en las principales ciudades del país. Si tu barrio no aparece, escríbenos por WhatsApp y lo revisamos."),
        FaqItem("¿Cómo funciona el cobro?", "Primer cobro al activar el plan y renovación automática cada mes o cada 3 meses. Puedes cancelar cuando quieras."),
        FaqItem("¿Los paseos no usados se acumulan?", "No. Cada mes recibes los paseos de tu plan. Si te quedan cortos, puedes cambiar a un plan mayor."),
        FaqItem("¿Puedo hablar con mi paseador?", "Sí. Desde la pestaña Mis paseos abres el chat y coordinas indicaciones, horarios o imprevistos."),
        FaqItem("¿Cómo verifican a los paseadores?", "Entrevista, verificación de antecedentes y un paseo de prueba acompañado antes de recibir mascotas."),
        FaqItem("¿Puedo calificar cada paseo?", "Sí. Al terminar cada paseo puedes dejar tu calificación con estrellas.")
    )

    val WALKER_REPLIES = listOf(
        "¡Listo, gracias por avisar!",
        "Perfecto, lo tengo en cuenta.",
        "Se portó excelente hoy.",
        "Mañana lo recojo a la hora acordada.",
        "Le llevo agua y su premio favorito.",
        "Cualquier novedad te escribo por aquí."
    )

    val MONTHS = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )
    val DAYS = listOf("domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado")
    val DAYS_SHORT = listOf("dom", "lun", "mar", "mié", "jue", "vie", "sáb")

    fun getPlan(id: String?): PlanSpec? = PLANS.firstOrNull { it.id == id }

    fun planMonthlyPrice(plan: PlanSpec, cycle: Long): Long =
        if (cycle == 3L) (plan.price * 0.9).roundToInt().toLong() else plan.price

    fun planMonthlyPriceFor(id: String?, cycle: Long): Long {
        val p = getPlan(id) ?: return 0L
        return planMonthlyPrice(p, cycle)
    }

    fun planBilledTotal(plan: PlanSpec, cycle: Long): Long =
        planMonthlyPrice(plan, cycle) * cycle

    fun planRevenueOf(pet: Pet): Long {
        val p = getPlan(pet.plan) ?: return 0L
        val m = planMonthlyPrice(p, pet.cycle)
        return m * if (pet.cycle == 3L) 3L else 1L
    }

    fun slotLabel(slotId: String): String =
        SLOTS.firstOrNull { it.id == slotId }?.label ?: slotId

    fun cityFromZone(zone: String): String {
        val idx = zone.indexOf(" · ")
        if (idx > 0) return zone.substring(0, idx)
        return CITIES.firstOrNull { g -> g.zones.contains(zone) }?.group ?: zone
    }

    fun departmentOfZone(zone: String): String {
        return CITIES.firstOrNull { g -> g.zones.contains(zone) }?.group ?: cityFromZone(zone)
    }
}

object PaseaFormat {
    private val copFormat = NumberFormat.getNumberInstance(Locale("es", "CO")).apply {
        maximumFractionDigits = 0
    }

    fun cop(amount: Long): String = "$" + copFormat.format(amount)

    fun cop(amount: Double): String = "$" + copFormat.format(amount.roundToInt())

    fun pad2(n: Int): String = n.toString().padStart(2, '0')

    fun ymd(cal: Calendar): String =
        "${cal.get(Calendar.YEAR)}-${pad2(cal.get(Calendar.MONTH) + 1)}-${pad2(cal.get(Calendar.DAY_OF_MONTH))}"

    fun todayYmd(): String = ymd(Calendar.getInstance())

    fun parseYmd(s: String): Calendar {
        val parts = s.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        return Calendar.getInstance().apply {
            clear()
            set(y, m, d)
        }
    }

    fun addDays(s: String, days: Int): String {
        val cal = parseYmd(s)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return ymd(cal)
    }

    fun addMonths(s: String, months: Int): String {
        val cal = parseYmd(s)
        val origDay = cal.get(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, months)
        val last = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, min(origDay, last))
        return ymd(cal)
    }

    fun monthKey(s: String): String = if (s.length >= 7) s.substring(0, 7) else s

    fun monthLabel(mk: String): String {
        val parts = mk.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 12)
        val nowY = Calendar.getInstance().get(Calendar.YEAR)
        val name = PaseaCatalog.MONTHS[m - 1]
        return if (y != nowY) "$name de $y" else name
    }

    fun fmtLong(s: String): String {
        val cal = parseYmd(s)
        val dow = PaseaCatalog.DAYS[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val mon = PaseaCatalog.MONTHS[cal.get(Calendar.MONTH)]
        val text = "$dow ${cal.get(Calendar.DAY_OF_MONTH)} de $mon"
        return text.replaceFirstChar { it.uppercaseChar() }
    }

    fun fmtFull(s: String): String {
        val cal = parseYmd(s)
        val mon = PaseaCatalog.MONTHS[cal.get(Calendar.MONTH)]
        return "${cal.get(Calendar.DAY_OF_MONTH)} de $mon de ${cal.get(Calendar.YEAR)}"
    }

    fun nextRenewal(start: String?, cycle: Long): String {
        val today = todayYmd()
        var d = addMonths(start ?: today, cycle.toInt().coerceAtLeast(1))
        var guard = 0
        while (d <= today && guard++ < 500) {
            d = addMonths(d, cycle.toInt().coerceAtLeast(1))
        }
        return d
    }

    fun timeAgo(tsMs: Long): String {
        val diff = max(0L, System.currentTimeMillis() - tsMs)
        val m = diff / 60_000L
        if (m < 1) return "ahora"
        if (m < 60) return "hace $m min"
        val h = m / 60L
        if (h < 24) return "hace $h h"
        val d = h / 24L
        return "hace $d d"
    }

    fun timeHm(tsMs: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = tsMs }
        return "${pad2(cal.get(Calendar.HOUR_OF_DAY))}:${pad2(cal.get(Calendar.MINUTE))}"
    }

    fun hashStr(s: String): Int {
        var h = 0
        for (ch in s) {
            h = h * 31 + ch.code
        }
        return h and 0x7FFFFFFF
    }

    fun autoAssignWalkerId(pet: Pet?, employees: List<Employee>): String? {
        if (pet == null) return null
        val eligible = employees.filter { emp ->
            emp.status == "active" && (
                emp.city.equals(pet.city, ignoreCase = true) ||
                    emp.city.equals(PaseaCatalog.departmentOfZone(pet.zone), ignoreCase = true) ||
                    emp.zones.contains(pet.zone)
                )
        }
        val pool = eligible.ifEmpty { employees.filter { it.status == "active" } }
        if (pool.isEmpty()) return null
        val idx = hashStr("${pet.name}|${pet.zone}") % pool.size
        return pool[idx].id
    }

    fun petRoute(pet: Pet?): List<TrackPoint> {
        val seed = hashStr((pet?.id ?: "x") + (pet?.zone ?: ""))
        val home = TrackPoint(50f, 86f)
        val pts = mutableListOf(home)
        val waypoints = listOf(
            home,
            TrackPoint(50f, 70f),
            TrackPoint(30f, 64f),
            TrackPoint(24f, 45f),
            TrackPoint(38f, 30f),
            TrackPoint(60f, 28f),
            TrackPoint(76f, 44f),
            TrackPoint(72f, 64f),
            TrackPoint(56f, 72f),
            home
        )
        for (i in 1 until waypoints.size) {
            val a = waypoints[i - 1]
            val b = waypoints[i]
            val segs = 4
            for (s in 1..segs) {
                val t = s.toFloat() / segs
                val shift = ((seed ushr ((i * 3 + s) % 24)) and 0xFF) / 255f - 0.5f
                val jitter = shift * 3f
                val x = (a.x + (b.x - a.x) * t + jitter).coerceIn(6f, 94f)
                val y = (a.y + (b.y - a.y) * t + jitter).coerceIn(6f, 94f)
                pts.add(TrackPoint(x, y))
            }
        }
        return pts
    }

    fun demoTag(emoji: String, color1Hex: String, color2Hex: String): String =
        "demo://$emoji|$color1Hex|$color2Hex"

    fun encodeBitmapToDataUri(bitmap: Bitmap, maxDim: Int = 360, quality: Int = 78): String {
        val ratio = min(
            maxDim.toFloat() / max(1, bitmap.width),
            maxDim.toFloat() / max(1, bitmap.height)
        ).coerceAtMost(1f)
        val w = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        val scaled = if (w != bitmap.width || h != bitmap.height) {
            Bitmap.createScaledBitmap(bitmap, w, h, true)
        } else {
            bitmap
        }
        var q = quality
        var bytes: ByteArray
        do {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, q, out)
            bytes = out.toByteArray()
            q -= 12
        } while (bytes.size > 95_000 && q >= 30)
        return "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}

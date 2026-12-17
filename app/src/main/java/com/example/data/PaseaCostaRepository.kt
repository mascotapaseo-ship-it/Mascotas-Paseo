package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID

class PaseaCostaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Usuario no autenticado.")
        }
        return uid
    }

    private suspend inline fun <T> safeCall(
        operationType: OperationType,
        path: String?,
        crossinline block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, operationType, path, auth)
            Result.failure(e)
        }
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun petsCol(uid: String) = userDoc(uid).collection("pets")
    private fun employeesCol(uid: String) = userDoc(uid).collection("employees")
    private fun walksCol(uid: String) = userDoc(uid).collection("walks")
    private fun notifsCol(uid: String) = userDoc(uid).collection("notifications")
    private fun chatCol(uid: String) = userDoc(uid).collection("chatMessages")

    fun observeWorkspace(uid: String): Flow<Result<SyncSnapshot<UserWorkspace?>>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Result.failure(IllegalStateException("Usuario no autenticado.")))
            close()
            return@callbackFlow
        }
        val reg = userDoc(uid).addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
            if (err != null) {
                if (auth.currentUser?.uid == uid) {
                    val msg = FirestoreErrorHandler.handleFirestoreError(
                        err, OperationType.GET, "users/$uid", auth
                    )
                    trySend(Result.failure(RuntimeException(msg, err)))
                }
                close()
                return@addSnapshotListener
            }
            val ws = if (snap != null && snap.exists()) {
                snap.toObject(UserWorkspace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }
            val meta = snap?.metadata
            trySend(
                Result.success(
                    SyncSnapshot(
                        data = ws,
                        isFromCache = meta?.isFromCache ?: false,
                        hasPendingWrites = meta?.hasPendingWrites() ?: false
                    )
                )
            )
        }
        awaitClose { reg.remove() }
    }

    fun observePets(uid: String): Flow<Result<SyncSnapshot<List<Pet>>>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Result.failure(IllegalStateException("Usuario no autenticado.")))
            close()
            return@callbackFlow
        }
        val reg = petsCol(uid).addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
            if (err != null) {
                if (auth.currentUser?.uid == uid) {
                    val msg = FirestoreErrorHandler.handleFirestoreError(
                        err, OperationType.LIST, "users/$uid/pets", auth
                    )
                    trySend(Result.failure(RuntimeException(msg, err)))
                }
                close()
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { doc ->
                doc.toObject(Pet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.orEmpty()
            val meta = snap?.metadata
            trySend(
                Result.success(
                    SyncSnapshot(
                        data = list,
                        isFromCache = meta?.isFromCache ?: false,
                        hasPendingWrites = meta?.hasPendingWrites() ?: false
                    )
                )
            )
        }
        awaitClose { reg.remove() }
    }

    fun observeEmployees(uid: String): Flow<Result<SyncSnapshot<List<Employee>>>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Result.failure(IllegalStateException("Usuario no autenticado.")))
            close()
            return@callbackFlow
        }
        val reg = employeesCol(uid).addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
            if (err != null) {
                if (auth.currentUser?.uid == uid) {
                    val msg = FirestoreErrorHandler.handleFirestoreError(
                        err, OperationType.LIST, "users/$uid/employees", auth
                    )
                    trySend(Result.failure(RuntimeException(msg, err)))
                }
                close()
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { doc ->
                doc.toObject(Employee::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.orEmpty()
            val meta = snap?.metadata
            trySend(
                Result.success(
                    SyncSnapshot(
                        data = list,
                        isFromCache = meta?.isFromCache ?: false,
                        hasPendingWrites = meta?.hasPendingWrites() ?: false
                    )
                )
            )
        }
        awaitClose { reg.remove() }
    }

    fun observeWalks(uid: String): Flow<Result<SyncSnapshot<List<Walk>>>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Result.failure(IllegalStateException("Usuario no autenticado.")))
            close()
            return@callbackFlow
        }
        val reg = walksCol(uid).addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
            if (err != null) {
                if (auth.currentUser?.uid == uid) {
                    val msg = FirestoreErrorHandler.handleFirestoreError(
                        err, OperationType.LIST, "users/$uid/walks", auth
                    )
                    trySend(Result.failure(RuntimeException(msg, err)))
                }
                close()
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { doc ->
                doc.toObject(Walk::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.orEmpty()
            val meta = snap?.metadata
            trySend(
                Result.success(
                    SyncSnapshot(
                        data = list,
                        isFromCache = meta?.isFromCache ?: false,
                        hasPendingWrites = meta?.hasPendingWrites() ?: false
                    )
                )
            )
        }
        awaitClose { reg.remove() }
    }

    fun observeNotifications(uid: String): Flow<Result<SyncSnapshot<List<AppNotification>>>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Result.failure(IllegalStateException("Usuario no autenticado.")))
            close()
            return@callbackFlow
        }
        val reg = notifsCol(uid)
            .orderBy("atMs", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    if (auth.currentUser?.uid == uid) {
                        val msg = FirestoreErrorHandler.handleFirestoreError(
                            err, OperationType.LIST, "users/$uid/notifications", auth
                        )
                        trySend(Result.failure(RuntimeException(msg, err)))
                    }
                    close()
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.orEmpty()
                val meta = snap?.metadata
                trySend(
                    Result.success(
                        SyncSnapshot(
                            data = list,
                            isFromCache = meta?.isFromCache ?: false,
                            hasPendingWrites = meta?.hasPendingWrites() ?: false
                        )
                    )
                )
            }
        awaitClose { reg.remove() }
    }

    fun observeChatMessages(uid: String): Flow<Result<SyncSnapshot<List<ChatMessage>>>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Result.failure(IllegalStateException("Usuario no autenticado.")))
            close()
            return@callbackFlow
        }
        val reg = chatCol(uid)
            .orderBy("atMs", Query.Direction.ASCENDING)
            .limit(40)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    if (auth.currentUser?.uid == uid) {
                        val msg = FirestoreErrorHandler.handleFirestoreError(
                            err, OperationType.LIST, "users/$uid/chatMessages", auth
                        )
                        trySend(Result.failure(RuntimeException(msg, err)))
                    }
                    close()
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.orEmpty()
                val meta = snap?.metadata
                trySend(
                    Result.success(
                        SyncSnapshot(
                            data = list,
                            isFromCache = meta?.isFromCache ?: false,
                            hasPendingWrites = meta?.hasPendingWrites() ?: false
                        )
                    )
                )
            }
        awaitClose { reg.remove() }
    }

    suspend fun syncPendingWrites(): Result<Unit> = safeCall(OperationType.WRITE, "users/${auth.currentUser?.uid}") {
        requireUid()
        db.waitForPendingWrites().awaitResult()
        Unit
    }

    suspend fun ensureSeeded(): Result<Unit> = safeCall(OperationType.WRITE, "users/${auth.currentUser?.uid}") {
        val uid = requireUid()
        val currentUser = auth.currentUser
        val authDisplayName = currentUser?.displayName?.trim().orEmpty().take(80)
        val authEmail = currentUser?.email?.trim().orEmpty().take(100)
        val authPhotoUrl = currentUser?.photoUrl?.toString()?.trim().orEmpty().take(300)

        val wsSnap = userDoc(uid).get().awaitResult()
        val existingEmployees = employeesCol(uid).limit(1).get().awaitResult()
        val alreadySeeded = wsSnap.exists() && (wsSnap.getBoolean("seeded") == true) && !existingEmployees.isEmpty

        if (alreadySeeded) {
            val profileUpdates = mutableMapOf<String, Any>()
            if (authDisplayName.isNotEmpty() && wsSnap.getString("displayName") != authDisplayName) {
                profileUpdates["displayName"] = authDisplayName
            }
            if (authEmail.isNotEmpty() && wsSnap.getString("email") != authEmail) {
                profileUpdates["email"] = authEmail
            }
            if (authPhotoUrl.isNotEmpty() && wsSnap.getString("photoUrl") != authPhotoUrl) {
                profileUpdates["photoUrl"] = authPhotoUrl
            }
            if (profileUpdates.isNotEmpty()) {
                profileUpdates["updatedAt"] = FieldValue.serverTimestamp()
                userDoc(uid).update(profileUpdates).awaitResult()
            }
            return@safeCall
        }

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val today = PaseaFormat.todayYmd()
        val batch = db.batch()

        if (!wsSnap.exists()) {
            val wsData = mapOf(
                "userId" to uid,
                "theme" to "light",
                "plan" to null,
                "cycle" to 1L,
                "startedAt" to null,
                "brandName" to "PaseaCosta",
                "whatsapp" to "573000000000",
                "adminPin" to PaseaCatalog.DEFAULT_PIN,
                "seeded" to true,
                "displayName" to authDisplayName,
                "email" to authEmail,
                "photoUrl" to authPhotoUrl,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(userDoc(uid), wsData)
        } else {
            val updates = mutableMapOf<String, Any>(
                "seeded" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (authDisplayName.isNotEmpty()) updates["displayName"] = authDisplayName
            if (authEmail.isNotEmpty()) updates["email"] = authEmail
            if (authPhotoUrl.isNotEmpty()) updates["photoUrl"] = authPhotoUrl
            batch.update(userDoc(uid), updates)
        }

        if (existingEmployees.isEmpty) {
            val seedEmployees = listOf(
                "e_carlos" to mapOf(
                    "userId" to uid,
                    "name" to "Carlos Mejía",
                    "phone" to "300 111 2233",
                    "photo" to PaseaFormat.demoTag("🧑", "#0B5D75", "#0E8FA8"),
                    "city" to "Atlántico",
                    "zones" to listOf("Barranquilla · Norte", "Barranquilla · Riomar"),
                    "status" to "active",
                    "rating" to 4.9,
                    "walksDone" to 156L,
                    "notes" to "",
                    "policeVerified" to true,
                    "canineFirstAidCertified" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "e_yuliana" to mapOf(
                    "userId" to uid,
                    "name" to "Yuliana Ramírez",
                    "phone" to "301 222 3344",
                    "photo" to PaseaFormat.demoTag("👩", "#0E8FA8", "#5CC3DE"),
                    "city" to "Bogotá D.C.",
                    "zones" to listOf("Bogotá · Chapinero", "Bogotá · Usaquén"),
                    "status" to "active",
                    "rating" to 4.8,
                    "walksDone" to 98L,
                    "notes" to "",
                    "policeVerified" to true,
                    "canineFirstAidCertified" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "e_andres" to mapOf(
                    "userId" to uid,
                    "name" to "Andrés Pérez",
                    "phone" to "302 333 4455",
                    "photo" to PaseaFormat.demoTag("🧔", "#047857", "#34D399"),
                    "city" to "Antioquia",
                    "zones" to listOf("Medellín · El Poblado", "Medellín · Laureles"),
                    "status" to "active",
                    "rating" to 4.7,
                    "walksDone" to 74L,
                    "notes" to "",
                    "policeVerified" to true,
                    "canineFirstAidCertified" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "e_daniela" to mapOf(
                    "userId" to uid,
                    "name" to "Daniela Torres",
                    "phone" to "303 444 5566",
                    "photo" to PaseaFormat.demoTag("👩‍🦰", "#B91C1C", "#F87171"),
                    "city" to "Valle del Cauca",
                    "zones" to listOf("Cali · Sur"),
                    "status" to "inactive",
                    "rating" to 4.6,
                    "walksDone" to 43L,
                    "notes" to "",
                    "policeVerified" to true,
                    "canineFirstAidCertified" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            seedEmployees.forEach { (id, data) ->
                batch.set(employeesCol(uid).document(id), data)
            }
        }

        val existingClients = petsCol(uid).whereEqualTo("mine", false).limit(1).get().awaitResult()
        if (existingClients.isEmpty) {
            val seedPets = listOf(
                "p_luna" to mapOf(
                    "userId" to uid,
                    "mine" to false,
                    "name" to "Luna",
                    "breed" to "Golden Retriever",
                    "size" to "Mediano (10 a 25 kg)",
                    "age" to "3",
                    "ownerName" to "Marcela Ruiz",
                    "phone" to "310 555 6666",
                    "email" to "marcela@example.com",
                    "city" to "Bogotá D.C.",
                    "zone" to "Bogotá · Chapinero",
                    "address" to "Cra 7 # 65-10, Apto 502",
                    "notes" to "Tímida con otros perros",
                    "photo" to PaseaFormat.demoTag("🐕", "#FEF3C7", "#F5A623"),
                    "plan" to "estandar",
                    "cycle" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "p_max" to mapOf(
                    "userId" to uid,
                    "mine" to false,
                    "name" to "Max",
                    "breed" to "Criollo",
                    "size" to "Grande (más de 25 kg)",
                    "age" to "5",
                    "ownerName" to "Andrés Gómez",
                    "phone" to "311 666 7777",
                    "email" to "andres@example.com",
                    "city" to "Antioquia",
                    "zone" to "Medellín · Laureles",
                    "address" to "Cl 45 # 42-15",
                    "notes" to "Tira del collar, usar arnés",
                    "photo" to PaseaFormat.demoTag("🦮", "#E0F2FE", "#0E8FA8"),
                    "plan" to "premium",
                    "cycle" to 3L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                "p_nala" to mapOf(
                    "userId" to uid,
                    "mine" to false,
                    "name" to "Nala",
                    "breed" to "French Poodle",
                    "size" to "Pequeño (hasta 10 kg)",
                    "age" to "2",
                    "ownerName" to "Paola Vargas",
                    "phone" to "312 777 8888",
                    "email" to "paola@example.com",
                    "city" to "Atlántico",
                    "zone" to "Barranquilla · Norte",
                    "address" to "Cra 54 # 72-20",
                    "notes" to "",
                    "photo" to PaseaFormat.demoTag("🐩", "#D1FAE5", "#34D399"),
                    "plan" to "basico",
                    "cycle" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            seedPets.forEach { (id, data) ->
                batch.set(petsCol(uid).document(id), data)
            }

            val existingWalks = walksCol(uid).limit(1).get().awaitResult()
            if (existingWalks.isEmpty) {
                val petWalkerPairs = listOf(
                    "p_luna" to "e_yuliana",
                    "p_max" to "e_andres",
                    "p_nala" to "e_carlos"
                )
                val emojis = listOf("🐕", "🐩", "🦴", "🐾", "🌳", "🏞️")
                val c1 = listOf("#FEF3C7", "#E0F2FE", "#D1FAE5")
                val c2 = listOf("#F5A623", "#0E8FA8", "#34D399")
                val ratings = listOf(5L, 5L, 4L, 5L, 5L, 4L, 5L, 5L, 4L, 5L)

                for (i in 1..10) {
                    val (petId, walkerId) = petWalkerPairs[i % petWalkerPairs.size]
                    val slotId = PaseaCatalog.SLOTS[i % PaseaCatalog.SLOTS.size].id
                    val walkData = mapOf(
                        "userId" to uid,
                        "petId" to petId,
                        "date" to PaseaFormat.addDays(today, -i),
                        "slot" to slotId,
                        "walkerId" to walkerId,
                        "status" to "done",
                        "photos" to listOf(
                            mapOf(
                                "id" to "ph_$i",
                                "src" to PaseaFormat.demoTag(
                                    emojis[i % emojis.size],
                                    c1[i % 3],
                                    c2[i % 3]
                                ),
                                "at" to (now - i * dayMs)
                            )
                        ),
                        "notes" to "",
                        "rating" to ratings[i % ratings.size],
                        "trackIdx" to 0L,
                        "distance" to 0.0,
                        "startedAtMs" to null,
                        "finishedAtMs" to null,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(walksCol(uid).document("w_demo_$i"), walkData)
                }

                for (i in 0..4) {
                    val (petId, walkerId) = petWalkerPairs[i % petWalkerPairs.size]
                    val slotId = PaseaCatalog.SLOTS[(i + 2) % PaseaCatalog.SLOTS.size].id
                    val walkData = mapOf(
                        "userId" to uid,
                        "petId" to petId,
                        "date" to PaseaFormat.addDays(today, i),
                        "slot" to slotId,
                        "walkerId" to walkerId,
                        "status" to "scheduled",
                        "photos" to emptyList<Map<String, Any>>(),
                        "notes" to "",
                        "rating" to 0L,
                        "trackIdx" to 0L,
                        "distance" to 0.0,
                        "startedAtMs" to null,
                        "finishedAtMs" to null,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(walksCol(uid).document("w_up_$i"), walkData)
                }
            }
        }

        batch.commit().awaitResult()
    }

    suspend fun updateWorkspaceFields(fields: Map<String, Any?>): Result<Unit> =
        safeCall(OperationType.UPDATE, "users/${auth.currentUser?.uid}") {
            val uid = requireUid()
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userDoc(uid).update(payload).awaitResult()
            Unit
        }

    suspend fun selectPlan(
        planId: String,
        cycle: Long,
        currentStartedAt: String?,
        myPetId: String?
    ): Result<Unit> = safeCall(OperationType.UPDATE, "users/${auth.currentUser?.uid}") {
        val uid = requireUid()
        val batch = db.batch()
        val start = currentStartedAt ?: PaseaFormat.todayYmd()
        batch.update(
            userDoc(uid),
            mapOf(
                "plan" to planId,
                "cycle" to cycle,
                "startedAt" to start,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (!myPetId.isNullOrBlank()) {
            batch.update(
                petsCol(uid).document(myPetId),
                mapOf(
                    "plan" to planId,
                    "cycle" to cycle,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().awaitResult()
        Unit
    }

    suspend fun savePet(petId: String?, pet: Pet): Result<String> =
        safeCall(OperationType.WRITE, "users/${auth.currentUser?.uid}/pets") {
            val uid = requireUid()
            val docId = petId?.takeIf { it.isNotBlank() } ?: "p_${UUID.randomUUID().toString().take(8)}"
            val ref = petsCol(uid).document(docId)
            if (petId.isNullOrBlank()) {
                val data = mapOf(
                    "userId" to uid,
                    "mine" to pet.mine,
                    "name" to pet.name.take(30),
                    "breed" to pet.breed.take(40),
                    "size" to pet.size.take(40),
                    "age" to pet.age.take(5),
                    "ownerName" to pet.ownerName.ifBlank { "Cliente" }.take(60),
                    "phone" to pet.phone.take(20),
                    "email" to pet.email.take(60),
                    "city" to pet.city.take(40),
                    "zone" to pet.zone.take(80),
                    "address" to pet.address.take(120),
                    "notes" to pet.notes.take(300),
                    "photo" to pet.photo.take(145_000),
                    "plan" to pet.plan,
                    "cycle" to pet.cycle,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(data).awaitResult()
            } else {
                val updates = mapOf(
                    "mine" to pet.mine,
                    "name" to pet.name.take(30),
                    "breed" to pet.breed.take(40),
                    "size" to pet.size.take(40),
                    "age" to pet.age.take(5),
                    "ownerName" to pet.ownerName.ifBlank { "Cliente" }.take(60),
                    "phone" to pet.phone.take(20),
                    "email" to pet.email.take(60),
                    "city" to pet.city.take(40),
                    "zone" to pet.zone.take(80),
                    "address" to pet.address.take(120),
                    "notes" to pet.notes.take(300),
                    "photo" to pet.photo.take(145_000),
                    "plan" to pet.plan,
                    "cycle" to pet.cycle,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).awaitResult()
            }
            docId
        }

    suspend fun saveEmployee(empId: String?, employee: Employee): Result<String> =
        safeCall(OperationType.WRITE, "users/${auth.currentUser?.uid}/employees") {
            val uid = requireUid()
            val docId = empId?.takeIf { it.isNotBlank() } ?: "e_${UUID.randomUUID().toString().take(8)}"
            val ref = employeesCol(uid).document(docId)
            if (empId.isNullOrBlank()) {
                val data = mapOf(
                    "userId" to uid,
                    "name" to employee.name.take(40),
                    "phone" to employee.phone.take(20),
                    "photo" to employee.photo.take(145_000),
                    "city" to employee.city.take(40),
                    "zones" to employee.zones.take(40),
                    "status" to employee.status,
                    "rating" to employee.rating.coerceIn(0.0, 5.0),
                    "walksDone" to employee.walksDone.coerceAtLeast(0L),
                    "notes" to employee.notes.take(200),
                    "policeVerified" to employee.policeVerified,
                    "canineFirstAidCertified" to employee.canineFirstAidCertified,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(data).awaitResult()
            } else {
                val updates = mapOf(
                    "name" to employee.name.take(40),
                    "phone" to employee.phone.take(20),
                    "photo" to employee.photo.take(145_000),
                    "city" to employee.city.take(40),
                    "zones" to employee.zones.take(40),
                    "status" to employee.status,
                    "rating" to employee.rating.coerceIn(0.0, 5.0),
                    "walksDone" to employee.walksDone.coerceAtLeast(0L),
                    "notes" to employee.notes.take(200),
                    "policeVerified" to employee.policeVerified,
                    "canineFirstAidCertified" to employee.canineFirstAidCertified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).awaitResult()
            }
            docId
        }

    suspend fun toggleEmployeeStatus(empId: String, nextStatus: String): Result<Unit> =
        safeCall(OperationType.UPDATE, "users/${auth.currentUser?.uid}/employees/$empId") {
            val uid = requireUid()
            require(empId.isNotBlank()) { "El identificador del empleado no puede estar vacío." }
            employeesCol(uid).document(empId).update(
                mapOf("status" to nextStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).awaitResult()
            Unit
        }

    suspend fun deletePet(petId: String): Result<Unit> =
        safeCall(OperationType.DELETE, "users/${auth.currentUser?.uid}/pets/$petId") {
            val uid = requireUid()
            require(petId.isNotBlank()) { "El identificador de la mascota no puede estar vacío." }
            petsCol(uid).document(petId).delete().awaitResult()
            Unit
        }

    suspend fun deleteEmployee(empId: String): Result<Unit> =
        safeCall(OperationType.DELETE, "users/${auth.currentUser?.uid}/employees/$empId") {
            val uid = requireUid()
            require(empId.isNotBlank()) { "El identificador del empleado no puede estar vacío." }
            employeesCol(uid).document(empId).delete().awaitResult()
            Unit
        }

    suspend fun createWalksBatch(walksToCreate: List<Walk>): Result<Int> =
        safeCall(OperationType.CREATE, "users/${auth.currentUser?.uid}/walks") {
            val uid = requireUid()
            if (walksToCreate.isEmpty()) return@safeCall 0
            val batch = db.batch()
            walksToCreate.forEach { w ->
                val docId = w.id.ifBlank { "w_${UUID.randomUUID().toString().take(8)}" }
                val data = mapOf(
                    "userId" to uid,
                    "petId" to w.petId.take(60),
                    "date" to w.date.take(10),
                    "slot" to w.slot,
                    "walkerId" to w.walkerId?.takeIf { it.isNotBlank() }?.take(60),
                    "status" to w.status,
                    "photos" to emptyList<Map<String, Any>>(),
                    "notes" to w.notes.take(300),
                    "rating" to 0L,
                    "trackIdx" to 0L,
                    "distance" to 0.0,
                    "startedAtMs" to null,
                    "finishedAtMs" to null,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(walksCol(uid).document(docId), data)
            }
            batch.commit().awaitResult()
            walksToCreate.size
        }

    suspend fun saveAdminWalk(walkId: String?, walk: Walk): Result<String> =
        safeCall(OperationType.WRITE, "users/${auth.currentUser?.uid}/walks") {
            val uid = requireUid()
            val docId = walkId?.takeIf { it.isNotBlank() } ?: "w_${UUID.randomUUID().toString().take(8)}"
            val ref = walksCol(uid).document(docId)
            val cleanWalkerId = walk.walkerId?.takeIf { it.isNotBlank() }?.take(60)
            if (walkId.isNullOrBlank()) {
                val data = mapOf(
                    "userId" to uid,
                    "petId" to walk.petId.take(60),
                    "date" to walk.date.take(10),
                    "slot" to walk.slot,
                    "walkerId" to cleanWalkerId,
                    "status" to walk.status,
                    "photos" to emptyList<Map<String, Any>>(),
                    "notes" to walk.notes.take(300),
                    "rating" to 0L,
                    "trackIdx" to 0L,
                    "distance" to 0.0,
                    "startedAtMs" to null,
                    "finishedAtMs" to null,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(data).awaitResult()
            } else {
                val updates = mapOf(
                    "petId" to walk.petId.take(60),
                    "date" to walk.date.take(10),
                    "slot" to walk.slot,
                    "walkerId" to cleanWalkerId,
                    "status" to walk.status,
                    "notes" to walk.notes.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).awaitResult()
            }
            docId
        }

    suspend fun deleteWalk(walkId: String): Result<Unit> =
        safeCall(OperationType.DELETE, "users/${auth.currentUser?.uid}/walks/$walkId") {
            val uid = requireUid()
            require(walkId.isNotBlank()) { "El identificador del paseo no puede estar vacío." }
            walksCol(uid).document(walkId).delete().awaitResult()
            Unit
        }

    suspend fun updateWalkFields(walkId: String, fields: Map<String, Any?>): Result<Unit> =
        safeCall(OperationType.UPDATE, "users/${auth.currentUser?.uid}/walks/$walkId") {
            val uid = requireUid()
            require(walkId.isNotBlank()) { "El identificador del paseo no puede estar vacío." }
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            walksCol(uid).document(walkId).update(payload).awaitResult()
            Unit
        }

    suspend fun addNotification(text: String): Result<Unit> =
        safeCall(OperationType.CREATE, "users/${auth.currentUser?.uid}/notifications") {
            val uid = requireUid()
            val docId = "n_${UUID.randomUUID().toString().take(8)}"
            notifsCol(uid).document(docId).set(
                mapOf(
                    "userId" to uid,
                    "text" to text.take(240),
                    "atMs" to System.currentTimeMillis(),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).awaitResult()
            Unit
        }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> =
        safeCall(OperationType.UPDATE, "users/${auth.currentUser?.uid}/notifications") {
            val uid = requireUid()
            if (unreadIds.isEmpty()) return@safeCall
            val batch = db.batch()
            unreadIds.forEach { id ->
                batch.update(notifsCol(uid).document(id), mapOf("read" to true))
            }
            batch.commit().awaitResult()
            Unit
        }

    suspend fun addChatMessage(sender: String, text: String): Result<Unit> =
        safeCall(OperationType.CREATE, "users/${auth.currentUser?.uid}/chatMessages") {
            val uid = requireUid()
            val docId = "m_${UUID.randomUUID().toString().take(8)}"
            chatCol(uid).document(docId).set(
                mapOf(
                    "userId" to uid,
                    "sender" to sender,
                    "text" to text.take(200),
                    "atMs" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).awaitResult()
            Unit
        }

    suspend fun resetAllUserData(): Result<Unit> =
        safeCall(OperationType.DELETE, "users/${auth.currentUser?.uid}") {
            val uid = requireUid()
            val subCollections = listOf(petsCol(uid), employeesCol(uid), walksCol(uid), notifsCol(uid), chatCol(uid))
            val refsToDelete = mutableListOf<com.google.firebase.firestore.DocumentReference>()
            for (col in subCollections) {
                val snap = col.get().awaitResult()
                snap.documents.forEach { refsToDelete.add(it.reference) }
            }
            refsToDelete.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().awaitResult()
            }
            val currentUser = auth.currentUser
            val authDisplayName = currentUser?.displayName?.trim().orEmpty().take(80)
            val authEmail = currentUser?.email?.trim().orEmpty().take(100)
            val authPhotoUrl = currentUser?.photoUrl?.toString()?.trim().orEmpty().take(300)
            val wsSnap = userDoc(uid).get().awaitResult()
            if (wsSnap.exists()) {
                userDoc(uid).update(
                    mapOf(
                        "theme" to "light",
                        "plan" to null,
                        "cycle" to 1L,
                        "startedAt" to null,
                        "brandName" to "PaseaCosta",
                        "whatsapp" to "573000000000",
                        "adminPin" to PaseaCatalog.DEFAULT_PIN,
                        "seeded" to false,
                        "displayName" to authDisplayName,
                        "email" to authEmail,
                        "photoUrl" to authPhotoUrl,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).awaitResult()
            } else {
                userDoc(uid).set(
                    mapOf(
                        "userId" to uid,
                        "theme" to "light",
                        "plan" to null,
                        "cycle" to 1L,
                        "startedAt" to null,
                        "brandName" to "PaseaCosta",
                        "whatsapp" to "573000000000",
                        "adminPin" to PaseaCatalog.DEFAULT_PIN,
                        "seeded" to false,
                        "displayName" to authDisplayName,
                        "email" to authEmail,
                        "photoUrl" to authPhotoUrl,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).awaitResult()
            }
            ensureSeeded().getOrThrow()
        }
}

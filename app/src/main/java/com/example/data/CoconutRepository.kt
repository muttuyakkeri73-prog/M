package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class CoconutRepository(private val db: AppDatabase) {

    val agreements: Flow<List<AgreementEntity>> = db.agreementDao().observeAll()
    val farmerAdvances: Flow<List<FarmerAdvanceEntity>> = db.farmerAdvanceDao().observeAll()
    val labourAdvances: Flow<List<LabourAdvanceEntity>> = db.labourAdvanceDao().observeAll()
    val cuttingEntries: Flow<List<CuttingEntity>> = db.cuttingDao().observeAll()
    val deletedRecords: Flow<List<DeletedRecordEntity>> = db.deletedRecordDao().observeAll()
    val backups: Flow<List<BackupSnapshotEntity>> = db.backupSnapshotDao().observeAll()
    val profile: Flow<BusinessProfileEntity> = db.businessProfileDao().observeProfile()
        .map { it ?: BusinessProfileEntity() }

    private suspend fun getOrCreateProfile(): BusinessProfileEntity =
        db.businessProfileDao().getProfile() ?: BusinessProfileEntity().also {
            db.businessProfileDao().upsert(it)
        }

    suspend fun saveProfile(
        businessName: String,
        ownerName: String,
        mobile: String,
        address: String,
    ) = withContext(Dispatchers.IO) {
        val current = getOrCreateProfile()
        db.businessProfileDao().upsert(
            current.copy(
                businessName = businessName.trim().ifBlank { "Coconut Traders – Shindogi" },
                ownerName = ownerName.trim().ifBlank { "Vittal K. Yakkeri" },
                mobile = mobile.trim(),
                address = address.trim().ifBlank { "Shindogi" },
            )
        )
    }

    suspend fun setLanguage(lang: String) = withContext(Dispatchers.IO) {
        val current = getOrCreateProfile()
        db.businessProfileDao().upsert(current.copy(language = if (lang == "kn") "kn" else "en"))
    }

    suspend fun setAppLockEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        val current = getOrCreateProfile()
        db.businessProfileDao().upsert(current.copy(appLockEnabled = enabled))
    }

    suspend fun saveAgreement(agreement: AgreementEntity) = withContext(Dispatchers.IO) {
        if (agreement.id == 0L) {
            val profile = getOrCreateProfile()
            val maxExisting = (db.agreementDao().getAll().mapNotNull { it.billNo.toIntOrNull() } +
                db.deletedRecordDao().getAll()
                    .filter { it.deletedType == "agreements" }
                    .mapNotNull { runCatching { JSONObject(it.payloadJson).optString("billNo").toIntOrNull() }.getOrNull() })
                .maxOrNull() ?: 0
            val billNum = maxOf(profile.nextBillNumber, maxExisting + 1)
            db.agreementDao().insert(
                agreement.copy(
                    billNo = billNum.toString(),
                    createdAt = System.currentTimeMillis(),
                )
            )
            db.businessProfileDao().upsert(profile.copy(nextBillNumber = billNum + 1))
        } else {
            db.agreementDao().update(agreement)
        }
        snapshotBackup()
    }

    suspend fun saveFarmerAdvance(entity: FarmerAdvanceEntity) = withContext(Dispatchers.IO) {
        db.farmerAdvanceDao().insert(entity.copy(createdAt = System.currentTimeMillis()))
        snapshotBackup()
    }

    suspend fun saveLabourAdvance(entity: LabourAdvanceEntity) = withContext(Dispatchers.IO) {
        db.labourAdvanceDao().insert(entity.copy(createdAt = System.currentTimeMillis()))
        snapshotBackup()
    }

    suspend fun saveCutting(entity: CuttingEntity) = withContext(Dispatchers.IO) {
        db.cuttingDao().insert(entity.copy(createdAt = System.currentTimeMillis()))
        snapshotBackup()
    }

    suspend fun softDeleteAgreement(item: AgreementEntity) = withContext(Dispatchers.IO) {
        db.deletedRecordDao().insert(
            DeletedRecordEntity(
                deletedType = "agreements",
                displayName = item.name,
                subtitle = "Bill #${item.billNo} · ${Formatters.money(item.total)}",
                payloadJson = agreementToJson(item).toString(),
            )
        )
        db.agreementDao().deleteById(item.id)
        snapshotBackup()
    }

    suspend fun softDeleteFarmerAdvance(item: FarmerAdvanceEntity) = withContext(Dispatchers.IO) {
        db.deletedRecordDao().insert(
            DeletedRecordEntity(
                deletedType = "farmer",
                displayName = item.name,
                subtitle = "${Formatters.money(item.amount)} · ${Formatters.formatDate(item.date)}",
                payloadJson = farmerAdvanceToJson(item).toString(),
            )
        )
        db.farmerAdvanceDao().deleteById(item.id)
        snapshotBackup()
    }

    suspend fun softDeleteLabourAdvance(item: LabourAdvanceEntity) = withContext(Dispatchers.IO) {
        db.deletedRecordDao().insert(
            DeletedRecordEntity(
                deletedType = "labour",
                displayName = item.name,
                subtitle = "${Formatters.money(item.amount)} · ${Formatters.formatDate(item.date)}",
                payloadJson = labourAdvanceToJson(item).toString(),
            )
        )
        db.labourAdvanceDao().deleteById(item.id)
        snapshotBackup()
    }

    suspend fun softDeleteCutting(item: CuttingEntity) = withContext(Dispatchers.IO) {
        db.deletedRecordDao().insert(
            DeletedRecordEntity(
                deletedType = "cutting",
                displayName = item.farmer,
                subtitle = "${Formatters.count(item.count)} coconuts · ${Formatters.formatDate(item.date)}",
                payloadJson = cuttingToJson(item).toString(),
            )
        )
        db.cuttingDao().deleteById(item.id)
        snapshotBackup()
    }

    suspend fun restoreDeleted(record: DeletedRecordEntity) = withContext(Dispatchers.IO) {
        runCatching {
            val obj = JSONObject(record.payloadJson)
            when (record.deletedType) {
                "agreements" -> db.agreementDao().insert(agreementFromJson(obj).copy(id = 0L))
                "farmer" -> db.farmerAdvanceDao().insert(farmerAdvanceFromJson(obj).copy(id = 0L))
                "labour" -> db.labourAdvanceDao().insert(labourAdvanceFromJson(obj).copy(id = 0L))
                "cutting" -> db.cuttingDao().insert(cuttingFromJson(obj).copy(id = 0L))
            }
            db.deletedRecordDao().deleteById(record.id)
            snapshotBackup()
        }
    }

    suspend fun purgeDeleted(id: Long) = withContext(Dispatchers.IO) {
        db.deletedRecordDao().deleteById(id)
        snapshotBackup()
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        db.agreementDao().deleteAll()
        db.farmerAdvanceDao().deleteAll()
        db.labourAdvanceDao().deleteAll()
        db.cuttingDao().deleteAll()
        db.deletedRecordDao().deleteAll()
        val profile = getOrCreateProfile()
        db.businessProfileDao().upsert(profile.copy(nextBillNumber = 1))
        snapshotBackup()
    }

    suspend fun snapshotBackup() = withContext(Dispatchers.IO) {
        val json = buildBackupJson()
        db.backupSnapshotDao().insert(BackupSnapshotEntity(dataJson = json))
        db.backupSnapshotDao().trimToLastSeven()
    }

    suspend fun buildBackupJson(): String = withContext(Dispatchers.IO) {
        val profile = getOrCreateProfile()
        val agreements = db.agreementDao().getAll()
        val farmerAdvances = db.farmerAdvanceDao().getAll()
        val labourAdvances = db.labourAdvanceDao().getAll()
        val cutting = db.cuttingDao().getAll()
        val deleted = db.deletedRecordDao().getAll()

        JSONObject().apply {
            put("app", "Coconut Traders – Shindogi")
            put("version", 1)
            put("nextBillNumber", profile.nextBillNumber)
            put("agreements", JSONArray().apply { agreements.forEach { put(agreementToJson(it)) } })
            put("advances", JSONArray().apply { farmerAdvances.forEach { put(farmerAdvanceToJson(it)) } })
            put("farmer", JSONArray())
            put("labour", JSONArray().apply { labourAdvances.forEach { put(labourAdvanceToJson(it)) } })
            put("cutting", JSONArray().apply { cutting.forEach { put(cuttingToJson(it)) } })
            put("deleted", JSONArray().apply {
                deleted.forEach {
                    put(JSONObject().apply {
                        put("deletedType", it.deletedType)
                        put("displayName", it.displayName)
                        put("subtitle", it.subtitle)
                        put("payloadJson", it.payloadJson)
                        put("deletedAt", it.deletedAt)
                    })
                }
            })
        }.toString(2)
    }

    suspend fun buildCsvContent(): String = withContext(Dispatchers.IO) {
        val agreements = db.agreementDao().getAll()
        val farmerAdvances = db.farmerAdvanceDao().getAll()
        val labourAdvances = db.labourAdvanceDao().getAll()
        val cutting = db.cuttingDao().getAll()

        val sb = StringBuilder()
        sb.append('\ufeff')
        sb.appendLine("Type,Bill No,Name,Mobile,Village,Date,Expiry,Trees,Total,Advance,Balance,Payment Mode,Remarks")
        fun csvCell(v: Any?): String {
            val s = (v ?: "").toString()
            return "\"" + s.replace("\"", "\"\"") + "\""
        }
        agreements.forEach { a ->
            sb.appendLine(
                listOf(
                    "Agreement", a.billNo, a.name, a.phone, a.village, a.date, a.expiry,
                    a.trees, a.total, a.advance, a.balance, a.paymentMode, a.notes
                ).joinToString(",") { csvCell(it) }
            )
        }
        farmerAdvances.forEach { x ->
            sb.appendLine(
                listOf(
                    "Farmer Advance", "", x.name, "", "", x.date, "",
                    "", "", x.amount, "", "", x.remarks
                ).joinToString(",") { csvCell(it) }
            )
        }
        labourAdvances.forEach { x ->
            sb.appendLine(
                listOf(
                    "Labour Advance", "", x.name, "", "", x.date, "",
                    "", "", x.amount, "", "", x.remarks
                ).joinToString(",") { csvCell(it) }
            )
        }
        cutting.forEach { x ->
            sb.appendLine(
                listOf(
                    "Coconut Cutting", "", x.farmer, "", "", x.date, "",
                    x.count, "", "", "", "", "Coconuts cut"
                ).joinToString(",") { csvCell(it) }
            )
        }
        sb.toString()
    }

    suspend fun restoreFromBackupJson(rawJson: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            if (!root.has("agreements")) error("Invalid backup file format.")

            val agreementsArr = root.optJSONArray("agreements") ?: JSONArray()
            val advancesArr = root.optJSONArray("advances") ?: JSONArray()
            val legacyFarmerArr = root.optJSONArray("farmer") ?: JSONArray()
            val labourArr = root.optJSONArray("labour") ?: JSONArray()
            val cuttingArr = root.optJSONArray("cutting") ?: JSONArray()
            val deletedArr = root.optJSONArray("deleted") ?: JSONArray()

            db.agreementDao().deleteAll()
            db.farmerAdvanceDao().deleteAll()
            db.labourAdvanceDao().deleteAll()
            db.cuttingDao().deleteAll()
            db.deletedRecordDao().deleteAll()

            var maxBill = 0
            for (i in 0 until agreementsArr.length()) {
                val obj = agreementsArr.optJSONObject(i) ?: continue
                val entity = agreementFromJson(obj).let {
                    val num = it.billNo.toIntOrNull() ?: (maxBill + 1)
                    if (num > maxBill) maxBill = num
                    it.copy(id = 0L, billNo = num.toString())
                }
                db.agreementDao().insert(entity)
            }
            for (i in 0 until advancesArr.length()) {
                val obj = advancesArr.optJSONObject(i) ?: continue
                db.farmerAdvanceDao().insert(farmerAdvanceFromJson(obj).copy(id = 0L))
            }
            for (i in 0 until legacyFarmerArr.length()) {
                val obj = legacyFarmerArr.optJSONObject(i) ?: continue
                db.farmerAdvanceDao().insert(farmerAdvanceFromJson(obj).copy(id = 0L))
            }
            for (i in 0 until labourArr.length()) {
                val obj = labourArr.optJSONObject(i) ?: continue
                db.labourAdvanceDao().insert(labourAdvanceFromJson(obj).copy(id = 0L))
            }
            for (i in 0 until cuttingArr.length()) {
                val obj = cuttingArr.optJSONObject(i) ?: continue
                db.cuttingDao().insert(cuttingFromJson(obj).copy(id = 0L))
            }
            for (i in 0 until deletedArr.length()) {
                val obj = deletedArr.optJSONObject(i) ?: continue
                val type = obj.optString("deletedType", "")
                if (type.isBlank()) continue
                val payload = obj.optString("payloadJson").ifBlank { obj.toString() }
                val name = obj.optString("displayName")
                    .ifBlank { obj.optString("name") }
                    .ifBlank { obj.optString("farmer", "-") }
                val subtitle = obj.optString("subtitle").ifBlank { type }
                db.deletedRecordDao().insert(
                    DeletedRecordEntity(
                        deletedType = type,
                        displayName = name,
                        subtitle = subtitle,
                        payloadJson = payload,
                        deletedAt = obj.optLong("deletedAt", System.currentTimeMillis()),
                    )
                )
            }

            val profile = getOrCreateProfile()
            val nextBill = maxOf(root.optInt("nextBillNumber", 1), maxBill + 1)
            db.businessProfileDao().upsert(profile.copy(nextBillNumber = nextBill))
            snapshotBackup()
            agreementsArr.length() + advancesArr.length() + legacyFarmerArr.length() + labourArr.length() + cuttingArr.length()
        }
    }

    private fun agreementToJson(a: AgreementEntity): JSONObject = JSONObject().apply {
        put("billNo", a.billNo)
        put("name", a.name)
        put("phone", a.phone)
        put("village", a.village)
        put("witness", a.witness)
        put("trees", a.trees)
        put("years", a.years)
        put("paymentMode", a.paymentMode)
        put("date", a.date)
        put("expiry", a.expiry)
        put("total", a.total)
        put("advance", a.advance)
        put("balance", a.balance)
        put("notes", a.notes)
        put("createdAt", a.createdAt)
    }

    private fun agreementFromJson(o: JSONObject): AgreementEntity = AgreementEntity(
        billNo = o.optString("billNo", "1"),
        name = o.optString("name", "Farmer"),
        phone = o.optString("phone", ""),
        village = o.optString("village", ""),
        witness = o.optString("witness", ""),
        trees = o.optInt("trees", 0),
        years = o.optInt("years", 1),
        paymentMode = o.optString("paymentMode", "Cash"),
        date = o.optString("date", Formatters.todayIso()),
        expiry = o.optString("expiry", Formatters.todayIso()),
        total = o.optDouble("total", 0.0),
        advance = o.optDouble("advance", 0.0),
        notes = o.optString("notes", ""),
        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
    )

    private fun farmerAdvanceToJson(a: FarmerAdvanceEntity): JSONObject = JSONObject().apply {
        put("name", a.name)
        put("amount", a.amount)
        put("date", a.date)
        put("remarks", a.remarks)
        put("createdAt", a.createdAt)
    }

    private fun farmerAdvanceFromJson(o: JSONObject): FarmerAdvanceEntity = FarmerAdvanceEntity(
        name = o.optString("name", "Farmer"),
        amount = o.optDouble("amount", 0.0),
        date = o.optString("date", Formatters.todayIso()),
        remarks = o.optString("remarks", ""),
        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
    )

    private fun labourAdvanceToJson(a: LabourAdvanceEntity): JSONObject = JSONObject().apply {
        put("name", a.name)
        put("amount", a.amount)
        put("date", a.date)
        put("remarks", a.remarks)
        put("createdAt", a.createdAt)
    }

    private fun labourAdvanceFromJson(o: JSONObject): LabourAdvanceEntity = LabourAdvanceEntity(
        name = o.optString("name", "Labour"),
        amount = o.optDouble("amount", 0.0),
        date = o.optString("date", Formatters.todayIso()),
        remarks = o.optString("remarks", ""),
        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
    )

    private fun cuttingToJson(a: CuttingEntity): JSONObject = JSONObject().apply {
        put("farmer", a.farmer)
        put("count", a.count)
        put("date", a.date)
        put("createdAt", a.createdAt)
    }

    private fun cuttingFromJson(o: JSONObject): CuttingEntity = CuttingEntity(
        farmer = o.optString("farmer", "Farmer"),
        count = o.optInt("count", 0),
        date = o.optString("date", Formatters.todayIso()),
        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
    )
}

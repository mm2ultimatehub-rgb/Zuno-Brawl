package com.zuno.brawl

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.FileProvider
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

private data class ApkArchiveEntry(val path: String, val size: Long, val isDirectory: Boolean)

private data class ApkAnalysis(
    val fileName: String,
    val filePath: String,
    val appLabel: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val architectures: List<String>,
    val certificateSha256: List<String>,
    val sha256: String,
    val sizeBytes: Long,
    val analyzedAt: Long
)

private object ApkLibrary {
    private const val PREFS = "zuno_apk_library"
    private const val KEY = "items"

    fun load(context: Context): List<ApkAnalysis> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                ApkAnalysis(
                    fileName = item.getString("fileName"),
                    filePath = item.getString("filePath"),
                    appLabel = item.getString("appLabel"),
                    packageName = item.getString("packageName"),
                    versionName = item.getString("versionName"),
                    versionCode = item.getLong("versionCode"),
                    minSdk = item.getInt("minSdk"),
                    targetSdk = item.getInt("targetSdk"),
                    architectures = item.getJSONArray("architectures").toStringList(),
                    certificateSha256 = item.getJSONArray("certificateSha256").toStringList(),
                    sha256 = item.getString("sha256"),
                    sizeBytes = item.getLong("sizeBytes"),
                    analyzedAt = item.getLong("analyzedAt")
                )
            }.filter { File(it.filePath).exists() }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, records: List<ApkAnalysis>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(JSONObject().apply {
                put("fileName", record.fileName)
                put("filePath", record.filePath)
                put("appLabel", record.appLabel)
                put("packageName", record.packageName)
                put("versionName", record.versionName)
                put("versionCode", record.versionCode)
                put("minSdk", record.minSdk)
                put("targetSdk", record.targetSdk)
                put("architectures", JSONArray(record.architectures))
                put("certificateSha256", JSONArray(record.certificateSha256))
                put("sha256", record.sha256)
                put("sizeBytes", record.sizeBytes)
                put("analyzedAt", record.analyzedAt)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).mapNotNull { index -> optString(index).takeIf { it.isNotBlank() } }
}

private object ApkFileTree {
    fun read(file: File, limit: Int = 3000): List<ApkArchiveEntry> {
        require(file.isFile && file.length() > 0L) { "APK dosyası bulunamadı veya boş." }
        return ZipFile(file).use { zip ->
            val result = ArrayList<ApkArchiveEntry>()
            val entries = zip.entries()
            while (entries.hasMoreElements() && result.size < limit) {
                val entry = entries.nextElement()
                val path = entry.name
                val safe = !path.startsWith("/") && !path.startsWith(92.toChar()) && !path.contains(92.toChar()) && path.split('/').none { it == ".." }
                if (safe) result += ApkArchiveEntry(path, entry.size, entry.isDirectory)
            }
            result.sortedWith(compareBy<ApkArchiveEntry> { !it.isDirectory }.thenBy { it.path.lowercase() })
        }
    }
}

private object ApkAnalyzer {
    suspend fun importAndAnalyze(context: Context, uri: Uri): ApkAnalysis = withContext(Dispatchers.IO) {
        val folder = File(context.filesDir, "apk-library").apply { check(mkdirs() || isDirectory) { "APK kitaplığı oluşturulamadı." } }
        val name = queryDisplayName(context, uri).ifBlank { "imported-" + System.currentTimeMillis() + ".apk" }
        require(name.endsWith(".apk", ignoreCase = true)) { "Seçilen dosya APK değil. Lütfen .apk dosyası seç." }
        val safeName = name.replace(Regex("[^A-Za-z0-9._-]"), "_").take(100)
        val token = System.currentTimeMillis().toString() + "-" + java.util.UUID.randomUUID().toString().take(8)
        val destination = File(folder, token + "-" + safeName)
        val temporary = File(folder, ".$token.part")
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            var copied = 0L
            context.contentResolver.openInputStream(uri)?.use { input ->
                temporary.outputStream().buffered().use { output ->
                    val buffer = ByteArray(256 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        if (count == 0) continue
                        copied += count
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                    output.flush()
                }
            } ?: error("Dosya okunamadı.")
            require(copied > 0L) { "Seçilen APK dosyası boş." }
            check(temporary.renameTo(destination)) { "Geçici APK dosyası güvenli biçimde kaydedilemedi." }

            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val packageInfo = context.packageManager.getPackageArchiveInfo(destination.absolutePath, flags)
                ?: error("APK manifesti okunamadı veya dosya geçerli bir APK değil.")
            val appInfo = packageInfo.applicationInfo
            appInfo?.sourceDir = destination.absolutePath
            appInfo?.publicSourceDir = destination.absolutePath
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.signingInfo?.apkContentsSigners?.toList().orEmpty()
            } else {
                @Suppress("DEPRECATION")
                packageInfo.signatures?.toList().orEmpty()
            }
            val certs = signatures.map { signature ->
                MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
                    .joinToString("") { byte -> "%02X".format(byte) }
            }
            val abis = mutableSetOf<String>()
            ZipFile(destination).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val path = entries.nextElement().name
                    if (path.startsWith("lib/")) {
                        val parts = path.split("/")
                        if (parts.size >= 3 && parts[1].isNotBlank()) abis += parts[1]
                    }
                }
            }
            @Suppress("DEPRECATION")
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) packageInfo.longVersionCode else packageInfo.versionCode.toLong()
            ApkAnalysis(
                fileName = safeName,
                filePath = destination.absolutePath,
                appLabel = appInfo?.loadLabel(context.packageManager)?.toString().orEmpty().ifBlank { packageInfo.packageName },
                packageName = packageInfo.packageName,
                versionName = packageInfo.versionName ?: "—",
                versionCode = versionCode,
                minSdk = appInfo?.minSdkVersion ?: 0,
                targetSdk = appInfo?.targetSdkVersion ?: 0,
                architectures = abis.sorted(),
                certificateSha256 = certs,
                sha256 = digest.digest().joinToString("") { byte -> "%02X".format(byte) },
                sizeBytes = destination.length(),
                analyzedAt = System.currentTimeMillis()
            )
        } catch (error: Throwable) {
            destination.delete()
            throw error
        } finally {
            temporary.delete()
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) return cursor.getString(index).orEmpty()
                }
            }
        }
        return uri.lastPathSegment.orEmpty()
    }
}

@Composable
fun ApkManagerScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val records = remember { mutableStateListOf<ApkAnalysis>().apply { addAll(ApkLibrary.load(context)) } }
    var selected by remember { mutableStateOf<ApkAnalysis?>(records.firstOrNull()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var archiveEntries by remember { mutableStateOf<List<ApkArchiveEntry>>(emptyList()) }
    var archiveDialog by remember { mutableStateOf(false) }
    var archiveQuery by remember { mutableStateOf("") }
    var archiveTruncated by remember { mutableStateOf(false) }
    var libraryQuery by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            message = "Dosya cihazda kopyalanıyor ve analiz ediliyor…"
            scope.launch {
                var importedBundle: XapkImportResult? = null
                val result = runCatching {
                    if (XapkImporter.isXapk(context, uri)) {
                        importedBundle = XapkImporter.import(context, uri)
                        ApkAnalyzer.importAndAnalyze(context, Uri.fromFile(importedBundle!!.baseApk))
                    } else {
                        ApkAnalyzer.importAndAnalyze(context, uri)
                    }
                }
                result.onSuccess { apk ->
                    records.removeAll { it.sha256 == apk.sha256 }
                    records.add(0, apk)
                    ApkLibrary.save(context, records)
                    selected = apk
                    val bundle = importedBundle
                    message = if (bundle == null) {
                        "APK başarıyla içe aktarıldı ve analiz edildi."
                    } else {
                        "XAPK içe aktarıldı. Ana APK analiz edildi; ${bundle.splitApkCount} split APK ve ${bundle.obbCount} OBB dosyası yerel pakette saklandı. Çoklu APK/OBB kurulumu henüz etkin değil."
                    }
                }.onFailure { error ->
                    importedBundle?.bundleDirectory?.deleteRecursively()
                    message = error.message ?: "Dosya işlenirken bilinmeyen bir hata oluştu."
                }
                busy = false
            }
        }
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")) { uri ->
        val apk = selected
        if (uri != null && apk != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        File(apk.filePath).inputStream().use { input ->
                            context.contentResolver.openOutputStream(uri)?.use { output -> input.copyTo(output) }
                                ?: error("Hedef dosya açılamadı.")
                        }
                    }
                }
                message = if (result.isSuccess) "APK dışa aktarıldı." else (result.exceptionOrNull()?.message ?: "Dışa aktarma başarısız.")
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF081416)).verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ZUNO APK MANAGER", color = Color(0xFFA3F0F0), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Text("APK kitaplığın.", color = Color(0xFFE6F2F2), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("Dosyalar cihazında işlenir. APK içeriği sunucuya veya GitHub'a yüklenmez.", color = Color(0xFF84A0A0), fontSize = 12.sp, lineHeight = 18.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF102124)), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("APK / XAPK İÇE AKTAR", color = Color(0xFFA3F0F0), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("APK veya XAPK seç. XAPK içindeki ana APK analiz edilir; split APK ve OBB verileri güvenli biçimde yerel pakette saklanır.", color = Color(0xFF84A0A0), fontSize = 12.sp, lineHeight = 18.sp)
                Button(
                    onClick = { picker.launch(arrayOf("application/vnd.android.package-archive", "application/zip", "application/octet-stream", "*/*")) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA3F0F0), contentColor = Color(0xFF081416))
                ) { Text("APK / XAPK DOSYASI SEÇ", fontWeight = FontWeight.Black) }
                if (busy) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = Color(0xFFA3F0F0), modifier = Modifier.height(20.dp))
                    Text("Dosya analiz ediliyor…", color = Color(0xFFA3F0F0), fontSize = 12.sp)
                }
                message?.let { Text(it, color = Color(0xFFA3F0F0), fontSize = 11.sp) }
            }
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("KAYITLI APK'LAR", color = Color(0xFF84A0A0), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(records.size.toString() + " DOSYA", color = Color(0xFFA3F0F0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(
            value = libraryQuery,
            onValueChange = { libraryQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Kitaplıkta ara") },
            placeholder = { Text("Uygulama adı, paket veya sürüm") }
        )
        val visibleRecords = records.filter {
            it.appLabel.contains(libraryQuery, ignoreCase = true) ||
                it.packageName.contains(libraryQuery, ignoreCase = true) ||
                it.versionName.contains(libraryQuery, ignoreCase = true)
        }
        if (records.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF102124)), shape = RoundedCornerShape(18.dp)) {
                Text("Henüz APK eklenmedi. İlk dosyanı içe aktararak analiz etmeye başlayabilirsin.", color = Color(0xFF84A0A0), fontSize = 12.sp, modifier = Modifier.padding(16.dp))
            }
        } else if (visibleRecords.isEmpty()) {
            Text("Aramana uygun APK bulunamadı.", color = Color(0xFF84A0A0), fontSize = 12.sp)
        }
        visibleRecords.forEach { apk ->
            Card(
                onClick = { selected = apk },
                colors = CardDefaults.cardColors(containerColor = if (selected?.filePath == apk.filePath) Color(0xFF1A3437) else Color(0xFF102124)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(apk.appLabel, color = Color(0xFFE6F2F2), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(apk.packageName, color = Color(0xFF84A0A0), fontSize = 10.sp)
                    Text("Sürüm " + apk.versionName + " (" + apk.versionCode + ")  •  " + formatApkSize(apk.sizeBytes), color = Color(0xFFA3F0F0), fontSize = 10.sp)
                }
            }
        }
        selected?.let { apk ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF102124)), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("APK ANALİZ RAPORU", color = Color(0xFFA3F0F0), fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.5.sp)
                    ApkInfoRow("Uygulama", apk.appLabel)
                    ApkInfoRow("Paket", apk.packageName)
                    ApkInfoRow("Sürüm", apk.versionName + " (" + apk.versionCode + ")")
                    ApkInfoRow("Minimum SDK", apk.minSdk.toString())
                    ApkInfoRow("Hedef SDK", apk.targetSdk.toString())
                    ApkInfoRow(
                        "Bu cihazla uyumluluk",
                        if (Build.VERSION.SDK_INT >= apk.minSdk) "Minimum Android sürümü karşılanıyor (API ${Build.VERSION.SDK_INT})"
                        else "Uyumsuz: APK en az API ${apk.minSdk} istiyor; bu cihaz API ${Build.VERSION.SDK_INT}."
                    )
                    ApkInfoRow("Mimariler", apk.architectures.joinToString().ifBlank { "Native .so bulunamadı" })
                    ApkInfoRow("Dosya boyutu", formatApkSize(apk.sizeBytes))
                    ApkInfoRow("SHA-256", apk.sha256)
                    ApkInfoRow("İmza durumu", if (apk.certificateSha256.isEmpty()) "Sertifika bilgisi bulunamadı" else "Sertifika bilgisi okundu")
                    ApkInfoRow("İmza SHA-256", apk.certificateSha256.joinToString("\n").ifBlank { "İmza sertifikası okunamadı" })
                    var archiveReport by remember(apk.filePath) { mutableStateOf<ApkArchiveReport?>(null) }
                    var archiveError by remember(apk.filePath) { mutableStateOf<String?>(null) }
                    androidx.compose.runtime.LaunchedEffect(apk.filePath) {
                        val result = runCatching { withContext(Dispatchers.IO) { ApkArchiveInspector.inspect(File(apk.filePath)) } }
                        result.onSuccess { archiveReport = it }.onFailure { archiveError = it.message }
                    }
                    Text("ARŞİV BÜTÜNLÜK KONTROLÜ", color = Color(0xFFA3F0F0), fontSize = 10.sp, fontWeight = FontWeight.Black)
                    archiveReport?.let { report ->
                        ApkInfoRow("Kontrol", if (report.isStructurallyPlausible) "Yapısal kontrol olumlu" else "Uyarı var — ayrıntıları incele")
                        ApkInfoRow("Dosya / DEX / Native", "${report.entryCount} / ${report.dexFiles} / ${report.nativeLibraries}")
                        ApkInfoRow("Açılmış toplam boyut", formatApkSize(report.uncompressedBytes))
                        report.warnings.forEach { warning -> Text("• " + warning, color = Color(0xFFFFC27A), fontSize = 10.sp) }
                        report.duplicateEntries.take(8).forEach { Text("Tekrarlı: " + it, color = Color(0xFFFF8C8C), fontSize = 9.sp) }
                        report.unsafeEntries.take(8).forEach { Text("Güvensiz yol: " + it, color = Color(0xFFFF8C8C), fontSize = 9.sp) }
                    }
                    archiveError?.let { Text("Arşiv kontrolü: " + it, color = Color(0xFFFF8C8C), fontSize = 10.sp) }
                    OutlinedButton(
                        onClick = {
                            busy = true
                            scope.launch {
                                val result = runCatching { withContext(Dispatchers.IO) { ApkFileTree.read(File(apk.filePath)) } }
                                result.onSuccess { entries ->
                                    archiveEntries = entries
                                    archiveTruncated = entries.size >= 3000
                                    archiveQuery = ""
                                    archiveDialog = true
                                }.onFailure { message = it.message ?: "Dosya ağacı okunamadı." }
                                busy = false
                            }
                        },
                        enabled = !busy && File(apk.filePath).exists(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("APK DOSYA AĞACINI GÖR") }
                    OutlinedButton(
                        onClick = {
                            val source = File(apk.filePath)
                            if (!source.isFile) {
                                message = "APK dosyası artık kitaplıkta bulunmuyor."
                            } else {
                                busy = true
                                scope.launch {
                                    val verification = runCatching {
                                        withContext(Dispatchers.IO) { sha256File(source) }
                                    }
                                    verification.onSuccess { currentHash ->
                                        if (!currentHash.equals(apk.sha256, ignoreCase = true)) {
                                            message = "APK dosyası içe aktarıldıktan sonra değişmiş. Güvenlik için kurulum durduruldu."
                                        } else {
                                            runCatching {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                                                    !context.packageManager.canRequestPackageInstalls()
                                                ) {
                                                    context.startActivity(
                                                        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                                                    )
                                                    message = "Bu uygulama için bilinmeyen kaynaklardan yükleme iznini aç, sonra tekrar Kur'a dokun."
                                                } else {
                                                    val contentUri = FileProvider.getUriForFile(
                                                        context,
                                                        "${context.packageName}.files",
                                                        source
                                                    )
                                                    val installIntent = Intent(Intent.ACTION_VIEW).apply {
                                                        setDataAndType(contentUri, "application/vnd.android.package-archive")
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(installIntent)
                                                    message = "Android paket yükleyicisi açıldı. Kurulumu sistem ekranından tamamla."
                                                }
                                            }.onFailure { message = it.message ?: "Kurulum başlatılamadı." }
                                        }
                                    }.onFailure { message = it.message ?: "APK doğrulanamadı." }
                                    busy = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("APK'YI KUR") }
                    OutlinedButton(onClick = { exporter.launch(apk.fileName) }, modifier = Modifier.fillMaxWidth()) {
                        Text("APK'YI DIŞA AKTAR")
                    }
                    OutlinedButton(
                        onClick = {
                            File(apk.filePath).delete()
                            records.remove(apk)
                            ApkLibrary.save(context, records)
                            selected = records.firstOrNull()
                            message = "APK kitaplıktan ve cihaz depolamasından silindi."
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8C8C))
                    ) { Text("APK'YI KİTAPLIKTAN SİL") }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
    if (archiveDialog) {
        val filtered = archiveEntries.filter { it.path.contains(archiveQuery, ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { archiveDialog = false },
            containerColor = Color(0xFF102124),
            title = { Text("APK DOSYA AĞACI", color = Color(0xFFA3F0F0), fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${archiveEntries.size} öğe • yalnızca okuma", color = Color(0xFF84A0A0), fontSize = 10.sp)
                    OutlinedTextField(value = archiveQuery, onValueChange = { archiveQuery = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Dosya veya klasör ara") })
                    Column(modifier = Modifier.fillMaxWidth().height(360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        filtered.take(500).forEach { entry ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text((if (entry.isDirectory) "▸ " else "· ") + entry.path, color = Color(0xFFE6F2F2), fontSize = 9.sp, modifier = Modifier.weight(1f))
                                if (!entry.isDirectory) Text(formatApkSize(entry.size), color = Color(0xFF84A0A0), fontSize = 9.sp)
                            }
                        }
                        if (filtered.isEmpty()) Text("Eşleşme bulunamadı.", color = Color(0xFF84A0A0), fontSize = 11.sp)
                        if (filtered.size > 500 || archiveTruncated) Text("Liste güvenlik ve performans için sınırlandırıldı.", color = Color(0xFFFFC27A), fontSize = 9.sp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { archiveDialog = false }) { Text("KAPAT", color = Color(0xFFA3F0F0)) } }
        )
    }
}

@Composable
private fun ApkInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = Color(0xFF84A0A0), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color(0xFFE6F2F2), fontSize = 11.sp, lineHeight = 16.sp)
        Divider(color = Color(0xFF1B2C2E))
    }
}

private fun formatApkSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format("%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

private fun sha256File(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().buffered().use { input ->
        val buffer = ByteArray(256 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (count > 0) digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { byte -> "%02X".format(byte) }
}

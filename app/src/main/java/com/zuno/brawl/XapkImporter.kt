package com.zuno.brawl

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID
import java.util.zip.ZipFile

data class XapkImportResult(
    val baseApk: File,
    val bundleDirectory: File,
    val splitApkCount: Int,
    val obbCount: Int,
    val otherEntryCount: Int,
    val sourceSizeBytes: Long
)

/**
 * Imports an XAPK as a local bundle. Only APK and Android/obb payloads are
 * extracted; paths are validated before writing and archive entries are never executed.
 */
object XapkImporter {
    private const val MAX_ENTRIES = 50_000
    private const val MAX_TOTAL_UNCOMPRESSED = 12L * 1024L * 1024L * 1024L
    private const val BUFFER_SIZE = 256 * 1024

    fun isXapk(context: Context, uri: Uri): Boolean = displayName(context, uri).endsWith(".xapk", ignoreCase = true)

    fun import(context: Context, uri: Uri): XapkImportResult {
        val name = displayName(context, uri)
        require(name.endsWith(".xapk", ignoreCase = true)) { "Seçilen dosya XAPK değil." }

        val root = File(context.filesDir, "xapk-bundles").apply {
            check(mkdirs() || isDirectory) { "XAPK kitaplığı oluşturulamadı." }
        }
        val id = System.currentTimeMillis().toString() + "-" + UUID.randomUUID().toString().take(8)
        val bundle = File(root, id).apply { check(mkdirs()) { "XAPK klasörü oluşturulamadı." } }
        val archive = File(bundle, "source.xapk")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                archive.outputStream().buffered().use { output -> input.copyTo(output, BUFFER_SIZE) }
            } ?: error("XAPK dosyası okunamadı.")
            require(archive.length() > 0L) { "XAPK dosyası boş." }

            var total = 0L
            var entriesSeen = 0
            var baseApk: File? = null
            var splitCount = 0
            var obbCount = 0
            var otherCount = 0
            val extractedPaths = HashSet<String>()
            val payloadRoot = File(bundle, "payload").apply { mkdirs() }

            ZipFile(archive).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    entriesSeen++
                    require(entriesSeen <= MAX_ENTRIES) { "XAPK içinde izin verilen dosya sayısı aşıldı." }
                    if (entry.isDirectory) continue

                    val normalized = entry.name.replace('\\\\', '/')
                    require(!normalized.startsWith("/") &&
                        !normalized.split('/').any { it.isBlank() || it == "." || it == ".." } &&
                        !normalized.contains(':')) { "XAPK içinde güvenli olmayan dosya yolu bulundu." }

                    require(extractedPaths.add(normalized)) { "XAPK içinde aynı dosya yolu birden fazla kez bulunuyor." }
                    val lower = normalized.lowercase()
                    val isApk = lower.endsWith(".apk")
                    val isObb = lower.startsWith("android/obb/") && lower.endsWith(".obb")
                    if (!isApk && !isObb) {
                        otherCount++
                        continue
                    }

                    val size = entry.size
                    if (size > 0L) {
                        total = Math.addExact(total, size)
                        require(total <= MAX_TOTAL_UNCOMPRESSED) { "XAPK açılmış toplam boyut sınırını aşıyor." }
                    }

                    val destination = File(payloadRoot, normalized)
                    check(destination.canonicalPath.startsWith(payloadRoot.canonicalPath + File.separator)) {
                        "XAPK dosya yolu arşiv klasörünün dışına çıkıyor."
                    }
                    val parent = destination.parentFile ?: error("XAPK hedef klasörü geçersiz.")
                    check(parent.mkdirs() || parent.isDirectory) { "XAPK alt klasörü oluşturulamadı." }
                    var entryCopied = 0L
                    zip.getInputStream(entry).use { input ->
                        destination.outputStream().buffered().use { output ->
                            val buffer = ByteArray(BUFFER_SIZE)
                            while (true) {
                                val count = input.read(buffer)
                                if (count < 0) break
                                if (count == 0) continue
                                entryCopied = Math.addExact(entryCopied, count.toLong())
                                total = Math.addExact(total, count.toLong())
                                require(total <= MAX_TOTAL_UNCOMPRESSED) { "XAPK açılmış toplam boyut sınırını aşıyor." }
                                output.write(buffer, 0, count)
                            }
                        }
                    }

                    if (isApk) {
                        if (baseApk == null && lower.substringAfterLast('/') == "base.apk") {
                            baseApk = destination
                        } else {
                            splitCount++
                            if (baseApk == null) baseApk = destination
                        }
                    } else {
                        obbCount++
                    }
                }
            }
            val resolvedBase = baseApk ?: error("XAPK içinde APK dosyası bulunamadı.")
            require(resolvedBase.length() > 0L) { "XAPK içindeki APK dosyası boş." }
            val sourceSize = archive.length()
            archive.delete()
            return XapkImportResult(
                baseApk = resolvedBase,
                bundleDirectory = bundle,
                splitApkCount = splitCount,
                obbCount = obbCount,
                otherEntryCount = otherCount,
                sourceSizeBytes = sourceSize
            )
        } catch (error: Throwable) {
            bundle.deleteRecursively()
            throw error
        }
    }

    private fun displayName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) return cursor.getString(index).orEmpty()
            }
        }
        return uri.lastPathSegment.orEmpty()
    }
}

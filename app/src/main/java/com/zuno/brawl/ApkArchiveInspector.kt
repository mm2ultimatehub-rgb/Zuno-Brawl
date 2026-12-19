package com.zuno.brawl

import java.io.File
import java.util.zip.ZipException
import java.util.zip.ZipFile

/**
 * Read-only structural inspection for APK archives.
 * Does not extract entries or load executable code.
 */
data class ApkArchiveReport(
    val validZip: Boolean,
    val hasManifest: Boolean,
    val dexFiles: Int,
    val nativeLibraries: Int,
    val entryCount: Int,
    val uncompressedBytes: Long,
    val duplicateEntries: List<String>,
    val unsafeEntries: List<String>,
    val warnings: List<String>
) {
    val isStructurallyPlausible: Boolean
        get() = validZip && hasManifest && unsafeEntries.isEmpty()
}

object ApkArchiveInspector {
    fun inspect(file: File): ApkArchiveReport {
        require(file.isFile) { "APK dosyası bulunamadı." }
        require(file.length() > 0L) { "APK dosyası boş." }

        val names = HashSet<String>()
        val duplicates = linkedSetOf<String>()
        val unsafe = linkedSetOf<String>()
        val warnings = mutableListOf<String>()
        var manifest = false
        var dexCount = 0
        var nativeCount = 0
        var entriesCount = 0
        var totalSize = 0L

        try {
            ZipFile(file).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    entriesCount++
                    if (!names.add(name)) duplicates += name
                    if (name.startsWith("/") || name.startsWith("\\") ||
                        name.split('/').any { it == ".." } || name.contains('\\')) {
                        unsafe += name
                    }
                    if (name == "AndroidManifest.xml") manifest = true
                    if (name.matches(Regex("classes(\\d*)\\.dex"))) dexCount++
                    if (name.startsWith("lib/") && name.endsWith(".so")) nativeCount++
                    if (entry.size >= 0L) {
                        totalSize = if (Long.MAX_VALUE - totalSize < entry.size) Long.MAX_VALUE
                        else totalSize + entry.size
                    }
                }
            }
        } catch (error: ZipException) {
            throw IllegalArgumentException("APK arşivi bozuk veya ZIP biçiminde değil.", error)
        } catch (error: SecurityException) {
            throw IllegalArgumentException("APK arşivine erişilemiyor.", error)
        }

        if (!manifest) warnings += "AndroidManifest.xml bulunamadı."
        if (dexCount == 0) warnings += "classes.dex bulunamadı; bu APK split veya kaynak paketi olabilir."
        if (duplicates.isNotEmpty()) warnings += "Tekrarlanan arşiv yolları bulundu."
        if (unsafe.isNotEmpty()) warnings += "Güvenli olmayan arşiv yolları bulundu."
        if (entriesCount == 0) warnings += "Arşiv boş."

        return ApkArchiveReport(
            validZip = true,
            hasManifest = manifest,
            dexFiles = dexCount,
            nativeLibraries = nativeCount,
            entryCount = entriesCount,
            uncompressedBytes = totalSize,
            duplicateEntries = duplicates.toList(),
            unsafeEntries = unsafe.toList(),
            warnings = warnings
        )
    }
}

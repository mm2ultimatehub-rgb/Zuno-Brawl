package com.zuno.brawl

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ApkArchiveInspectorTest {
    private fun zip(vararg entries: String): File {
        val file = File.createTempFile("zuno-inspect-", ".apk")
        ZipOutputStream(file.outputStream()).use { out ->
            entries.forEach { name ->
                out.putNextEntry(ZipEntry(name))
                out.write(byteArrayOf(1, 2, 3))
                out.closeEntry()
            }
        }
        file.deleteOnExit()
        return file
    }

    @Test fun recognizesManifestAndDex() {
        val report = ApkArchiveInspector.inspect(zip("AndroidManifest.xml", "classes.dex", "lib/arm64-v8a/libx.so"))
        assertTrue(report.validZip)
        assertTrue(report.hasManifest)
        assertEquals(1, report.dexFiles)
        assertEquals(1, report.nativeLibraries)
        assertTrue(report.isStructurallyPlausible)
    }

    @Test fun warnsWhenManifestIsMissing() {
        val report = ApkArchiveInspector.inspect(zip("classes.dex"))
        assertFalse(report.hasManifest)
        assertFalse(report.isStructurallyPlausible)
    }

    @Test fun rejectsInvalidArchive() {
        val file = File.createTempFile("zuno-invalid-", ".apk")
        file.writeText("not a zip")
        file.deleteOnExit()
        try {
            ApkArchiveInspector.inspect(file)
            fail("Invalid archive should be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("bozuk"))
        }
    }

    @Test fun flagsUnsafeArchivePaths() {
        val report = ApkArchiveInspector.inspect(zip("AndroidManifest.xml", "../outside.txt"))
        assertFalse(report.isStructurallyPlausible)
        assertTrue(report.unsafeEntries.contains("../outside.txt"))
    }

    @Test fun rejectsMissingFile() {
        try {
            ApkArchiveInspector.inspect(File("/path/that/does/not/exist.apk"))
            fail("Missing file should be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("bulunamadı"))
        }
    }
    @Test fun reportsDuplicateAndEmptyArchiveWarnings() {
        val file = File.createTempFile("zuno-empty-", ".apk")
        ZipOutputStream(file.outputStream()).use { }
        file.deleteOnExit()
        val report = ApkArchiveInspector.inspect(file)
        assertTrue(report.validZip)
        assertFalse(report.hasManifest)
        assertEquals(0, report.entryCount)
        assertTrue(report.warnings.any { it.contains("boş") })
    }

    @Test fun countsOnlyDexFilesWithExactNames() {
        val report = ApkArchiveInspector.inspect(zip("AndroidManifest.xml", "classes.dex", "classes2.dex", "not-classes.dex"))
        assertEquals(2, report.dexFiles)
    }

}

package oneechan.host.install

import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.outputStream
import kotlin.io.path.writeText
import kotlin.test.assertEquals

/** Manifest values as the APK parser prints them: a float attribute comes out as `{4:<its bits>}`. */
class PackageInspectorTest {
    @TempDir
    lateinit var dir: Path

    @Test
    fun `float metadata is read as a number`() {
        assertEquals("1.6", manifestValue("{4:1070386381}"))
        assertEquals("1.4", manifestValue("{4:${1.4f.toRawBits()}}"))
        assertEquals("1.0", manifestValue("{4:${1f.toRawBits()}}"))
        assertEquals("-2.5", manifestValue("{4:${(-2.5f).toRawBits()}}"))
    }

    @Test
    fun `other metadata stays as it is`() {
        for (value in listOf("1.6", "", ".Mangadex", "{4:}", "{4:99999999999}", "{17:1070386381}", "a {4:1070386381}")) {
            assertEquals(value, manifestValue(value))
        }
    }

    @Test
    fun `a jar's lib version is read as a number`() {
        val jar = dir.resolve("ext.jar")
        ZipOutputStream(jar.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            zip.write(
                """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="org.example.ext" android:versionCode="3" android:versionName="1.6.3">
                <application android:label="Tachiyomi: Example"><meta-data android:name="tachiyomix.extensionLib" android:value="{4:1070386381}"/></application>
                </manifest>
                """.trimIndent().toByteArray(),
            )
        }
        assertEquals("1.6", PackageInspector.inspectJar(jar).metaData["tachiyomix.extensionLib"])
    }

    @Test
    fun `an extension installed before the fix gets a readable lib version`() {
        dir.resolve("installed.json").writeText(
            """[{"pkgName":"org.example.ext","name":"Example","versionName":"1.6.3","versionCode":3,"libVersion":"{4:1070386381}","lang":"en",
            "contentWarning":"SAFE","className":"org.example.ext.Example","jarPath":"x.jar","apkSha256":"00","signatureHashes":[],"installedAt":1}]""",
        )
        assertEquals("1.6", InstalledRegistry(dir, Json { ignoreUnknownKeys = true }).get("org.example.ext")?.libVersion)
    }
}

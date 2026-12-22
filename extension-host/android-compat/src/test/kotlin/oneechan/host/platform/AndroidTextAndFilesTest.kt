package oneechan.host.platform

import android.graphics.Point
import android.icu.text.BreakIterator
import android.icu.text.Collator
import android.icu.text.Normalizer2
import android.icu.text.RuleBasedCollator
import android.icu.text.StringSearch
import android.os.LocaleList
import android.os.ParcelFileDescriptor
import android.text.SpannableString
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.text.util.Linkify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.FileNotFoundException
import java.text.StringCharacterIterator
import java.util.Locale
import java.util.regex.Pattern
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AndroidTextAndFilesTest {
    @TempDir
    lateinit var dir: File

    // --- android.icu, called the way extensions call it.

    @Test
    fun `a rule based collator sorts numbers by value and ignores accents and case`() {
        val collator =
            (Collator.getInstance(Locale.ROOT) as RuleBasedCollator).apply {
                strength = Collator.PRIMARY
                numericCollation = true
            }
        assertEquals(listOf("Capítulo 2", "capitulo 10"), listOf("capitulo 10", "Capítulo 2").sortedWith(collator))
        assertEquals(0, collator.compare("Éxito", "exito"))
        assertTrue(collator.equals("A", "a"))
        assertEquals(Collator.PRIMARY, collator.strength)
        assertTrue(collator.getCollationKey("b") > collator.getCollationKey("a"))
        assertEquals(collator, collator.clone())
    }

    @Test
    fun `words are told apart from what is between them`() {
        val words = BreakIterator.getWordInstance(Locale.ENGLISH)
        words.text = StringCharacterIterator("One Piece, 42")
        val found = mutableListOf<Pair<String, Int>>()
        var start = words.first()
        while (true) {
            val end = words.next().takeIf { it != BreakIterator.DONE } ?: break
            found += "One Piece, 42".substring(start, end) to words.ruleStatus
            start = end
        }
        assertEquals(listOf("One", "Piece", "42"), found.filter { it.second != BreakIterator.WORD_NONE }.map { it.first })
        assertEquals(BreakIterator.WORD_NUMBER, found.last().second)
        assertTrue(words.isBoundary(3) && !words.isBoundary(2))
        val characters = BreakIterator.getCharacterInstance().apply { setText("e\u0301a") }
        assertEquals(2, characters.next())
    }

    @Test
    fun `text is searched by the collator's rules`() {
        val collator =
            (Collator.getInstance() as RuleBasedCollator).apply {
                isCaseLevel = true
                strength = Collator.PRIMARY
                decomposition = Collator.NO_DECOMPOSITION
            }
        val search = StringSearch("dummy", StringCharacterIterator("dummy"), collator).apply { isOverlapping = true }
        search.target = StringCharacterIterator("cafe, café, tea")
        search.pattern = "cafe"
        assertEquals(0, search.first())
        assertEquals("cafe", search.matchedText)
        assertEquals(6, search.next())
        assertEquals("café", search.matchedText)
        assertEquals(StringSearch.DONE, search.next())
    }

    @Test
    fun `text is normalized`() {
        assertEquals("strasse 1", Normalizer2.getNFKCCasefoldInstance().normalize("Straße ①"))
        assertEquals("e\u0301", Normalizer2.getNFDInstance().normalize("é"))
        assertFalse(Normalizer2.getNFCInstance().isNormalized("e\u0301"))
    }

    // --- Locales, points, links.

    @Test
    fun `the locale list is the default locale until an extension sets another`() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.JAPAN)
            val list = LocaleList.getDefault()
            assertEquals(listOf(Locale.JAPAN), List(list.size()) { list[it] })
            LocaleList.setDefault(LocaleList.forLanguageTags("pt-BR,en-US"))
            assertEquals("pt-BR,en-US", LocaleList.getDefault().toLanguageTags())
            Locale.setDefault(Locale.KOREA)
            assertEquals("ko-KR", LocaleList.getDefault().toLanguageTags())
            assertTrue(LocaleList.getEmptyLocaleList().isEmpty)
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun `points are values`() {
        val point = Point(3, 4)
        assertEquals(Point(point), point)
        point.offset(1, -1)
        assertTrue(point.equals(4, 3))
        assertEquals("Point(4, 3)", point.toString())
    }

    @Test
    fun `web and mail addresses become links`() {
        val text = SpannableString("See https://example.org/a?b=1, or www.example.com. Mail me@example.net (v1.2, e.g. 3.5)")
        assertTrue(Linkify.addLinks(text, Linkify.WEB_URLS or Linkify.EMAIL_ADDRESSES))
        val links = text.getSpans(0, text.length, URLSpan::class.java).sortedBy { text.getSpanStart(it) }
        assertEquals(listOf("https://example.org/a?b=1", "http://www.example.com", "mailto:me@example.net"), links.map { it.url })
        assertEquals("www.example.com", text.substring(text.getSpanStart(links[1]), text.getSpanEnd(links[1])))
        assertFalse(Linkify.addLinks(SpannableString("nothing here"), Linkify.WEB_URLS))
        assertEquals(text.toString(), "$text")
        assertNotNull(LinkMovementMethod.getInstance())
    }

    @Test
    fun `an extension's own pattern becomes links`() {
        val text = SpannableString("group #42")
        assertTrue(Linkify.addLinks(text, Pattern.compile("#(\\d+)"), "https://example.org/", null) { match, _ -> match.group(1) })
        assertEquals("https://example.org/42", text.getSpans(0, text.length, URLSpan::class.java).single().url)
    }

    // --- Files.

    @Test
    fun `a file is written and read through its descriptor`() {
        val file = File(dir, "a.bin")
        assertFailsWith<FileNotFoundException> { ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY) }
        assertFailsWith<FileNotFoundException> { ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_WRITE_ONLY) }
        val write = ParcelFileDescriptor.MODE_WRITE_ONLY or ParcelFileDescriptor.MODE_CREATE
        ParcelFileDescriptor.AutoCloseOutputStream(ParcelFileDescriptor.open(file, write)).use { it.write(byteArrayOf(1, 2, 3)) }
        ParcelFileDescriptor.AutoCloseOutputStream(ParcelFileDescriptor.open(file, write or ParcelFileDescriptor.MODE_APPEND)).use { it.write(4) }
        val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        assertEquals(4, descriptor.statSize)
        assertContentEquals(byteArrayOf(1, 2, 3, 4), ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() })
        assertFailsWith<IllegalStateException> { descriptor.openFile() }
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode("rwt")).close()
        assertEquals(0, file.length())
    }

    @Test
    fun `a PDF cannot be opened without the app's engine`() {
        val file = File(dir, "a.pdf").apply { writeText("%PDF-1.4") }
        val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        descriptor.use { assertFailsWith<java.io.IOException> { android.graphics.pdf.PdfRenderer(it) } }
    }
}

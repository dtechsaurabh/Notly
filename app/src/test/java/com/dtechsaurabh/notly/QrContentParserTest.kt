package com.dtechsaurabh.notly

import com.dtechsaurabh.notly.qr.QrContent
import com.dtechsaurabh.notly.qr.QrContentParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrContentParserTest {

    @Test
    fun detectsHttpAndWwwUrls() {
        val https = QrContentParser.parse("https://notly.app/docs?x=1") as QrContent.Url
        assertEquals("https://notly.app/docs?x=1", https.url)

        val www = QrContentParser.parse("www.example.com/page") as QrContent.Url
        assertEquals("https://www.example.com/page", www.url)
    }

    @Test
    fun dangerousSchemesAreNeverTreatedAsWebLinks() {
        assertTrue(QrContentParser.parse("javascript:alert(1)") is QrContent.Text)
        assertTrue(QrContentParser.parse("file:///etc/passwd") is QrContent.Other)
        assertTrue(QrContentParser.parse("https://") is QrContent.Text)
    }

    @Test
    fun plainTextAndUnicodeStayText() {
        val text = "Hello नमस्ते 📝: with colon"
        val parsed = QrContentParser.parse(text)
        assertTrue(parsed is QrContent.Text)
        assertEquals(text, parsed.raw)
    }

    @Test
    fun parsesEmailWithSubjectAndBody() {
        val parsed = QrContentParser.parse(
            "mailto:hello@notly.app?subject=Hello%20Notly&body=Line%20one"
        ) as QrContent.Email
        assertEquals("hello@notly.app", parsed.address)
        assertEquals("Hello Notly", parsed.subject)
        assertEquals("Line one", parsed.body)
    }

    @Test
    fun parsesPhoneNumbers() {
        val parsed = QrContentParser.parse("tel:+91 98765 43210") as QrContent.Phone
        assertEquals("+91 98765 43210", parsed.number)
    }

    @Test
    fun parsesSmsWithBody() {
        val parsed = QrContentParser.parse("smsto:+911234567890:See you at 5") as QrContent.Sms
        assertEquals("+911234567890", parsed.number)
        assertEquals("See you at 5", parsed.message)
    }

    @Test
    fun parsesWifiWithEscapedCharacters() {
        val parsed = QrContentParser.parse(
            "WIFI:T:WPA;S:My\\;Network;P:pass\\;word;H:true;;"
        ) as QrContent.Wifi
        assertEquals("My;Network", parsed.ssid)
        assertEquals("WPA", parsed.security)
        assertEquals("pass;word", parsed.password)
        assertTrue(parsed.hidden)
    }

    @Test
    fun parsesVCardContact() {
        val vcard = """
            BEGIN:VCARD
            VERSION:3.0
            FN:Saurabh Kumar
            ORG:DTechSaurabh
            TEL:+91 99999 88888
            EMAIL:saurabh@example.com
            END:VCARD
        """.trimIndent()

        val parsed = QrContentParser.parse(vcard) as QrContent.Contact
        assertEquals("Saurabh Kumar", parsed.name)
        assertEquals("DTechSaurabh", parsed.organization)
        assertEquals(listOf("+91 99999 88888"), parsed.phones)
        assertEquals(listOf("saurabh@example.com"), parsed.emails)
    }

    @Test
    fun emptyAndMalformedContentDoesNotCrash() {
        assertTrue(QrContentParser.parse("") is QrContent.Text)
        assertTrue(QrContentParser.parse("   ") is QrContent.Text)
        assertTrue(QrContentParser.parse("WIFI:broken") is QrContent.Text)
        assertTrue(QrContentParser.parse("mailto:") is QrContent.Text)
        // A broken vCard still yields a contact instead of throwing.
        assertTrue(QrContentParser.parse("BEGIN:VCARD\nbroken") is QrContent.Contact)
    }

    @Test
    fun structuredSchemesAreKeptAsOtherContent() {
        val parsed = QrContentParser.parse("geo:19.0760,72.8777") as QrContent.Other
        assertEquals("geo", parsed.scheme)
    }
}

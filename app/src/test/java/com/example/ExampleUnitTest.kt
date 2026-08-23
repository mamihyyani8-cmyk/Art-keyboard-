package com.example

import com.example.data.EmojiData
import com.example.data.KaomojiData
import com.example.data.UnicodeFontData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testFrakturFontTransformation() {
        val fraktur = UnicodeFontData.getFontById("fraktur_bold")
        val transformed = fraktur.transform("Hello")
        assertEquals("𝕳𝖊𝖑𝖑𝖔", transformed)
    }

    @Test
    fun testScriptFontTransformation() {
        val script = UnicodeFontData.getFontById("script_bold")
        val transformed = script.transform("ABC")
        assertEquals("𝓐𝓑𝓒", transformed)
    }

    @Test
    fun testMonospaceFontTransformation() {
        val mono = UnicodeFontData.getFontById("monospace")
        val transformed = mono.transform("Code123")
        assertEquals("𝙲𝚘𝚍𝚎𝟷𝟸𝟹", transformed)
    }

    @Test
    fun testCircledFontTransformation() {
        val circled = UnicodeFontData.getFontById("circled")
        val transformed = circled.transform("Hi")
        assertEquals("Ⓗⓘ", transformed)
    }

    @Test
    fun testEmojiDataNotEmpty() {
        val emojis = EmojiData.getAllEmojis()
        assertFalse(emojis.isEmpty())
        assertTrue(emojis.contains("🤖"))
        assertTrue(emojis.contains("😀"))
    }

    @Test
    fun testKaomojiDataNotEmpty() {
        val groups = KaomojiData.groups
        assertFalse(groups.isEmpty())
        val firstGroup = groups.first()
        assertFalse(firstGroup.items.isEmpty())
    }
}

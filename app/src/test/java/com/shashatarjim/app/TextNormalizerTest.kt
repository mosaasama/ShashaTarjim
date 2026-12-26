package com.shashatarjim.app

import com.shashatarjim.app.engine.TextNormalizer
import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {

    @Test
    fun normalizesIraqiJilfiCharactersAndElongation() {
        assertEquals("كاعد", TextNormalizer.normalizeForLookup("گاعد"))
        assertEquals("جان", TextNormalizer.normalizeForLookup("چان"))
        assertEquals("هلا", TextNormalizer.normalizeForLookup("هلااااا"))
        assertEquals("شلونك", TextNormalizer.normalizeAggressive("شلووونك"))
        assertEquals("كلش", TextNormalizer.normalizeAggressive("كلللش"))
    }

    @Test
    fun detectsMajorLanguagesAndKurdishSorani() {
        assertEquals("ar", TextNormalizer.detectLanguage("شدتسوي هسة يا معود؟"))
        assertEquals("ku", TextNormalizer.detectLanguage("چۆنی؟ دەست خۆش"))
        assertEquals("de", TextNormalizer.detectLanguage("Kein Bock heute, Alter!"))
        assertEquals("tr", TextNormalizer.detectLanguage("Boş ver kanka, naber?"))
        assertEquals("en", TextNormalizer.detectLanguage("What's up bro, no cap"))
    }
}

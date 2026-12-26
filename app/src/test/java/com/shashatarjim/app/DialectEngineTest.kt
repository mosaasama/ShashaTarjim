package com.shashatarjim.app

import com.shashatarjim.app.engine.DialectDictionaryRepository
import com.shashatarjim.app.engine.HybridTranslationEngine
import com.shashatarjim.app.model.TranslationMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class DialectEngineTest {

    private lateinit var repo: DialectDictionaryRepository
    private lateinit var engine: HybridTranslationEngine

    @Before
    fun setup() {
        repo = DialectDictionaryRepository()
        val assetsDir = File("src/main/assets/dialects")
        val jsonPacks = assetsDir.listFiles { f -> f.extension == "json" }
            ?.sortedBy { it.name }
            ?.map { it.readText(Charsets.UTF_8) }
            .orEmpty()
        assertTrue("Expected bundled dialect JSON packs", jsonPacks.isNotEmpty())
        repo.loadFromJsonStrings(jsonPacks)
        engine = HybridTranslationEngine(repo, modelManager = null)
    }

    @Test
    fun translatesIraqiJilfiToFormalArabic() = runBlocking {
        val res = engine.translate(
            rawText = "شدتسوي",
            requestedSourceLang = "ar",
            targetLang = "ar",
            mode = TranslationMode.COL_TO_FORMAL
        )
        assertEquals("ماذا تفعل الآن؟", res.formalTranslation)
        assertEquals("عراقي جلفي", res.detectedDialectTag)
    }

    @Test
    fun translatesIraqiJilfiSentenceWithMultipleMatches() = runBlocking {
        val res = engine.translate(
            rawText = "دير بالك هسة ماكو وقت",
            requestedSourceLang = "ar",
            targetLang = "ar",
            mode = TranslationMode.COL_TO_FORMAL
        )
        assertTrue("Should detect multiple Iraqi Jilfi terms", res.matchedTerms.size >= 3)
        assertTrue(res.formalTranslation.contains("انتبه"))
        assertTrue(res.formalTranslation.contains("الآن"))
    }

    @Test
    fun translatesEnglishSlangToIraqiJilfi() = runBlocking {
        val res = engine.translate(
            rawText = "no cap",
            requestedSourceLang = "en",
            targetLang = "ar",
            mode = TranslationMode.FORMAL_TO_COL,
            preferIraqiJilfi = true
        )
        assertTrue(res.colloquialTranslation.contains("صدگ"))
        assertEquals("English Slang", res.detectedDialectTag)
    }

    @Test
    fun translatesGermanAndTurkishSlangToIraqiJilfi() = runBlocking {
        val deRes = engine.translate("kein bock", "de", "ar", TranslationMode.FORMAL_TO_COL, true)
        assertTrue(deRes.colloquialTranslation.contains("مالي خلك"))

        val trRes = engine.translate("boş ver", "tr", "ar", TranslationMode.FORMAL_TO_COL, true)
        assertTrue(trRes.colloquialTranslation.contains("عوفها"))
    }

    @Test
    fun translatesKurdishSoraniPhraseOffline() = runBlocking {
        val kuRes = engine.translate("دەست خۆش", "ku", "ar", TranslationMode.COL_TO_FORMAL, true)
        assertTrue(kuRes.formalTranslation.contains("سلمت يداك"))
        assertTrue(kuRes.colloquialTranslation.contains("عاشت ايدك"))
    }

    @Test
    fun cachesRepeatedTranslationsForInstantResponse() = runBlocking {
        val first = engine.translate("شكو ماكو", "ar", "en", TranslationMode.COL_TO_FORMAL)
        val second = engine.translate("شكو ماكو", "ar", "en", TranslationMode.COL_TO_FORMAL)
        assertEquals(first.primaryTranslation, second.primaryTranslation)
        assertTrue("Second call must hit LRU cache", second.fromCache)
        assertTrue("Cache hit counter should increment", engine.cacheHits.get() >= 1)
    }
}

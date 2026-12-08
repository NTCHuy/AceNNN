package org.acennn.android.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset

class AceModelsTest {

    @Test
    fun `record metrics and compute summary accurately`() {
        var state = createDefaultState("en")
        val now = 1_765_000_000_000L

        state = recordRedirect(state, source = "hardware_key", nowMillis = now, zoneId = ZoneOffset.UTC)
        state = recordActionCompleted(state, hobbyId = "hydration", nowMillis = now, zoneId = ZoneOffset.UTC)
        state = recordUrgeSurfed(state, nowMillis = now, zoneId = ZoneOffset.UTC)
        state = recordTrigger(state, triggerKey = "stressed", nowMillis = now, zoneId = ZoneOffset.UTC)

        val summary = computeResilienceSummary(state, nowMillis = now, zoneId = ZoneOffset.UTC)
        assertEquals(1, summary.totalRedirects)
        assertEquals(1, summary.totalActionsDone)
        assertEquals(1, summary.totalUrgesSurfed)
        assertEquals(2, summary.todayWins)
        assertEquals(1, summary.activeResilientDays)
        assertEquals(1, summary.triggerCounts["stressed"])
    }

    @Test
    fun `imports browser extension acennn_state_v1 json cleanly`() {
        val extensionBackup = """
            {
              "version": "0.2.0",
              "language": "vi",
              "theme": "dark",
              "onboardingCompleted": true,
              "hobbies": [
                {
                  "id": "guitar-music",
                  "emoji": "🎸",
                  "name": "Đàn Guitar",
                  "microAction": "Đánh 1 hợp âm C",
                  "completions": 4
                }
              ],
              "ifThenPlan": {
                "triggerContext": "lúc khuya",
                "hobbyId": "guitar-music"
              },
              "customMemes": [
                {
                  "id": "ext_cm_1",
                  "tag": { "en": "CUSTOM", "vi": "RIÊNG" },
                  "headline": { "en": "Keep going", "vi": "Tiếp tục nhé" },
                  "punchline": "No guilt"
                }
              ],
              "settings": {
                "defaultBlocklistEnabled": true,
                "customDomains": ["example.com"],
                "memeSync": { "enabled": false, "includeBuiltin": true }
              },
              "stats": {
                "totalRedirects": 7,
                "totalActionsDone": 5,
                "totalUrgesSurfed": 2,
                "activeDays": ["2026-12-06"]
              },
              "events": []
            }
        """.trimIndent()

        val result = validateAndParseImportJson(extensionBackup)
        assertTrue(result.valid)
        val imported = result.state
        assertNotNull(imported)
        assertEquals("vi", imported!!.language)
        assertEquals("dark", imported.theme)
        assertEquals(7, imported.stats.totalRedirects)
        assertEquals("Tiếp tục nhé", imported.customMemes.first().headline)
        assertEquals("RIÊNG", imported.customMemes.first().tag)

        // Default Android online feed stays off unless explicitly enabled
        assertFalse(imported.androidSettings.onlineMemesEnabled)
        assertTrue(imported.ifThenProfiles.isNotEmpty())
        assertEquals("any", imported.ifThenProfiles.first().triggerKey)
    }

    @Test
    fun `resolves reason-matched if-then profile with fallback to default`() {
        val state = createDefaultState("en")
        val bored = resolveIfThenProfile(state, "bored")
        assertTrue(bored.matchedByReason)
        assertEquals("movement", bored.profile.hobbyId)

        val stressed = resolveIfThenProfile(state, "stressed")
        assertFalse(stressed.matchedByReason)
        assertEquals("hydration", stressed.profile.hobbyId)
    }

    @Test
    fun `rejects invalid backup json missing hobbies or stats`() {
        val bad = validateAndParseImportJson("""{"language":"en"}""")
        assertFalse(bad.valid)
    }
}

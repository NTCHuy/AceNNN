package org.acennn.android.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemeFeedSyncerTest {

    @Test
    fun `cleanMemeTitle strips bracketed prefixes`() {
        assertEquals(
            "It always seems impossible until it's done.",
            cleanMemeTitle("[Image] [OC] It always seems impossible until it's done."),
        )
    }

    @Test
    fun `isSafeImageUrl only allows https image URLs`() {
        assertTrue(isSafeImageUrl("https://i.redd.it/sample.jpg"))
        assertTrue(isSafeImageUrl("https://cdn.example.org/pic.PNG"))
        assertFalse(isSafeImageUrl("http://i.redd.it/sample.jpg"))
        assertFalse(isSafeImageUrl("https://example.com/page.html"))
        assertFalse(isSafeImageUrl("javascript:alert(1)"))
    }

    @Test
    fun `parseMemeFeedPayload strictly filters out nsfw and spoiler items`() {
        val json = """
            {
              "memes": [
                {
                  "postLink": "https://reddit.com/r/wholesome/1",
                  "subreddit": "wholesomememes",
                  "title": "[Image] Wholesome cat nap",
                  "url": "https://i.redd.it/cat.jpg",
                  "nsfw": false,
                  "spoiler": false,
                  "author": "kind_user"
                },
                {
                  "subreddit": "wholesomememes",
                  "title": "Blocked nsfw item",
                  "url": "https://i.redd.it/bad.jpg",
                  "nsfw": true,
                  "spoiler": false
                },
                {
                  "subreddit": "wholesomememes",
                  "title": "Blocked spoiler item",
                  "url": "https://i.redd.it/spoiler.jpg",
                  "nsfw": false,
                  "spoiler": true
                }
              ]
            }
        """.trimIndent()

        val items = parseMemeFeedPayload(json, sourceId = "meme-api-wholesome")
        assertEquals(1, items.size)
        assertEquals("Wholesome cat nap", items.first().headline)
        assertEquals("r/wholesomememes", items.first().tag)
        assertEquals("u/kind_user", items.first().punchline)
    }

    @Test
    fun `interleaveSourceItems mixes enabled feeds round robin`() {
        val a = listOf(
            CachedMemeItem("a1", "srcA", headline = "A1"),
            CachedMemeItem("a2", "srcA", headline = "A2"),
        )
        val b = listOf(
            CachedMemeItem("b1", "srcB", headline = "B1"),
            CachedMemeItem("b2", "srcB", headline = "B2"),
        )
        val mixed = interleaveSourceItems(listOf("srcA", "srcB"), mapOf("srcA" to a, "srcB" to b), maxItems = 4)
        assertEquals(listOf("a1", "b1", "a2", "b2"), mixed.map { it.id })
    }
}

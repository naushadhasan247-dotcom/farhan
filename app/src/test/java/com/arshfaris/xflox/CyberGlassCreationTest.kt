package com.arshfaris.xflox

import com.arshfaris.xflox.data.LocationPlacesService
import com.arshfaris.xflox.data.OnlineMusicService
import com.arshfaris.xflox.model.AppUpdateConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CyberGlassCreationTest {

    @Test
    fun nominatimSearchJsonParsesValidPlacesAndSkipsBadEntries() {
        val sampleJson = """
            [
              {
                "display_name": "India Gate, Kartavya Path, New Delhi, Delhi, 110001, India",
                "lat": "28.6129",
                "lon": "77.2295",
                "name": "India Gate",
                "address": {
                  "attraction": "India Gate",
                  "city": "New Delhi",
                  "state": "Delhi",
                  "country": "India"
                }
              },
              {
                "display_name": "",
                "lat": "0",
                "lon": "0"
              }
            ]
        """.trimIndent()

        val places = LocationPlacesService.parseNominatimSearchJson(sampleJson)
        assertEquals(1, places.size)
        assertEquals("India Gate", places[0].name)
        assertEquals(28.6129, places[0].lat, 0.0001)
        assertEquals(77.2295, places[0].lng, 0.0001)
        assertTrue(places[0].cityArea.contains("New Delhi"))
    }

    @Test
    fun nominatimReverseJsonHandlesMalformedOrEmptyInputGracefully() {
        assertTrue(LocationPlacesService.parseNominatimReverseJson("", 0.0, 0.0).isEmpty())
        assertTrue(LocationPlacesService.parseNominatimReverseJson("{not json", 0.0, 0.0).isEmpty())
    }

    @Test
    fun onlineMusicCategoriesMatchRequestedGenresWithoutCountBadge() {
        val categories = OnlineMusicService.CURATED_CATEGORIES
        assertTrue(categories.contains("Phonk & Funk Slowed"))
        assertTrue(categories.contains("Hindi & Bollywood"))
        assertTrue(categories.contains("Urdu Naat & Nasheed"))
        assertTrue(categories.contains("English & Global Pop"))
        assertTrue(categories.none { it.contains("500+") })

        val phonkQueries = OnlineMusicService.queriesForCategory("Phonk & Funk Slowed")
        assertTrue(phonkQueries.any { it.contains("manasha", ignoreCase = true) })
        assertTrue(phonkQueries.any { it.contains("funk village", ignoreCase = true) })
        assertTrue(phonkQueries.any { it.contains("automotivo", ignoreCase = true) })
    }

    @Test
    fun forceUpdateComparesVersionCodeProperly() {
        val config = AppUpdateConfig(
            minRequiredVersionCode = 5,
            latestVersionCode = 6,
            latestVersionName = "1.0.6",
            forceUpdate = true
        )
        assertTrue(config.requiresForceUpdate(currentVersionCode = 4, currentVersionName = "1.0.4"))
        assertFalse(config.requiresForceUpdate(currentVersionCode = 6, currentVersionName = "1.0.6"))
        assertFalse(config.requiresForceUpdate(currentVersionCode = 7, currentVersionName = "1.0.7"))
    }
}

package com.example

import com.example.model.GameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogIntegrity_matchesArtBible() {
        assertEquals(75, GameCatalog.items.size)
        assertEquals(24, GameCatalog.skills.size)
        assertEquals(16, GameCatalog.monsters.size)
        assertEquals(6, GameCatalog.zones.size)
        assertNotNull(GameCatalog.monsterMap["gal_farion"])
        assertNotNull(GameCatalog.monsterMap["laplace_fragment"])
    }
}

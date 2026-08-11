package com.example.amberhome

import com.example.amberhome.data.sign.IslSignSeedData
import com.example.amberhome.domain.sign.SignCategory
import com.example.amberhome.domain.sign.matches
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IslSignSeedDataTest {

    @Test
    fun seedData_containsSigns() {
        val signs = IslSignSeedData.signs
        assertTrue("Seed data should contain signs", signs.isNotEmpty())
        assertTrue("Seed data should contain at least 100 items", signs.size >= 100)
    }

    @Test
    fun seedData_hasUniqueIds() {
        val signs = IslSignSeedData.signs
        val uniqueIds = signs.map { it.signId }.toSet()
        assertEquals("All sign IDs must be unique", signs.size, uniqueIds.size)
    }

    @Test
    fun seedData_includesAlphabetAndNumbers() {
        val signs = IslSignSeedData.signs
        val categories = signs.map { it.category }.toSet()
        assertTrue(categories.contains(SignCategory.ALPHABET))
        assertTrue(categories.contains(SignCategory.NUMBERS))
        assertTrue(categories.contains(SignCategory.GREETINGS))
    }

    @Test
    fun signEntry_matchesSearchQuery() {
        val signs = IslSignSeedData.signs
        val helloSign = signs.find { it.name.equals("Hello", ignoreCase = true) }
        assertNotNull("Hello sign should exist", helloSign)
        assertTrue(helloSign!!.matches("hello"))
        assertTrue(helloSign.matches("HEL"))
        assertFalse(helloSign.matches("nonexistentterm123"))
    }
}

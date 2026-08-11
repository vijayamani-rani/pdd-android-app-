package com.example.amberhome

import com.example.amberhome.data.history.DemoHistoryRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoHistoryRepositoryTest {

    @Test
    fun addEntry_storesAndRetrievesHistory() {
        val repo = DemoHistoryRepository()
        
        repo.addEntry("sign_hello", "Hello", 0.95f)
        repo.addEntry("sign_thankyou", "Thank You", 0.88f)

        var retrievedCount = 0
        repo.getHistory { history ->
            retrievedCount = history.size
            assertEquals(2, history.size)
            assertEquals("sign_thankyou", history[0].signId)
            assertEquals("Thank You", history[0].signName)
            assertEquals("sign_hello", history[1].signId)
        }

        assertEquals(2, retrievedCount)
    }

    @Test
    fun historyLimit_capsAt50Entries() {
        val repo = DemoHistoryRepository()
        repeat(60) { i ->
            repo.addEntry("sign_$i", "Sign $i", 0.90f)
        }

        repo.getHistory { history ->
            assertTrue("History size must not exceed 50 entries", history.size <= 50)
            assertEquals("sign_59", history.first().signId)
        }
    }
}

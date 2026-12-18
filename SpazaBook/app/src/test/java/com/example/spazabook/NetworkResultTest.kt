package com.example.spazabook.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for NetworkResult
 *
 * Verifies that each state carries the right data
 */
class NetworkResultTest {

    @Test
    fun `success holds data`() {
        val result = NetworkResult.Success("hello")

        assertEquals(
            "hello",
            result.data
        )
    }

    @Test
    fun `error holds message`() {
        val result =
            NetworkResult.Error("Network timeout")

        assertEquals(
            "Network timeout",
            result.message
        )
    }

    @Test
    fun `loading is singleton`() {

        assertTrue(
            NetworkResult.Loading ===
                    NetworkResult.Loading
        )
    }

    @Test
    fun `null data can be wrapped in success`() {

        val result =
            NetworkResult.Success<String?>(null)

        assertNull(result.data)
    }

    @Test
    fun `when expression handles all result states`() {

        fun describe(
            result: NetworkResult<String>
        ): String =
            when (result) {
                is NetworkResult.Success ->
                    "success"

                is NetworkResult.Error ->
                    "error"

                is NetworkResult.Loading ->
                    "loading"
            }

        assertEquals(
            "success",
            describe(NetworkResult.Success("ok"))
        )

        assertEquals(
            "error",
            describe(NetworkResult.Error("oops"))
        )

        assertEquals(
            "loading",
            describe(NetworkResult.Loading)
        )
    }
}
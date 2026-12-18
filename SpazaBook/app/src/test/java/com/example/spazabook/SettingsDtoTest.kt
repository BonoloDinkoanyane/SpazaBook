package com.example.spazabook

import com.example.spazabook.data.Models.UpdateProfileRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SettingsDtoTest {

    @Test
    fun `profile request preserves display name`() {

        val request = UpdateProfileRequest(
            displayName = "Jordan",
            phone = null,
            shopName = null,
            language = 0
        )

        assertEquals(
            "Jordan",
            request.displayName
        )
    }

    @Test
    fun `profile request preserves phone number`() {

        val request = UpdateProfileRequest(
            displayName = null,
            phone = "0821234567",
            shopName = null,
            language = 0
        )

        assertEquals(
            "0821234567",
            request.phone
        )
    }

    @Test
    fun `profile request preserves shop name`() {

        val request = UpdateProfileRequest(
            displayName = null,
            phone = null,
            shopName = "SpazaBook Store",
            language = 0
        )

        assertEquals(
            "SpazaBook Store",
            request.shopName
        )
    }

    @Test
    fun `profile request preserves language selection`() {

        val request = UpdateProfileRequest(
            displayName = null,
            phone = null,
            shopName = null,
            language = 1
        )

        assertEquals(
            1,
            request.language
        )
    }

    @Test
    fun `profile request supports all fields together`() {

        val request = UpdateProfileRequest(
            displayName = "Jordan",
            phone = "0821234567",
            shopName = "SpazaBook Store",
            language = 2
        )

        assertEquals("Jordan", request.displayName)
        assertEquals("0821234567", request.phone)
        assertEquals("SpazaBook Store", request.shopName)
        assertEquals(2, request.language)
    }

    @Test
    fun `profile request accepts nullable fields`() {

        val request = UpdateProfileRequest(
            displayName = null,
            phone = null,
            shopName = null,
            language = 0
        )

        assertNotNull(request)
        assertEquals(0, request.language)
    }
}
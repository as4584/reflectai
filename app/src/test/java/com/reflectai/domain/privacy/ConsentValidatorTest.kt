package com.reflectai.domain.privacy

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for ConsentValidator
 * Validates: Single Responsibility, consent validation logic
 */
class ConsentValidatorTest {
    
    private val validator = ConsentValidator()
    
    @Test
    fun `validateDeletionConsent succeeds with valid input`() {
        val result = validator.validateDeletionConsent(
            userConsent = true,
            confirmationText = "DELETE"
        )
        
        assertTrue(result.isSuccess)
    }
    
    @Test
    fun `validateDeletionConsent fails without user consent`() {
        val result = validator.validateDeletionConsent(
            userConsent = false,
            confirmationText = "DELETE"
        )
        
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("User consent required") == true)
    }
    
    @Test
    fun `validateDeletionConsent fails with wrong confirmation text`() {
        val result = validator.validateDeletionConsent(
            userConsent = true,
            confirmationText = "delete"
        )
        
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("DELETE") == true)
    }
    
    @Test
    fun `validateDeletionConsent fails with empty confirmation text`() {
        val result = validator.validateDeletionConsent(
            userConsent = true,
            confirmationText = ""
        )
        
        assertTrue(result.isFailure)
    }
    
    @Test
    fun `validateExportConsent succeeds with user consent`() {
        val result = validator.validateExportConsent(userConsent = true)
        
        assertTrue(result.isSuccess)
    }
    
    @Test
    fun `validateExportConsent fails without user consent`() {
        val result = validator.validateExportConsent(userConsent = false)
        
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("export") == true)
    }
}

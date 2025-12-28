package com.reflectai.domain.privacy

/**
 * Consent Validator - validates user consent for sensitive operations
 * SOLID: Single Responsibility - only validates consent
 */
class ConsentValidator {
    
    /**
     * Validate consent for data deletion
     * @param userConsent Boolean flag indicating user wants to proceed
     * @param confirmationText User must type exact confirmation string
     * @param requiredText Required confirmation text
     * @return true if consent is valid
     */
    fun validateDeletionConsent(
        userConsent: Boolean,
        confirmationText: String,
        requiredText: String = "DELETE"
    ): Result<Unit> {
        if (!userConsent) {
            return Result.failure(IllegalStateException("User consent required"))
        }
        
        if (confirmationText != requiredText) {
            return Result.failure(IllegalStateException("Confirmation text must be '$requiredText'"))
        }
        
        return Result.success(Unit)
    }
    
    /**
     * Validate consent for data export
     * @param userConsent Boolean flag indicating user wants to proceed
     * @return true if consent is valid
     */
    fun validateExportConsent(userConsent: Boolean): Result<Unit> {
        if (!userConsent) {
            return Result.failure(IllegalStateException("User consent required for data export"))
        }
        
        return Result.success(Unit)
    }
}

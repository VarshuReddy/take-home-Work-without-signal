package com.example.fieldvisits.sync

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSyncPolicyTest {
    @Test
    fun firstAttemptFailsTemporarily() {
        assertTrue(DemoSyncPolicy.shouldFailThisAttempt(previousAttempts = 0))
    }

    @Test
    fun retryAfterAFailureCanSucceed() {
        assertFalse(DemoSyncPolicy.shouldFailThisAttempt(previousAttempts = 1))
    }
}

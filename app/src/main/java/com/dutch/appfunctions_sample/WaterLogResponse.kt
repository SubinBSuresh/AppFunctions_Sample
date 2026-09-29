package com.dutch.appfunctions_sample

import androidx.appfunctions.AppFunctionSerializable

/**
 * Response object returned after logging water intake or checking daily water consumption.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class WaterLogResponse(
    /** The amount of water added in the most recent entry, in milliliters. */
    val amountAddedMl: Int,
    /** The total accumulated water consumed today, in milliliters. */
    val totalToday: Int,
    /** A user-friendly result summary message. */
    val successMessage: String
)

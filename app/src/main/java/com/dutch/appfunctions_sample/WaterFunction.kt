package com.dutch.appfunctions_sample

import android.content.Context
import android.util.Log
import androidx.appfunctions.AppFunctionContext
import androidx.appfunctions.service.AppFunction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * AppFunction provider class for tracking daily water intake.
 */
class WaterFunction {
    private val TAG = "Dutch__WaterFunction"
    private val sharedPref = "WaterPref"

    /**
     * Logs the amount of water consumed in milliliters and updates the daily total.
     *
     * @param appFunctionContext The execution context provided by the system.
     * @param amountMl The amount of water consumed in milliliters (e.g., 250 for a glass of water).
     * @return A [WaterLogResponse] containing the amount added, current daily total, and a success message.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun logWaterIntake(
        appFunctionContext: AppFunctionContext,
        amountMl: Int
    ): WaterLogResponse = withContext(Dispatchers.IO) {
        Log.i(TAG, "logWaterIntake: $amountMl")

        val targetContext = appFunctionContext.context
        val prefs = targetContext.getSharedPreferences(sharedPref, Context.MODE_PRIVATE)

        val currentTotal = prefs.getInt("total", 0)
        val newTotal = currentTotal + amountMl

        prefs.edit().putInt("total", newTotal).apply()
        val successMessage = "Logged $amountMl ml. You've had $newTotal ml today!"
        WaterLogResponse(amountMl, newTotal, successMessage)
    }

    /**
     * Retrieves the current total water intake logged for today.
     *
     * @param appFunctionContext The execution context provided by the system.
     * @return A [WaterLogResponse] containing 0 for amount added, current daily total, and a summary message.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getTodayWaterIntake(
        appFunctionContext: AppFunctionContext
    ): WaterLogResponse = withContext(Dispatchers.IO) {
        Log.i(TAG, "getTodayWaterIntake")

        val targetContext = appFunctionContext.context
        val prefs = targetContext.getSharedPreferences(sharedPref, Context.MODE_PRIVATE)

        val currentTotal = prefs.getInt("total", 0)
        val summaryMessage = "You have consumed $currentTotal ml of water today."
        WaterLogResponse(0, currentTotal, summaryMessage)
    }
}

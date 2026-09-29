package com.dutch.appfunctions_sample

import android.app.appfunctions.AppFunctionException
import android.app.appfunctions.AppFunctionManager
import android.app.appfunctions.ExecuteAppFunctionRequest
import android.app.appfunctions.ExecuteAppFunctionResponse
import android.app.appsearch.GenericDocument
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.OutcomeReceiver
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private val TAG = "Dutch__MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnLogWater = findViewById<Button>(R.id.btn_log_water)
        val btnGetWater = findViewById<Button>(R.id.btn_get_water)
        val tvResult = findViewById<TextView>(R.id.tv_result)

        btnLogWater.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 36) {
                executeLogWaterAppFunction(250, tvResult)
            } else {
                Toast.makeText(this, "AppFunctions requires Android 16 (API 36)", Toast.LENGTH_SHORT).show()
            }
        }

        btnGetWater.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 36) {
                executeGetTodayWaterAppFunction(tvResult)
            } else {
                Toast.makeText(this, "AppFunctions requires Android 16 (API 36)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @RequiresApi(36)
    private fun executeLogWaterAppFunction(amountMl: Int, resultView: TextView) {
        val appFunctionManager = getSystemService(AppFunctionManager::class.java)
        if (appFunctionManager == null) {
            resultView.text = "Error: AppFunctionManager service not found on device"
            return
        }

        val targetPackage = packageName
        val functionId = "$packageName.WaterFunction#logWaterIntake"

        val paramsDoc = GenericDocument.Builder<GenericDocument.Builder<*>>("", "", "")
            .setPropertyLong("amountMl", amountMl.toLong())
            .build()

        val request = ExecuteAppFunctionRequest.Builder(targetPackage, functionId)
            .setParameters(paramsDoc)
            .build()

        resultView.text = "Executing AppFunction via AppFunctionManager..."

        appFunctionManager.executeAppFunction(
            request,
            Executors.newSingleThreadExecutor(),
            CancellationSignal(),
            object : OutcomeReceiver<ExecuteAppFunctionResponse, AppFunctionException> {
                override fun onResult(result: ExecuteAppFunctionResponse) {
                    val resultDoc = result.resultDocument
                    val returnDoc = resultDoc.getPropertyDocument(ExecuteAppFunctionResponse.PROPERTY_RETURN_VALUE)
                        ?: resultDoc

                    val total = returnDoc.getPropertyLong("totalToday")
                    val added = returnDoc.getPropertyLong("amountAddedMl")
                    val msg = returnDoc.getPropertyString("successMessage") ?: "Success"

                    // Read SharedPreferences directly in MainActivity to verify background execution
                    val prefs = getSharedPreferences("WaterPref", MODE_PRIVATE)
                    val prefsTotal = prefs.getInt("total", -1)

                    Log.i(TAG, "AppFunction Result: $msg | totalToday=$total | prefsTotal=$prefsTotal")
                    runOnUiThread {
                        resultView.text = "AppFunction Execution SUCCESS!\n\nMessage: $msg\nAdded: $added ml\nDaily Total (Response): $total ml\nDaily Total (Pref Verification): $prefsTotal ml"
                    }
                }

                override fun onError(error: AppFunctionException) {
                    Log.e(TAG, "AppFunction Execution Failed", error)
                    runOnUiThread {
                        resultView.text = "AppFunction Execution Failed:\n${error.message} (ErrorCode: ${error.errorCode})"
                    }
                }
            }
        )
    }

    @RequiresApi(36)
    private fun executeGetTodayWaterAppFunction(resultView: TextView) {
        val appFunctionManager = getSystemService(AppFunctionManager::class.java)
        if (appFunctionManager == null) {
            resultView.text = "Error: AppFunctionManager service not found on device"
            return
        }

        val targetPackage = packageName
        val functionId = "$packageName.WaterFunction#getTodayWaterIntake"

        val paramsDoc = GenericDocument.Builder<GenericDocument.Builder<*>>("", "", "").build()

        val request = ExecuteAppFunctionRequest.Builder(targetPackage, functionId)
            .setParameters(paramsDoc)
            .build()

        resultView.text = "Querying AppFunction via AppFunctionManager..."

        appFunctionManager.executeAppFunction(
            request,
            Executors.newSingleThreadExecutor(),
            CancellationSignal(),
            object : OutcomeReceiver<ExecuteAppFunctionResponse, AppFunctionException> {
                override fun onResult(result: ExecuteAppFunctionResponse) {
                    val resultDoc = result.resultDocument
                    val returnDoc = resultDoc.getPropertyDocument(ExecuteAppFunctionResponse.PROPERTY_RETURN_VALUE)
                        ?: resultDoc

                    val total = returnDoc.getPropertyLong("totalToday")
                    val msg = returnDoc.getPropertyString("successMessage") ?: "Success"

                    val prefs = getSharedPreferences("WaterPref", MODE_PRIVATE)
                    val prefsTotal = prefs.getInt("total", -1)

                    Log.i(TAG, "AppFunction Query Result: $msg | totalToday=$total | prefsTotal=$prefsTotal")
                    runOnUiThread {
                        resultView.text = "AppFunction Query SUCCESS!\n\nMessage: $msg\nDaily Total (Response): $total ml\nDaily Total (Pref Verification): $prefsTotal ml"
                    }
                }

                override fun onError(error: AppFunctionException) {
                    Log.e(TAG, "AppFunction Query Failed", error)
                    runOnUiThread {
                        resultView.text = "AppFunction Query Failed:\n${error.message} (ErrorCode: ${error.errorCode})"
                    }
                }
            }
        )
    }
}

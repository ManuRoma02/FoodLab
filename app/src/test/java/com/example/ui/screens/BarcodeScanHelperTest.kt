package com.example.ui.screens

import com.google.mlkit.common.MlKitException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BarcodeScanHelperTest {

    @Test
    fun appNameUnavailable_isNotMisclassifiedAsModuleDownload() {
        val action = classifyBarcodeScanError(
            mlKitErrorCode = MlKitException.CODE_SCANNER_APP_NAME_UNAVAILABLE,
            rawMessage = "App name is unavailable"
        )
        assertTrue(action is BarcodeScanFailureAction.ShowMessage)
        val message = (action as BarcodeScanFailureAction.ShowMessage).message
        assertTrue(message.contains("Nome app non leggibile"))
    }

    @Test
    fun cameraPermissionDenied_isNotMisclassifiedAsModuleDownload() {
        val action = classifyBarcodeScanError(
            mlKitErrorCode = MlKitException.CODE_SCANNER_CAMERA_PERMISSION_NOT_GRANTED,
            rawMessage = "Camera permission unavailable"
        )
        assertTrue(action is BarcodeScanFailureAction.ShowMessage)
        val message = (action as BarcodeScanFailureAction.ShowMessage).message
        assertTrue(message.contains("Permesso fotocamera negato"))
    }

    @Test
    fun scannerUnavailable_requestsModuleInstall() {
        val action = classifyBarcodeScanError(
            mlKitErrorCode = MlKitException.CODE_SCANNER_UNAVAILABLE,
            rawMessage = "Waiting for module"
        )
        assertEquals(
            BarcodeScanFailureAction.RequestModuleInstall(MlKitException.CODE_SCANNER_UNAVAILABLE),
            action
        )
    }

    @Test
    fun cancelledCode_isIgnoredEvenWithModuleText() {
        val action = classifyBarcodeScanError(
            mlKitErrorCode = MlKitException.CODE_SCANNER_CANCELLED,
            rawMessage = "User cancelled while module unavailable"
        )
        assertEquals(BarcodeScanFailureAction.IgnoreCancelled, action)
    }

    @Test
    fun nullCode_fallsBackToSubstringDetection() {
        assertEquals(
            BarcodeScanFailureAction.RequestModuleInstall(null),
            classifyBarcodeScanError(null, "Scanner module unavailable")
        )
        assertEquals(
            BarcodeScanFailureAction.IgnoreCancelled,
            classifyBarcodeScanError(null, "Operation canceled")
        )
        assertTrue(
            classifyBarcodeScanError(null, "Unexpected error") is BarcodeScanFailureAction.ShowMessage
        )
    }
}

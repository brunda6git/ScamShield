package com.scamshield.app.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

object OcrReader {

    fun read(
        context: Context,
        uri: Uri,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { onResult(it.text) }
                .addOnFailureListener { onError("Could not read text from that image") }
        } catch (e: Exception) {
            onError("Could not open that image")
        }
    }
}
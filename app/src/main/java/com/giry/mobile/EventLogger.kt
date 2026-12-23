package com.giry.mobile

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.util.UUID

object EventLogger {
    private const val FILE_NAME = "events.jsonl"

    @Synchronized
    fun log(context: Context, event: String) {
        val row = JSONObject().apply {
            put("id", UUID.randomUUID().toString())
            put("event", event)
            put("timestamp_ms", System.currentTimeMillis())
        }
        File(context.filesDir, FILE_NAME).appendText(row.toString() + "\n")
    }

    fun file(context: Context): File = File(context.filesDir, FILE_NAME)
}

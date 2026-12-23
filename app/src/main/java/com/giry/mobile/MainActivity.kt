package com.giry.mobile

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import java.io.BufferedWriter
import java.io.OutputStreamWriter

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var codeInput: EditText
    private lateinit var actionButton: Button
    private lateinit var exportButton: Button
    private lateinit var alarmButton: Button
    private var setupMode = false
    private var attempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        EventLogger.log(this, "app_opened")
    }

    private fun render() {
        setupMode = !LocalCode.isConfigured(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(36, 48, 36, 32)
        }

        val title = TextView(this).apply {
            text = "GIRY ANTI-THEFT"
            textSize = 24f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = if (setupMode) "Создайте локальный код доступа" else "Локальная проверка доступа"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 18)
        }
        codeInput = EditText(this).apply {
            hint = if (setupMode) "Новый код (не менее 6 символов)" else "Локальный код"
            inputType = 0x00000081 // textPassword
            isSingleLine = true
        }
        actionButton = Button(this).apply {
            text = if (setupMode) "Создать код" else "Проверить"
            setOnClickListener { handleCode() }
        }
        alarmButton = Button(this).apply {
            text = "Остановить тревогу"
            setOnClickListener {
                AlarmController.stop()
                EventLogger.log(this@MainActivity, "alarm_stopped_by_user")
                status.text = "Тревога остановлена"
            }
        }
        exportButton = Button(this).apply {
            text = "Экспортировать журнал"
            setOnClickListener { chooseExportTarget() }
        }

        root.addView(title)
        root.addView(status)
        root.addView(codeInput, LinearLayout.LayoutParams(-1, -2))
        root.addView(actionButton)
        root.addView(alarmButton)
        root.addView(exportButton)
        setContentView(root)
    }

    private fun handleCode() {
        val entered = codeInput.text.toString()
        codeInput.text.clear()

        if (setupMode) {
            if (entered.length < 6) {
                status.text = "Используйте не менее 6 символов"
                return
            }
            LocalCode.save(this, entered.toCharArray())
            setupMode = false
            EventLogger.log(this, "local_code_created")
            status.text = "Код создан. Приложение готово."
            actionButton.visibility = View.GONE
            codeInput.visibility = View.GONE
            return
        }

        if (LocalCode.verify(this, entered.toCharArray())) {
            attempts = 0
            EventLogger.log(this, "successful_local_unlock")
            status.text = "Доступ разрешён"
            AlarmController.stop()
        } else {
            attempts++
            EventLogger.log(this, "invalid_local_input")
            status.text = "Неверный код. Попытка: $attempts"
            if (attempts >= 3) {
                EventLogger.log(this, "alarm_triggered")
                AlarmController.start()
            }
        }
    }

    private fun chooseExportTarget() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/x-ndjson"
            putExtra(Intent.EXTRA_TITLE, "giry-events.jsonl")
        }
        startActivityForResult(intent, REQUEST_EXPORT)
    }

    @Deprecated("Legacy activity result API retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_EXPORT && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                contentResolver.openOutputStream(uri)?.use { output ->
                    BufferedWriter(OutputStreamWriter(output)).use { writer ->
                        val file = EventLogger.file(this)
                        if (file.exists()) writer.write(file.readText())
                    }
                }
                Toast.makeText(this, "Журнал экспортирован", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Ошибка экспорта: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        AlarmController.stop()
        super.onDestroy()
    }

    companion object {
        private const val REQUEST_EXPORT = 41
    }
}

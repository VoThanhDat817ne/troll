package com.example.vitreochoc

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var brandPicker: Spinner
    private lateinit var senderField: EditText
    private lateinit var messageField: EditText
    private lateinit var accountField: EditText
    private lateinit var amountField: EditText
    private var pendingNotification = false

    private val demoBrands = arrayOf(
        "MèoPay (hư cấu)",
        "Ví Sao Băng (hư cấu)",
        "Xu Mèo (hư cấu)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(28))
            setBackgroundColor(Color.rgb(245, 247, 248))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(form)
        }
        setContentView(scroll)

        addText(form, "Ví Trêu Chọc", 28f, Color.rgb(20, 65, 53), bold = true)
        addText(
            form,
            "Tạo notification vui trên máy này. Ví và tiền đều hư cấu; không có giao dịch thật.",
            15f,
            Color.rgb(70, 83, 82)
        )

        addLabel(form, "Ví / thương hiệu — chỉ có mẫu hư cấu")
        brandPicker = Spinner(this)
        brandPicker.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            demoBrands
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        form.addView(brandPicker, fieldLayoutParams())

        senderField = addField(
            form,
            "Người gửi (tên hư cấu)",
            "Ví dụ: Bạn thân bí ẩn",
            "Bạn thân bí ẩn",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        )
        messageField = addField(
            form,
            "Nội dung",
            "Viết lời nhắn vui",
            "Tiền ăn vặt nè 😼",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
            multiline = true
        )
        accountField = addField(
            form,
            "Mã tài khoản giả lập (phải bắt đầu bằng DEMO-)",
            "DEMO-1234",
            "DEMO-1234",
            InputType.TYPE_CLASS_TEXT
        )
        amountField = addField(
            form,
            "Số tiền — tính bằng xu tưởng tượng",
            "Ví dụ: 500000",
            "500000",
            InputType.TYPE_CLASS_NUMBER
        )

        val showButton = Button(this).apply {
            text = "Hiện notification mô phỏng"
            isAllCaps = false
            setTextColor(Color.WHITE)
            backgroundTintList = ColorStateList.valueOf(Color.rgb(22, 125, 90))
            setOnClickListener { requestNotification() }
        }
        form.addView(showButton, fieldLayoutParams())

        val clearButton = Button(this).apply {
            text = "Xóa notification"
            isAllCaps = false
            setOnClickListener {
                getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
                Toast.makeText(this@MainActivity, "Đã xóa notification", Toast.LENGTH_SHORT).show()
            }
        }
        form.addView(clearButton, fieldLayoutParams())
    }

    private fun addField(
        parent: LinearLayout,
        label: String,
        hint: String,
        initialValue: String,
        inputType: Int,
        multiline: Boolean = false
    ): EditText {
        addLabel(parent, label)
        val field = EditText(this).apply {
            this.hint = hint
            setText(initialValue)
            this.inputType = inputType
            setSingleLine(!multiline)
            if (multiline) {
                minLines = 2
                gravity = Gravity.TOP or Gravity.START
            }
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.WHITE)
        }
        parent.addView(field, fieldLayoutParams())
        return field
    }

    private fun addLabel(parent: LinearLayout, text: String) {
        val labelView = TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(Color.rgb(45, 62, 59))
        }
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(10)
            bottomMargin = dp(4)
        }
        parent.addView(labelView, params)
    }

    private fun addText(parent: LinearLayout, text: String, size: Float, color: Int, bold: Boolean = false) {
        val textView = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) }
        parent.addView(textView, params)
    }

    private fun requestNotification() {
        val account = accountField.text.toString().trim()
        if (!account.startsWith("DEMO-", ignoreCase = true)) {
            Toast.makeText(this, "Mã giả lập phải bắt đầu bằng DEMO-", Toast.LENGTH_LONG).show()
            return
        }
        if (amountField.text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Nhập số xu tưởng tượng trước nhé", Toast.LENGTH_SHORT).show()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingNotification = true
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
            return
        }

        postDemoNotification()
    }

    @Suppress("DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICATIONS) {
            val shouldPost = pendingNotification &&
                grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
            pendingNotification = false
            if (shouldPost) {
                postDemoNotification()
            } else {
                Toast.makeText(this, "Chưa được cấp quyền hiện notification", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun postDemoNotification() {
        val brand = brandPicker.selectedItem.toString()
        val sender = senderField.text.toString().trim().ifEmpty { "Bạn thân bí ẩn" }
        val message = messageField.text.toString().trim().ifEmpty { "Một lời nhắn vui" }
        val account = accountField.text.toString().trim().uppercase()
        val amount = amountField.text.toString().trim()

        val details = """
            MÔ PHỎNG — XU ẢO, KHÔNG CÓ GIÁ TRỊ
            Ví: $brand
            Người gửi: $sender
            Nội dung: $message
            Mã tài khoản giả lập: $account
            Số tiền: $amount xu tưởng tượng
            Không có tiền thật được gửi hoặc nhận.
        """.trimIndent()

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("MÔ PHỎNG • +$amount xu ảo")
            .setContentText("Ví Trêu Chọc · $brand · không phải giao dịch thật")
            .setSubText("DEMO • XU TƯỞNG TƯỢNG")
            .setStyle(Notification.BigTextStyle().bigText(details).setSummaryText("Thông báo hư cấu"))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .build()

        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Thông báo mô phỏng",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notification prank ghi rõ là xu tưởng tượng, không phải giao dịch thật."
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun fieldLayoutParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = dp(8) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val CHANNEL_ID = "fictional_demo_notifications"
        private const val NOTIFICATION_ID = 1001
        private const val REQUEST_NOTIFICATIONS = 1002
    }
}

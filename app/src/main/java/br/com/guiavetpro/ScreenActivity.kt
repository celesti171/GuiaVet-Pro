package br.com.guiavetpro

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

open class ScreenActivity : Activity() {
    protected val db by lazy { DatabaseHelper(this) }
    protected lateinit var content: LinearLayout
    protected val green = Color.rgb(21, 128, 61)
    protected val ink = Color.rgb(22, 34, 28)
    protected val muted = Color.rgb(91, 109, 99)
    protected val line = Color.rgb(220, 230, 224)
    protected val backgroundColor = Color.rgb(244, 247, 245)

    protected fun dp(n: Int): Int = (n * resources.displayMetrics.density + 0.5f).toInt()

    protected fun rounded(fill: Int, radius: Int = 14, border: Int? = null) =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(radius).toFloat()
            border?.let { setStroke(dp(1), it) }
        }

    protected fun page(title: String, home: Boolean = false, back: () -> Unit = { finish() }) {
        setContentView(R.layout.activity_shell)
        content = findViewById(R.id.content)
        findViewById<TextView>(R.id.toolbarTitle).text = title
        findViewById<TextView>(R.id.back).apply {
            visibility = if (home) View.GONE else View.VISIBLE
            setOnClickListener { back() }
        }
    }

    protected fun text(value: String, size: Int = 15, color: Int = ink, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setLineSpacing(dp(2).toFloat(), 1f)
        }

    protected fun add(parent: LinearLayout, view: View, top: Int = 0) {
        parent.addView(view, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(top) })
    }

    protected fun card(parent: LinearLayout = content, top: Int = 12): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(Color.WHITE, border = line)
            add(parent, this, top)
        }

    protected fun button(label: String, primary: Boolean = true, action: () -> Unit) =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (primary) Color.WHITE else green)
            background = rounded(if (primary) green else Color.rgb(235, 246, 239), radius = 10)
            minHeight = dp(48)
            minimumHeight = dp(48)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener { action() }
        }

    protected fun actions(parent: LinearLayout, vararg buttons: Button) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.forEachIndexed { i, button ->
            row.addView(button, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (i != 0) marginStart = dp(8)
            })
        }
        add(parent, row, 10)
    }

    protected fun field(parent: LinearLayout, label: String, value: String = "", multiline: Boolean = false,
                        numeric: Boolean = false, maxLength: Int = 4096): EditText {
        add(parent, text(label, 13, muted, true), 12)
        return EditText(this).apply {
            setText(value)
            setTextColor(ink)
            textSize = 16f
            filters = arrayOf(android.text.InputFilter.LengthFilter(maxLength))
            inputType = when {
                numeric -> InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                multiline -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                else -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            }
            if (!multiline) maxLines = 1 else minLines = 2
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(backgroundColor, 8, line)
            add(parent, this, 5)
        }
    }

    protected fun choice(parent: LinearLayout, label: String, options: List<String>, selected: Int = 0): Spinner {
        add(parent, text(label, 13, muted, true), 10)
        return Spinner(this).apply {
            adapter = ArrayAdapter(this@ScreenActivity, android.R.layout.simple_spinner_item, options).also {
                it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            minimumHeight = dp(48)
            setSelection(selected.coerceIn(0, options.lastIndex))
            add(parent, this, 3)
        }
    }

    protected fun notice(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    protected fun confirm(title: String, message: String, action: () -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setNegativeButton("Cancelar", null).setPositiveButton("Confirmar") { _, _ -> action() }.show()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}

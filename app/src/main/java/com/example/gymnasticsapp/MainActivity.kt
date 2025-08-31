package com.example.gymnasticsapp

class MainActivity : androidx.appcompat.app.AppCompatActivity() {

    private var tvTitle: android.widget.TextView? = null
    private var tvScoreLabel: android.widget.TextView? = null
    private var tvScore: android.widget.TextView? = null
    private var tvElementLabel: android.widget.TextView? = null
    private var tvElement: android.widget.TextView? = null
    private var tvStatus: android.widget.TextView? = null
    private var btnPerform: android.widget.Button? = null
    private var btnDeduction: android.widget.Button? = null
    private var btnReset: android.widget.Button? = null

    private var score = 0
    private var element = 1
    private var ended = false
    private var lastStatus = ""

    private val MAX_SCORE = 20
    private val MIN_SCORE = 0
    private val TOTAL_ELEMENTS = 10

    private val K_SCORE = "k_score"
    private val K_EL = "k_el"
    private val K_ENDED = "k_ended"
    private val K_STATUS = "k_status"

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTitle = findViewById(R.id.tvTitle)
        tvScoreLabel = findViewById(R.id.tvScoreLabel)
        tvScore = findViewById(R.id.tvScore)
        tvElementLabel = findViewById(R.id.tvElementLabel)
        tvElement = findViewById(R.id.tvElement)
        tvStatus = findViewById(R.id.tvStatus)
        btnPerform = findViewById(R.id.btnPerform)
        btnDeduction = findViewById(R.id.btnDeduction)
        btnReset = findViewById(R.id.btnReset)

        if (savedInstanceState != null) {
            score = savedInstanceState.getInt(K_SCORE, 0)
            element = savedInstanceState.getInt(K_EL, 1)
            ended = savedInstanceState.getBoolean(K_ENDED, false)
            lastStatus = savedInstanceState.getString(K_STATUS).orEmpty()
            android.util.Log.d("GymApp", "Restore: score=$score, element=$element, ended=$ended")
        } else {
            android.util.Log.d("GymApp", "Fresh start: score=$score, element=$element, ended=$ended")
        }

        btnPerform?.setOnClickListener { android.util.Log.d("GymApp", "Perform clicked"); onPerform() }
        btnDeduction?.setOnClickListener { android.util.Log.d("GymApp", "Deduction clicked"); onDeduction() }
        btnReset?.setOnClickListener { android.util.Log.d("GymApp", "Reset clicked"); onReset() }

        updateUI()
    }

    override fun onSaveInstanceState(outState: android.os.Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(K_SCORE, score)
        outState.putInt(K_EL, element)
        outState.putBoolean(K_ENDED, ended)
        outState.putString(K_STATUS, lastStatus)
        android.util.Log.d("GymApp", "Saved: score=$score, element=$element, ended=$ended")
    }

    private fun onPerform() {
        if (ended) {
            setStatus(getString(R.string.msg_cannot_perform_ended))
            return
        }

        val add = when (element) {
            in 1..3 -> 1
            in 4..7 -> 2
            in 8..10 -> 3
            else -> 0
        }

        val beforeScore = score
        val beforeEl = element

        var newScore = score + add
        if (newScore > MAX_SCORE) newScore = MAX_SCORE
        score = newScore

        if (element < TOTAL_ELEMENTS) {
            element = element + 1
        } else {
            ended = true
            setStatus(getString(R.string.msg_complete))
        }

        android.util.Log.d("GymApp", "Perform: el $beforeEl->$element, score $beforeScore->$score (+$add)")
        updateUI()
    }

    private fun onDeduction() {
        if (element == 1) {
            setStatus(getString(R.string.msg_deduct_before_first))
            android.util.Log.d("GymApp", "Deduction blocked (before first element)")
            return
        }
        if (ended) {
            setStatus(getString(R.string.msg_no_deduct_after_end))
            android.util.Log.d("GymApp", "Deduction blocked (ended)")
            return
        }

        val beforeScore = score
        var newScore = score - 2
        if (newScore < MIN_SCORE) newScore = MIN_SCORE
        score = newScore

        ended = true
        setStatus(getString(R.string.msg_deduction_taken))
        android.util.Log.d("GymApp", "Deduction: score $beforeScore->$score; ended=$ended")

        updateUI()
    }

    private fun onReset() {
        val prev = "score=$score, el=$element, ended=$ended"
        score = 0
        element = 1
        ended = false
        setStatus("")
        android.util.Log.d("GymApp", "Reset (was $prev)")
        updateUI()
    }

    private fun updateUI() {
        if (score < MIN_SCORE) score = MIN_SCORE else if (score > MAX_SCORE) score = MAX_SCORE

        tvScore?.text = score.toString()
        tvScore?.setTextColor(zoneColorFor(element))
        tvElement?.text = "$element / $TOTAL_ELEMENTS"
        tvStatus?.text = lastStatus

        btnPerform?.isEnabled = !ended
        btnDeduction?.isEnabled = (!ended && element != 1)
        btnReset?.isEnabled = true

        android.util.Log.d("GymApp",
            "UI: score=$score el=$element perform=${btnPerform?.isEnabled} deduct=${btnDeduction?.isEnabled}")
    }

    private fun zoneColorFor(el: Int): Int {
        val res = when (el) {
            in 1..3 -> R.color.yellow
            in 4..7 -> R.color.orange
            in 8..10 -> R.color.red
            else -> R.color.yellow
        }
        return getColor(res)
    }

    private fun setStatus(msg: String) {
        lastStatus = msg
        tvStatus?.text = msg
    }
}

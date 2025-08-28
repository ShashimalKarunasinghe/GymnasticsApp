package com.example.gymnasticsapp
object GymState {
    var score = 0
    var element = 1
    var ended = false
    var lastStatus = ""
}

class MainActivity : androidx.appcompat.app.AppCompatActivity() {

    private lateinit var tvScore: android.widget.TextView
    private lateinit var tvElement: android.widget.TextView
    private lateinit var tvStatus: android.widget.TextView
    private lateinit var btnPerform: android.widget.Button
    private lateinit var btnDeduction: android.widget.Button
    private lateinit var btnReset: android.widget.Button


    private var score: Int get() = GymState.score; set(value) { GymState.score = value }
    private var element: Int get() = GymState.element; set(value) { GymState.element = value }
    private var ended: Boolean get() = GymState.ended; set(value) { GymState.ended = value }
    private var lastStatus: String get() = GymState.lastStatus; set(value) { GymState.lastStatus = value }



    private val MAX_SCORE = 20
    private val MIN_SCORE = 0
    private val TOTAL_ELEMENTS = 10

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        tvScore = findViewById(R.id.tvScore)
        tvElement = findViewById(R.id.tvElement)
        tvStatus = findViewById(R.id.tvStatus)
        btnPerform = findViewById(R.id.btnPerform)
        btnDeduction = findViewById(R.id.btnDeduction)
        btnReset = findViewById(R.id.btnReset)


        btnPerform.setOnClickListener { onPerform() }
        btnDeduction.setOnClickListener { onDeduction() }
        btnReset.setOnClickListener { onReset() }

        updateUI()
    }


    private fun onPerform() {
        if (ended) {
            setStatus("Cannot perform — routine has ended. Press Reset.")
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

        score = (score + add).coerceAtMost(MAX_SCORE)

        if (element < TOTAL_ELEMENTS) {
            element += 1
        } else {
            ended = true
            setStatus("Routine complete! Press Reset to start again.")
        }

        updateUI()
    }

    private fun onDeduction() {
        if (element == 1) {
            setStatus("No deductions before completing the first element.")
            android.util.Log.d("GymApp", "Deduction blocked (before first element).")
            return
        }
        if (ended) {
            setStatus("No deductions after routine is complete. Press Reset.")
            return
        }

        val beforeScore = score
        score = (score - 2).coerceAtLeast(MIN_SCORE)
        ended = true
        setStatus("Deduction taken — routine ended. Press Reset to start again.")


        updateUI()
    }

    private fun onReset() {
        val prev = "score=$score, el=$element, ended=$ended"
        score = 0
        element = 1
        ended = false
        setStatus("")

        updateUI()
    }


    private fun updateUI() {
        score = score.coerceIn(MIN_SCORE, MAX_SCORE)

        tvScore.text = score.toString()
        tvScore.setTextColor(zoneColorFor(element))
        tvElement.text = "$element / $TOTAL_ELEMENTS"
        tvStatus.text = lastStatus

        btnPerform.isEnabled = !ended
        btnDeduction.isEnabled = !ended && element != 1
        btnReset.isEnabled = true


    }

    private fun zoneColorFor(el: Int): Int {
        val res = when (el) {
            in 1..3 -> R.color.blue
            in 4..7 -> R.color.green
            in 8..10 -> R.color.orange
            else -> R.color.blue
        }

        return getColor(res)
    }

    private fun setStatus(msg: String) {
        lastStatus = msg
        tvStatus.text = msg
    }
}

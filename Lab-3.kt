package com.example.lab3music


import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.*
import android.app.Activity


class MainActivity : Activity() {


   // Variables and data types: String, Int, Double, Float and Boolean.
   private var studentName: String = ""
   private var practiceCount: Int = 0
   private var lastResult: Double = 0.0
   private var practiceGoal: Float = 30.0f
   private var hasValidResult: Boolean = false


   private lateinit var nameInput: EditText
   private lateinit var firstInput: EditText
   private lateinit var secondInput: EditText
   private lateinit var levelGroup: RadioGroup
   private lateinit var instrumentSpinner: Spinner
   private lateinit var resultText: TextView
   private lateinit var statusText: TextView
   private lateinit var operationButtons: List<Button>


   override fun onCreate(savedInstanceState: Bundle?) {
       super.onCreate(savedInstanceState)
       setContentView(R.layout.activity_main)


       nameInput = findViewById(R.id.etStudentName)
       firstInput = findViewById(R.id.etValueOne)
       secondInput = findViewById(R.id.etValueTwo)
       levelGroup = findViewById(R.id.rgLevel)
       instrumentSpinner = findViewById(R.id.spInstrument)
       resultText = findViewById(R.id.tvResult)
       statusText = findViewById(R.id.tvStatus)


       val addButton: Button = findViewById(R.id.btnAdd)
       val subtractButton: Button = findViewById(R.id.btnSubtract)
       val multiplyButton: Button = findViewById(R.id.btnMultiply)
       val divideButton: Button = findViewById(R.id.btnDivide)
       val resetButton: Button = findViewById(R.id.btnReset)


       operationButtons = listOf(addButton, subtractButton, multiplyButton, divideButton)


       addButton.setOnClickListener { performOperation("Add", addButton) }
       subtractButton.setOnClickListener { performOperation("Subtract", subtractButton) }
       multiplyButton.setOnClickListener { performOperation("Multiply", multiplyButton) }
       divideButton.setOnClickListener { performOperation("Divide", divideButton) }
       resetButton.setOnClickListener { resetForm() }


       // Example objects and inheritance: each child class overrides getAdvice().
       val instrumentTask: LearningActivity = InstrumentPractice("Daily instrument session", 15, "Violin")
       val rhythmTask: LearningActivity = RhythmPractice("Rhythm session", 10, 90)
       instrumentTask.addPracticeMinutes(5)
       rhythmTask.addPracticeMinutes(5)
   }


   // User-defined function 1: checks mandatory fields and numeric input.
   private fun validateInputs(): String? {
       studentName = nameInput.text.toString().trim()
       if (studentName.isEmpty()) return "Please enter the student's name."


       val firstText = firstInput.text.toString().trim()
       val secondText = secondInput.text.toString().trim()
       if (firstText.isEmpty() || secondText.isEmpty()) {
           return "Please enter both practice values."
       }


       val first = firstText.toDoubleOrNull()
       val second = secondText.toDoubleOrNull()
       if (first == null || second == null) return "Enter valid numeric values."
       if (first < 0 || second < 0) return "Practice values cannot be negative."
       return null
   }


   // User-defined function 2: calculates and returns the selected operation.
   private fun calculatePracticeValue(first: Double, second: Double, operation: String): Double? {
       return when (operation) {
           "Add" -> first + second
           "Subtract" -> first - second
           "Multiply" -> first * second
           "Divide" -> if (second == 0.0) null else first / second
           else -> null
       }
   }


   // User-defined function 3: creates meaningful feedback from the result.
   private fun getPracticeFeedback(result: Double, level: String, instrument: String): String {
       val message = when {
           result == 0.0 -> "A fresh start! Set a small practice goal today."
           result < 15.0 -> "Good start. Try to practise a little more each day."
           result < 60.0 -> "Nice work! Consistent practice builds musical confidence."
           else -> "Excellent effort! Remember to take short breaks."
       }
       return "$message ($level • $instrument)"
   }


   // User-defined function 4: accepts a PracticeSession object as a parameter.
   private fun createSessionSummary(session: PracticeSession): String {
       return "${session.sessionLabel()} • ${session.operation}"
   }


   private fun performOperation(operation: String, clickedButton: Button) {
       val validationMessage = validateInputs()
       if (validationMessage != null) {
           Toast.makeText(this, validationMessage, Toast.LENGTH_SHORT).show()
           statusText.text = validationMessage
           resultText.text = "Please correct the details above."
           return
       }


       val first = firstInput.text.toString().toDouble()
       val second = secondInput.text.toString().toDouble()


       if (operation == "Divide" && second == 0.0) {
           secondInput.error = "Cannot divide by zero"
           Toast.makeText(this, "The second value cannot be zero for division.", Toast.LENGTH_SHORT).show()
           statusText.text = "Please enter a non-zero second value."
           return
       }


       val level = selectedLevel()
       val instrument = instrumentSpinner.selectedItem.toString()


       // Object creation and interaction between MusicLearner and PracticeSession.
       val learner = MusicLearner(studentName, level, instrument)
       val session = PracticeSession(learner, first, second, operation)


       val calculated = calculatePracticeValue(first, second, operation)
       if (calculated == null || !calculated.isFinite()) {
           Toast.makeText(this, "Unable to calculate. Check your values.", Toast.LENGTH_SHORT).show()
           return
       }


       lastResult = calculated
       hasValidResult = true
       practiceCount++
       practiceGoal = second.toFloat()


       resultText.text = "Result: ${formatNumber(lastResult)}"
       statusText.text = "${createSessionSummary(session)}\n${getPracticeFeedback(lastResult, level, instrument)}\n${learner.learnerDescription()}"
       clickedButton.setBackgroundColor(Color.TRANSPARENT)
       clickedButton.background = roundedBackground(Color.rgb(111, 82, 181))
       clickedButton.setTextColor(Color.WHITE)


       // Show child-specific advice based on the selected instrument/rhythm domain.
       val adviceActivity: LearningActivity = if (instrument.equals("Drums", true)) {
           RhythmPractice("Rhythm practice", practiceCount, lastResult.toInt())
       } else {
           InstrumentPractice("Instrument practice", practiceCount, instrument)
       }
       statusText.append("\n${adviceActivity.getAdvice()}")
   }


   private fun selectedLevel(): String {
       return when (levelGroup.checkedRadioButtonId) {
           R.id.rbIntermediate -> "Intermediate"
           R.id.rbAdvanced -> "Advanced"
           else -> "Beginner"
       }
   }


   private fun formatNumber(value: Double): String {
       return if (value % 1.0 == 0.0) value.toLong().toString() else String.format("%.2f", value)
   }


   private fun roundedBackground(color: Int): GradientDrawable {
       return GradientDrawable().apply {
           setColor(color)
           cornerRadius = 48f
       }
   }


   // User-defined function 5: resets all fields and the displayed result.
   private fun resetForm() {
       nameInput.text.clear()
       firstInput.text.clear()
       secondInput.text.clear()
       levelGroup.check(R.id.rbBeginner)
       instrumentSpinner.setSelection(0)
       resultText.text = "Pick two values and an operation"
       statusText.text = "Your practice summary will appear here."
       practiceCount = 0
       lastResult = 0.0
       practiceGoal = 30.0f
       hasValidResult = false


       operationButtons.forEach { button ->
           button.background = roundedBackground(Color.rgb(112, 83, 181))
           button.setTextColor(Color.rgb(33, 24, 51))
       }
       Toast.makeText(this, "All fields have been cleared.", Toast.LENGTH_SHORT).show()
   }
}

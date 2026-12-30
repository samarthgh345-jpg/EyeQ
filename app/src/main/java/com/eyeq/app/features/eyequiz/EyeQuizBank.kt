package com.eyeq.app.features.eyequiz

data class EyeQuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object EyeQuizBank {
    val questions: List<EyeQuizQuestion> = listOf(
        EyeQuizQuestion(
            1,
            "You walk outside on a sunny day. What happens to your eyes to adjust to the bright light?",
            listOf("The lens thickens", "The pupil constricts", "The retina expands", "The iris disappears"),
            1,
            "In bright light, the iris narrows the pupil (constriction) to reduce the amount of light entering the eye."
        ),
        EyeQuizQuestion(
            2,
            "If your eye were a control panel, which part regulates the amount of light coming in?",
            listOf("Cornea", "Lens", "Pupil", "Optic nerve"),
            2,
            "The pupil acts like a camera aperture, opening wider in dim light and shrinking in bright light."
        ),
        EyeQuizQuestion(
            3,
            "What does the 20-20-20 rule suggest to help reduce digital eye strain?",
            listOf("Look 20 feet away for 20 seconds every 20 minutes", "Blink 20 times every 20 seconds", "Dim the screen to 20% every 20 minutes", "Close your eyes for 20 minutes every 20 hours"),
            0,
            "Taking a 20-second break every 20 minutes to view something 20 feet away helps relax eye-focusing muscles."
        ),
        EyeQuizQuestion(
            4,
            "Which layer at the back of the eye converts light into electrical signals for the brain?",
            listOf("Sclera", "Retina", "Conjunctiva", "Eyelid"),
            1,
            "The retina contains photoreceptor cells (rods and cones) that translate light into nerve signals."
        ),
        EyeQuizQuestion(
            5,
            "Which photoreceptor cells help most with colour vision in bright light?",
            listOf("Rods", "Cones", "Platelets", "Capillaries"),
            1,
            "Cones are responsible for sharp central vision and colour perception in daylight conditions."
        ),
        EyeQuizQuestion(
            6,
            "What is the clear protective dome at the very front of the eye called?",
            listOf("Iris", "Cornea", "Choroid", "Macula"),
            1,
            "The cornea refracts much of the light entering the eye and shields delicate inner structures."
        ),
        EyeQuizQuestion(
            7,
            "Why is blinking regularly important for eye comfort?",
            listOf("It changes eye colour", "It spreads a fresh tear film over the eye surface", "It strengthens the optic nerve", "It improves night vision immediately"),
            1,
            "Blinking keeps the cornea moist and helps clear dust and debris. Screen use often lowers blink rate."
        ),
        EyeQuizQuestion(
            8,
            "Which habit best helps protect your eyes from ultraviolet (UV) sunlight outdoors?",
            listOf("Looking directly at the horizon", "Wearing sunglasses rated for 99–100% UV protection", "Rubbing your eyes after coming inside", "Using phone flash outside"),
            1,
            "UV-blocking sunglasses shield both the eyelids and internal eye structures from harmful solar radiation."
        ),
        EyeQuizQuestion(
            9,
            "Which nutrient is well known for supporting normal night vision and a healthy cornea?",
            listOf("Vitamin A", "Caffeine", "Excess sodium", "Refined sugar"),
            0,
            "Vitamin A is essential for producing rhodopsin, a pigment used by the retina in low-light conditions."
        ),
        EyeQuizQuestion(
            10,
            "Which part of the eye carries visual information from the retina to the brain?",
            listOf("Tear duct", "Optic nerve", "Pupil", "Lens"),
            1,
            "The optic nerve transmits electrical signals from the retina to the visual cortex in the brain."
        )
    )

    val funFact = "An ostrich's eye is larger than its brain!"

    fun evaluateSummary(score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100) / total else 0
        return when {
            pct >= 80 -> "Your knowledge seems to be great! Keep it up! ($score/$total)"
            pct >= 50 -> "Good job! You answered $score/$total correctly ($pct%)."
            else -> "You scored $score/$total ($pct%). Review the explanations and try again!"
        }
    }
}

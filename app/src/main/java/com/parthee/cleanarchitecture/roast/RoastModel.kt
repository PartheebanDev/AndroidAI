package com.parthee.cleanarchitecture.roast

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content

enum class Style {
    PLAIN,
    PERSONA,
    EXAMPLES
}

fun modelFor(style: Style): GenerativeModel {
    val systemInstructionText = when (style) {
        Style.PLAIN -> "You are a code reviewer. Review the provided code."
        Style.PERSONA -> Prompts.persona
        Style.EXAMPLES -> "${Prompts.persona}\n\n${Prompts.examples}"
    }

    return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = "gemini-3.5-flash-lite",
        systemInstruction = content {
            text(systemInstructionText)
        }
    )
}

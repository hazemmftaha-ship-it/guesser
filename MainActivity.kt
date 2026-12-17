package com.guesser.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF171717)
private val Muted = Color(0xFF777777)
private val Canvas = Color(0xFFFFFFFF)
private val Soft = Color(0xFFF5F5F3)
private val Line = Color(0xFFEAEAE7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent { GuesserApp() }
    }
}

private enum class Screen { SETUP, PICK, PASS_TO_GUESSER, PLAY, PASS_TO_PICKER, RESULT }

private data class Turn(val question: String, val answer: String)

@Composable
fun GuesserApp() {
    var screen by remember { mutableStateOf(Screen.SETUP) }
    var picker by remember { mutableStateOf("Player 1") }
    var guesser by remember { mutableStateOf("Player 2") }
    var secret by remember { mutableStateOf("") }
    var secretInput by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var guess by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(listOf<Turn>()) }
    var won by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink, onPrimary = Color.White,
            background = Canvas, onBackground = Ink,
            surface = Canvas, onSurface = Ink
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Header()
                when (screen) {
                    Screen.SETUP -> {
                        Text("Think. Ask. Guess.", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("One person chooses. The other figures it out using yes-or-no questions.", color = Muted, fontSize = 14.sp)
                        CardBlock {
                            FieldLabel("PERSON CHOOSING")
                            CleanField(picker, { picker = it }, "Player 1")
                            Spacer(Modifier.height(12.dp))
                            FieldLabel("PERSON GUESSING")
                            CleanField(guesser, { guesser = it }, "Player 2")
                            Spacer(Modifier.height(18.dp))
                            PrimaryButton("Start game") {
                                picker = picker.ifBlank { "Player 1" }
                                guesser = guesser.ifBlank { "Player 2" }
                                secretInput = ""
                                screen = Screen.PICK
                            }
                        }
                        CardBlock {
                            Text("How to play", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                            Spacer(Modifier.height(10.dp))
                            Step("01", "Choose a real or fictional person.")
                            Step("02", "Keep the name secret.")
                            Step("03", "Ask questions with yes-or-no answers.")
                            Step("04", "Guess the person to win.")
                        }
                    }
                    Screen.PICK -> {
                        Tag("SECRET SELECTION")
                        Text("Choose your person", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("$picker, enter a person and keep the screen private.", color = Muted)
                        CardBlock {
                            CleanField(secretInput, { secretInput = it }, "Person's name")
                            Spacer(Modifier.height(14.dp))
                            PrimaryButton("Lock in secret person") {
                                if (secretInput.isNotBlank()) {
                                    secret = secretInput.trim()
                                    pending = ""
                                    history = emptyList()
                                    message = ""
                                    screen = Screen.PASS_TO_GUESSER
                                }
                            }
                        }
                    }
                    Screen.PASS_TO_GUESSER -> {
                        Spacer(Modifier.height(35.dp))
                        CardBlock {
                            Text("Pass the phone", fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Text("Give the phone to $guesser. The secret is safely hidden.", color = Muted, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(18.dp))
                            PrimaryButton("I'm ready to guess") { screen = Screen.PLAY }
                        }
                    }
                    Screen.PLAY -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Tag("GUESSER'S TURN")
                            Text("${history.size} questions", color = Muted, fontSize = 12.sp)
                        }
                        Text("Find the person.", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("$guesser, ask a yes-or-no question.", color = Muted)
                        CardBlock {
                            FieldLabel("YOUR QUESTION")
                            CleanField(question, { question = it }, "Are they an actor?")
                            Spacer(Modifier.height(12.dp))
                            PrimaryButton("Ask question") {
                                if (question.isNotBlank()) {
                                    pending = question.trim()
                                    question = ""
                                    screen = Screen.PASS_TO_PICKER
                                }
                            }
                        }
                        CardBlock {
                            FieldLabel("MAKE YOUR FINAL GUESS")
                            CleanField(guess, { guess = it }, "Who do you think it is?")
                            Spacer(Modifier.height(12.dp))
                            OutlineButton("Submit final guess") {
                                if (guess.isNotBlank()) {
                                    won = guess.trim().equals(secret, ignoreCase = true)
                                    if (!won) {
                                        message = "Not quite. Keep asking questions."
                                        guess = ""
                                    } else {
                                        screen = Screen.RESULT
                                    }
                                }
                            }
                            if (message.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(message, color = Muted, fontSize = 13.sp)
                            }
                        }
                        if (history.isNotEmpty()) {
                            CardBlock {
                                Text("Question history", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                history.forEachIndexed { index, turn ->
                                    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                                        Text("${index + 1}. ${turn.question}", fontWeight = FontWeight.Medium)
                                        Text(turn.answer, color = Muted, fontSize = 13.sp)
                                    }
                                    if (index != history.lastIndex) HorizontalDivider(color = Line)
                                }
                            }
                        }
                    }
                    Screen.PASS_TO_PICKER -> {
                        Spacer(Modifier.height(25.dp))
                        CardBlock {
                            Text("Pass the phone to $picker", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Answer this question without revealing the person's name.", color = Muted)
                            Spacer(Modifier.height(18.dp))
                            Text("“$pending”", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(18.dp))
                            PrimaryButton("Yes") {
                                history = history + Turn(pending, "Yes")
                                pending = ""
                                screen = Screen.PLAY
                            }
                            Spacer(Modifier.height(9.dp))
                            OutlineButton("No") {
                                history = history + Turn(pending, "No")
                                pending = ""
                                screen = Screen.PLAY
                            }
                        }
                    }
                    Screen.RESULT -> {
                        Spacer(Modifier.height(30.dp))
                        CardBlock {
                            Text("You got it!", fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                            Text("$guesser guessed $secret.", color = Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(18.dp))
                            PrimaryButton("Play another round") {
                                secret = ""
                                secretInput = ""
                                question = ""
                                guess = ""
                                pending = ""
                                history = emptyList()
                                message = ""
                                screen = Screen.PICK
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlineButton("New game") {
                                secret = ""
                                history = emptyList()
                                screen = Screen.SETUP
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("GUESSER  ·  CLASSIC EDITION", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(Soft, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text("G.", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("guesser.", fontSize = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp)
                Text("Think. Ask. Guess.", fontSize = 11.sp, color = Muted)
            }
        }
        Text("CLASSIC", fontSize = 10.sp, color = Muted, letterSpacing = 1.5.sp)
    }
}

@Composable private fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Soft, RoundedCornerShape(22.dp)).padding(18.dp), content = content)
}
@Composable private fun FieldLabel(value: String) {
    Text(value, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Muted, letterSpacing = 1.2.sp)
    Spacer(Modifier.height(7.dp))
}
@Composable private fun CleanField(value: String, onValue: (String) -> Unit, hint: String) {
    OutlinedTextField(
        value = value, onValueChange = onValue, placeholder = { Text(hint, color = Muted) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, keyboardType = KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Ink, unfocusedBorderColor = Line,
            focusedContainerColor = Canvas, unfocusedContainerColor = Canvas
        )
    )
}
@Composable private fun PrimaryButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White)) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}
@Composable private fun OutlineButton(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}
@Composable private fun Tag(label: String) {
    Box(Modifier.background(Soft, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 7.dp)) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Muted, letterSpacing = 1.sp)
    }
}
@Composable private fun Step(number: String, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(35.dp))
        Text(text, fontSize = 14.sp)
    }
}

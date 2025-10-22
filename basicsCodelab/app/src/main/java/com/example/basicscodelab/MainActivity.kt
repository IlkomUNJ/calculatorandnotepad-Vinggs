package com.example.basicscodelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.basicscodelab.ui.theme.BasicsCodelabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BasicsCodelabTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") {
            MenuScreen(navController = navController)
        }

        composable("calculator") {
            CalculatorApp()
        }

        composable("text_editor") {
            TextEditorScreen()
        }
    }
}

@Composable
fun MenuScreen(navController: NavController) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Main Menu", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(bottom = 32.dp))

            Button(
                onClick = { navController.navigate("calculator") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text("Calculator Screen")
            }

            Button(
                onClick = { navController.navigate("text_editor") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text("Text Editor Screen")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen() {
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(annotatedString = AnnotatedString("Ketik di sini..."))
        )
    }

    val clipboardManager = LocalClipboardManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notepad") },
                actions = {
                    IconButton(onClick = {
                        textFieldValue = TextFieldValue(annotatedString = AnnotatedString(""))
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "New")
                    }
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                    IconButton(onClick = {
                        val selection = textFieldValue.selection
                        val currentString = textFieldValue.annotatedString
                        if (!selection.collapsed) {
                            val selectedText = currentString.subSequence(selection.start, selection.end)
                            clipboardManager.setText(selectedText)
                            val builder = AnnotatedString.Builder()
                            builder.append(currentString.subSequence(0, selection.start))
                            builder.append(currentString.subSequence(selection.end, currentString.length))
                            textFieldValue = textFieldValue.copy(
                                annotatedString = builder.toAnnotatedString(),
                                selection = TextRange(selection.start)
                            )
                        }
                    }) {
                        Icon(Icons.Default.ContentCut, contentDescription = "Cut")
                    }
                    IconButton(onClick = {
                        val selection = textFieldValue.selection
                        if (!selection.collapsed) {
                            val selectedText = textFieldValue.annotatedString.subSequence(
                                selection.start,
                                selection.end
                            )
                            clipboardManager.setText(selectedText)
                        }
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                    }
                    IconButton(onClick = {
                        val clipboardText = clipboardManager.getText()
                        if (clipboardText != null) {
                            val selection = textFieldValue.selection
                            val currentString = textFieldValue.annotatedString
                            val builder = AnnotatedString.Builder()
                            builder.append(currentString.subSequence(0, selection.start))
                            builder.append(clipboardText)
                            val pasteEndIndex = builder.length
                            builder.append(currentString.subSequence(selection.end, currentString.length))
                            textFieldValue = textFieldValue.copy(
                                annotatedString = builder.toAnnotatedString(),
                                selection = TextRange(pasteEndIndex)
                            )
                        }
                    }) {
                        Icon(Icons.Default.ContentPaste, contentDescription = "Paste")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(8.dp)
        ) {

            val applyStyleToSelection: (SpanStyle) -> Unit = { style ->
                val selection = textFieldValue.selection
                if (!selection.collapsed) {
                    val builder = AnnotatedString.Builder(textFieldValue.annotatedString)
                    builder.addStyle(style, selection.start, selection.end)
                    textFieldValue = textFieldValue.copy(
                        annotatedString = builder.toAnnotatedString(),
                        selection = selection
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = {
                    applyStyleToSelection(SpanStyle(fontWeight = FontWeight.Bold))
                }) {
                    Text("B", fontWeight = FontWeight.Bold)
                }

                Button(onClick = {
                    applyStyleToSelection(SpanStyle(fontStyle = FontStyle.Italic))
                }) {
                    Text("I", fontStyle = FontStyle.Italic)
                }

                Button(onClick = {
                    applyStyleToSelection(
                        SpanStyle(
                            fontWeight = FontWeight.Normal,
                            fontStyle = FontStyle.Normal
                        )
                    )
                }) {
                    Text("N")
                }

                Button(onClick = {
                    applyStyleToSelection(SpanStyle(fontSize = 0.9.em))
                }) {
                    Text("A-")
                }

                Button(onClick = {
                    applyStyleToSelection(SpanStyle(fontSize = 1.1.em))
                }) {
                    Text("A+")
                }
            }

            HorizontalDivider()

            TextField(
                value = textFieldValue,
                onValueChange = { textFieldValue = it },
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),

                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }
    }
}

private val ButtonSize = 78.dp
private val ButtonTextSize = 32.sp
private val OperationTextSize = 30.sp
private val ControlTextSize = 24.sp
private val PaddingAroundButtons = 12.dp

private val NumberButtonColor = Color(0xFF333333) // Abu Gelap
private val OperatorButtonColor = Color(0xFFFE9F0A) // Oren Cerah
private val ControlButtonColor = Color(0xFFA5A5A5) // Abu Terang
private val TextOnDark = Color.White
private val TextOnLight = Color.Black

@Composable
fun CalculatorApp() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        val viewModel: CalculatorViewModel = viewModel()

        val uiState by viewModel.uiState.collectAsState()

        CalculatorLayout(
            state = uiState,
            onInput = viewModel::onInput,
            onClear = viewModel::onClear,
            onDelete = viewModel::onDelete,
            onCalculate = viewModel::onCalculate,
            onToggleMode = viewModel::onToggleMode,
            onToggleScientific = viewModel::onToggleScientific
        )
    }
}

@Composable
fun CalculatorLayout(
    state: CalculatorState,
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
    onCalculate: () -> Unit,
    onToggleMode: () -> Unit,
    onToggleScientific: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            ExpressionText(state.expression)
            ResultText(state.result)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(PaddingAroundButtons)
        ) {
            if (state.showScientific) {
                ScientificKeypad(
                    onInput = onInput,
                    onDelete = onDelete,
                    onClear = onClear,
                    onCalculate = onCalculate,
                    onToggleMode = onToggleMode,
                    isRadianMode = state.isRadianMode,
                    onToggleScientific = onToggleScientific
                )
            } else {
                BasicKeypad(
                    onInput = onInput,
                    onClear = onClear,
                    onDelete = onDelete,
                    onCalculate = onCalculate,
                    onToggleScientific = onToggleScientific
                )
            }
        }
    }
}

@Composable
fun BasicKeypad(
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
    onCalculate: () -> Unit,
    onToggleScientific: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PaddingAroundButtons)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)
        ) {
            CalculatorButton(text = "AC", backgroundColor = ControlButtonColor, textColor = TextOnLight, textSize = ControlTextSize, modifier = Modifier.weight(1f)) { onClear() }
            CalculatorButton(text = "%", backgroundColor = ControlButtonColor, textColor = TextOnLight, textSize = ControlTextSize, modifier = Modifier.weight(1f)) { onInput("%") }
            CalculatorButton(icon = Icons.Default.Backspace, iconColor = TextOnDark, backgroundColor = ControlButtonColor, modifier = Modifier.weight(1f)) { onDelete() }
            CalculatorButton(text = "÷", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("÷") }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton(text = "7", modifier = Modifier.weight(1f)) { onInput("7") }
            CalculatorButton(text = "8", modifier = Modifier.weight(1f)) { onInput("8") }
            CalculatorButton(text = "9", modifier = Modifier.weight(1f)) { onInput("9") }
            CalculatorButton(text = "×", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("×") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton(text = "4", modifier = Modifier.weight(1f)) { onInput("4") }
            CalculatorButton(text = "5", modifier = Modifier.weight(1f)) { onInput("5") }
            CalculatorButton(text = "6", modifier = Modifier.weight(1f)) { onInput("6") }
            CalculatorButton(text = "-", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("-") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton(text = "1", modifier = Modifier.weight(1f)) { onInput("1") }
            CalculatorButton(text = "2", modifier = Modifier.weight(1f)) { onInput("2") }
            CalculatorButton(text = "3", modifier = Modifier.weight(1f)) { onInput("3") }
            CalculatorButton(text = "+", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("+") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)
        ) {
            CalculatorButton(text = "SC", backgroundColor = ControlButtonColor, textColor = TextOnLight, textSize = ControlTextSize, modifier = Modifier.weight(1f)) { onToggleScientific() }
            CalculatorButton(text = "0", modifier = Modifier.weight(1f)) { onInput("0") }
            CalculatorButton(text = ".", modifier = Modifier.weight(1f)) { onInput(".") }
            CalculatorButton(text = "=", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onCalculate() }
        }
    }
}

@Composable
fun ScientificKeypad(
    onInput: (String) -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onCalculate: () -> Unit,
    onToggleMode: () -> Unit,
    isRadianMode: Boolean,
    onToggleScientific: () -> Unit
) {
    val ScientificBg = Color(0xFF505050)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PaddingAroundButtons)
    ) {
        val scientificTextSize = 16.sp

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton("sin", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("sin(") }
            CalculatorButton("cos", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("cos(") }
            CalculatorButton("tan", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("tan(") }
            CalculatorButton(
                text = if (isRadianMode) "deg" else "rad",
                backgroundColor = if (isRadianMode) OperatorButtonColor else ScientificBg,
                textColor = TextOnDark,
                textSize = scientificTextSize, modifier = Modifier.weight(1f)
            ) { onToggleMode() }
            CalculatorButton("inv", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("inv(") }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton("log", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("log(") }
            CalculatorButton("ln", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("ln(") }
            CalculatorButton("(", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("(") }
            CalculatorButton(")", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput(")") }
            CalculatorButton("!", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("!") }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton("π", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("PI") }
            CalculatorButton("AC", backgroundColor = ControlButtonColor, textColor = TextOnLight, textSize = ControlTextSize, modifier = Modifier.weight(1f)) { onClear() }
            CalculatorButton("%", backgroundColor = ControlButtonColor, textColor = TextOnLight, textSize = ControlTextSize, modifier = Modifier.weight(1f)) { onInput("%") }
            CalculatorButton(icon = Icons.Default.Backspace, iconColor = TextOnDark, backgroundColor = ControlButtonColor, modifier = Modifier.weight(1f)) { onDelete() }
            CalculatorButton("÷", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("÷") }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton("^", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("^") }
            CalculatorButton("7", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("7") }
            CalculatorButton("8", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("8") }
            CalculatorButton("9", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("9") }
            CalculatorButton("×", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("×") }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton("√", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("sqrt(") }
            CalculatorButton("4", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("4") }
            CalculatorButton("5", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("5") }
            CalculatorButton("6", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("6") }
            CalculatorButton("-", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("-") }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton("1/x", backgroundColor = ScientificBg, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onInput("1/(") }
            CalculatorButton("1", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("1") }
            CalculatorButton("2", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("2") }
            CalculatorButton("3", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput("3") }
            CalculatorButton("+", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onInput("+") }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PaddingAroundButtons)) {
            CalculatorButton("B", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = scientificTextSize, modifier = Modifier.weight(1f)) { onToggleScientific() }
            CalculatorButton("0", backgroundColor = NumberButtonColor, modifier = Modifier.weight(2f)) { onInput("0") }
            CalculatorButton(".", backgroundColor = NumberButtonColor, modifier = Modifier.weight(1f)) { onInput(".") }
            CalculatorButton("=", backgroundColor = OperatorButtonColor, textColor = TextOnDark, textSize = OperationTextSize, modifier = Modifier.weight(1f)) { onCalculate() }
        }
    }
}

@Composable
fun RowScope.CalculatorButton(
    text: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    backgroundColor: Color = NumberButtonColor,
    textColor: Color = TextOnDark,
    iconColor: Color = TextOnDark,
    textSize: TextUnit = ButtonTextSize,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f)
            .height(ButtonSize),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = textColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        if (text != null) {
            Text(
                text = text,
                fontSize = textSize,
                color = textColor,
                softWrap = false,
                overflow = TextOverflow.Visible,
                fontWeight = FontWeight.Normal
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = "Control Button",
                tint = iconColor,
                modifier = Modifier.size(textSize.value.dp * 1.2f)
            )
        }
    }
}

@Composable
fun ExpressionText(expression: String) {
    Text(
        text = expression,
        fontSize = 40.sp,
        color = Color.White.copy(alpha = 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        textAlign = TextAlign.Right,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun ResultText(result: String) {
    Text(
        text = if (result.isEmpty()) "0" else result,
        fontSize = 68.sp,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        textAlign = TextAlign.Right,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontWeight = FontWeight.Light
    )
}

@Preview(showBackground = true)
@Composable
fun CalculatorAppPreview() {
    BasicsCodelabTheme {
        AppNavigation()
    }
}
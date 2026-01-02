package com.example.calculator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.calculator.ui.theme.*

sealed class CalcItem {
    data class Text(val value: String) : CalcItem()
    data class Icon(val resId: Int, val description: String) : CalcItem()
}

@Composable
fun BasicView(contentPadding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
    ) {

        var textDisplay by remember { mutableStateOf("0") }
        var nr1 by remember { mutableStateOf(0F) }
        var currentOperator by remember { mutableStateOf("") }
        var shouldResetScreen by remember { mutableStateOf(false) }

        fun calculate() {
            val val1 = nr1.toDouble()
            val val2 = textDisplay.toDoubleOrNull() ?: 0.0

            val calculatedValue = when (currentOperator) {
                "Addition" -> val1 + val2
                "Subtraction" -> val1 - val2
                "Multiply" -> val1 * val2
                "Divide" -> if (val2 != 0.0) val1 / val2 else 0.0
                else -> val2
            }

            textDisplay = if (calculatedValue % 1 == 0.0) {
                calculatedValue.toLong().toString()
            } else {
                "%.8f".format(calculatedValue).trimEnd('0').trimEnd('.')
            }

            currentOperator = ""
            nr1 = 0F
            shouldResetScreen = true
        }

        fun onNumberClick(number: String) {
            if (shouldResetScreen || textDisplay == "0") {
                textDisplay = number
                shouldResetScreen = false
            } else {
                textDisplay += number
            }
        }

        // textDisplay FIELD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp, top = 32.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = textDisplay,
                style = MaterialTheme.typography.displaySmall,
            )
        }

        // MAIN BUTTONS CONTAINER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1F)
        ) {
            // LEFT SIDE
            Column(
                modifier = Modifier
                    .weight(3F)
                    .fillMaxHeight()
            ) {
                val leftRows = listOf(
                    listOf(
                        CalcItem.Text("C"),
                        CalcItem.Icon(R.drawable.tabler_backspace, "Backspace"),
                        CalcItem.Icon(R.drawable.tabler_divide, "Divide")
                    ),
                    listOf(CalcItem.Text("7"), CalcItem.Text("8"), CalcItem.Text("9")),
                    listOf(CalcItem.Text("4"), CalcItem.Text("5"), CalcItem.Text("6")),
                    listOf(CalcItem.Text("1"), CalcItem.Text("2"), CalcItem.Text("3")),
                    listOf(
                        CalcItem.Icon(R.drawable.tabler_device_mobile_rotated, "Rotate"),
                        CalcItem.Text("0"),
                        CalcItem.Text(".")
                    )
                )

                leftRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .weight(1F)
                            .fillMaxWidth()
                    ) {
                        rowItems.forEach { item ->
                            val bgColor = when {
                                item is CalcItem.Text && item.value == "C" -> Color.Transparent
                                item is CalcItem.Icon -> Color.Transparent
                                else -> Color.Transparent
                            }

                            val textColor = when{
                                item is CalcItem.Text && item.value == "C" -> DeepPurple400
                                item is CalcItem.Icon -> DeepPurple400
                                else -> MaterialTheme.colorScheme.onTertiary
                            }

                            CustomBtn(
                                modifier = Modifier.weight(1F),
                                item = item,
                                containerColor = bgColor,
                                contentColor = textColor,
                                onClick = {
                                    when (item) {
                                        is CalcItem.Text -> {
                                            when (item.value) {
                                                "C" -> {
                                                    textDisplay = "0"
                                                    nr1 = 0F
                                                    currentOperator = ""
                                                }
                                                "." -> if (!textDisplay.contains(".")) textDisplay += "."
                                                else -> onNumberClick(item.value)
                                            }
                                        }
                                        is CalcItem.Icon -> {
                                            when (item.description) {
                                                "Backspace" -> {
                                                    textDisplay = if (textDisplay.length > 1) textDisplay.dropLast(1) else "0"
                                                }
                                                "Divide" -> {
                                                    nr1 = textDisplay.toFloatOrNull() ?: 0F
                                                    currentOperator = "Divide"
                                                    textDisplay = "0"
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // RIGHT SIDE
            Column(
                modifier = Modifier
                    .weight(1F)
                    .fillMaxHeight()
            ) {
                val rightItems = listOf(
                    CalcItem.Icon(R.drawable.tabler_multiply, "Multiply") to 1f,
                    CalcItem.Icon(R.drawable.tabler_minus, "Subtraction") to 1f,
                    CalcItem.Icon(R.drawable.tabler_plus, "Addition") to 1f,
                    CalcItem.Icon(R.drawable.tabler_equal, "Equal") to 2f
                )

                rightItems.forEach { (item, weight) ->
                    val bgColor = when {
                        item is CalcItem.Icon && item.description == "Equal" -> MaterialTheme.colorScheme.primary
                        else -> Color.Transparent
                    }
                    val textColor = when {
                        item is CalcItem.Icon && item.description == "Equal" -> Color.White
                        else -> DeepPurple400
                    }


                    CustomBtn(
                        item = item,
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxWidth(),
                        containerColor = bgColor,
                        contentColor = textColor,
                        onClick = {
                            if (item is CalcItem.Icon) {
                                when (item.description) {
                                    "Equal" -> calculate()
                                    else -> {
                                        nr1 = textDisplay.toFloatOrNull() ?: 0F
                                        currentOperator = item.description
                                        textDisplay = "0"
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CustomBtn(
    item: CalcItem,
    containerColor: Color = DeepPurple50,
    contentColor: Color = Color.Black,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxHeight()
            .padding(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        when (item) {
            is CalcItem.Text -> {
                Text(
                    text = item.value,
                    style = MaterialTheme.typography.displayMedium
                )
            }
            is CalcItem.Icon -> {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = item.resId),
                    contentDescription = item.description,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

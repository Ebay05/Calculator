package com.example.calculator

import android.view.RoundedCorner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.calculator.ui.theme.*
import androidx.compose.runtime.*
import kotlin.text.toDoubleOrNull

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
        var nr2 by remember { mutableStateOf(0F) }
        var currentOperator by remember { mutableStateOf("") }

        fun calculate(){
            val val1 = nr1.toDouble()
            val val2 = nr2.toDouble()

            val calculatedValue = when (currentOperator) {
                "Addition" -> val1 + val2
                "Subtraction" -> val1 - val2
                "Multiply" -> val1 * val2
                "Divide" -> if (val2 != 0.0) val1 / val2
                else -> 0.0
            }

            textDisplay = calculatedValue.toString()
            nr1 = 0F
            nr2 = 0F
        }

        fun onNumberClick(number: String){
            if (textDisplay == "0"){
                textDisplay = number
            } else {
                textDisplay += number
            }
        }


        // textDisplay FIELD
        Row(
            modifier = Modifier
                .padding(bottom = 16.dp)
                .fillMaxWidth()
                .padding(bottom = 32.dp, top = 32.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = textDisplay.toString(),
                style = MaterialTheme.typography.displaySmall,
            )
        }


        // OPERATIONS
        Row(modifier = Modifier
            .fillMaxWidth()
            .weight(1F)) {

            // LEFT SIDE
            Column(modifier = Modifier
                .weight(3F)
                .fillMaxHeight()) {

                val leftRows = listOf(
                    listOf(
                        CalcItem.Text("C"),
                        CalcItem.Icon(R.drawable.tabler_backspace, "Backspace"),
                        CalcItem.Icon(R.drawable.tabler_divide, "Divide")
                    ),

                    listOf(
                        CalcItem.Text("7"),
                        CalcItem.Text("8"),
                        CalcItem.Text("9"),
                    ),

                    listOf(
                        CalcItem.Text("4"),
                        CalcItem.Text("5"),
                        CalcItem.Text("6"),
                    ),

                    listOf(
                        CalcItem.Text("1"),
                        CalcItem.Text("2"),
                        CalcItem.Text("3"),
                    ),

                    listOf(
                        CalcItem.Icon(R.drawable.tabler_device_mobile_rotated, "Rotate"),
                        CalcItem.Text("0"),
                        CalcItem.Text("."),
                    )
                )

                leftRows.forEach { rowItems ->
                    Row(modifier = Modifier
                        .weight(1F)
                        .fillMaxWidth()) {
                        rowItems.forEach { item ->
                            val bgColor = when {
                                item is CalcItem.Icon && item.description == "Rotate" -> MaterialTheme.colorScheme.tertiary
                                item is CalcItem.Icon -> MaterialTheme.colorScheme.primary
                                item is CalcItem.Text && item.value == "C" -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.tertiary
                            }

                            val textColor = if (bgColor == MaterialTheme.colorScheme.primary) Color.White else Color.Black

                            CustomBtn(
                                modifier = Modifier.weight(1F),
                                item = item,
                                containerColor = bgColor,
                                contentColor = textColor,
                                onClick = {
                                    if (item is CalcItem.Text){
                                        onNumberClick(item.value)
                                    } else if (item is CalcItem.Text && item.value == "C"){
                                        textDisplay = ""
                                    } else if (item is CalcItem.Icon && item.description == "Backspace"){
                                        textDisplay = textDisplay.dropLast(1)
                                    } else if (item is CalcItem.Icon && item.description == "Divide"){
                                        textDisplay = "/"
                                        currentOperator = "Divide"

                                    } else if (item is CalcItem.Icon && item.description == "Rotate"){
                                        
                                    } else if (item is CalcItem.Text && item.value == "."){
                                        
                                    } else{
                                        textDisplay += item.value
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
                    val bgColor = when (item) {
                        is CalcItem.Icon -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.tertiary
                    }

                    val textColor = if (bgColor == MaterialTheme.colorScheme.primary) Color.White else Color.Black

                    CustomBtn(
                        item = item,
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxWidth(),
                        containerColor = bgColor,
                        contentColor = textColor,
                        onClick = { }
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




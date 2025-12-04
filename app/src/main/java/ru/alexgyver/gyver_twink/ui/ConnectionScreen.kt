package ru.alexgyver.gyver_twink.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ConnectionScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier.padding(vertical = 16.dp),
            text = "Wink",
            color = Color.White,
            fontSize = 20.sp
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.size( 32.dp))

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            ConnectionRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                text = "Subnet:",
                value = "255.255.255.0",
            )

            ConnectionRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                text = "Connection:",
                value = "not found",
            )

            Spacer(Modifier.weight(1f))

            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(56.dp),
                    contentPadding = PaddingValues(8.dp),
                    shape = RoundedCornerShape(16.dp),
                    onClick = {}
                ) {
                    Text(
                        text = "Refresh"
                    )
                }
            }
        }
    }
}

@Composable
fun ConnectionRow(
    modifier: Modifier = Modifier,
    text: String,
    value: String,
    onAction: (() -> Unit)? = null
    ) {

    val haveOnAction = onAction != null

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = haveOnAction, onClick = { onAction!!.invoke() }),
    ) {
        Column(
            modifier = modifier
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 16.sp
            )
            Text(
                modifier = Modifier.clickable(enabled = true, onClick = { }),
                text = value,
                color = Color.White,
                fontSize = 14.sp
            )
        }

    }
}

@Preview
@Composable
fun ConnectionScreen_Preview() {
    ConnectionScreen()
}
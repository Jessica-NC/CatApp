package com.example.catapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Faixa no topo das telas (menos a inicial) com a seta "Voltar", que leva à tela anterior. */
@Composable
fun BackBar(onBack: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .height(52.dp)
                .clickable(role = Role.Button, onClickLabel = "Voltar à tela anterior", onClick = onBack)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val color = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.size(22.dp)) {
                val w = size.width
                val h = size.height
                val stroke = 3.dp.toPx()
                drawLine(color, Offset(w * 0.9f, h / 2), Offset(w * 0.1f, h / 2), stroke, StrokeCap.Round)
                drawLine(color, Offset(w * 0.1f, h / 2), Offset(w * 0.5f, h * 0.1f), stroke, StrokeCap.Round)
                drawLine(color, Offset(w * 0.1f, h / 2), Offset(w * 0.5f, h * 0.9f), stroke, StrokeCap.Round)
            }
            Text(
                text = "Voltar",
                modifier = Modifier.padding(start = 10.dp),
                style = MaterialTheme.typography.titleMedium,
                color = color
            )
        }
    }
}

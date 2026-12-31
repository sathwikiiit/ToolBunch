package com.example.toolbunch

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

interface ToolCard {
    val title: String
    val route: String

    @get:DrawableRes
    val imageRes: Int?
    val cardColor: Color
    val iconColor: Color
}

data class NavigationToolCard(
    override val title: String,
    override val route: String,
    override val imageRes: Int? = null,
    override val cardColor: Color = Color.White,
    override val iconColor: Color = Color(0xFF4B6FFF)
) : ToolCard

@Composable
fun GridScreen(navController: NavHostController) {
    val cards: List<ToolCard> = listOf(
        NavigationToolCard("Land Size Calculator", "szCalc", R.drawable.ic_launcher_foreground, Color(0xFFEFF8FF), Color(0xFF4A7BD1)),
        NavigationToolCard("Court Fee Calculator", "cFee", R.drawable.ic_launcher_foreground, Color(0xFFFFF4E6), Color(0xFFDA7A32)),
        NavigationToolCard("Calculator", "calc", R.drawable.ic_launcher_foreground, Color(0xFFF1F0FF), Color(0xFF7464C9)),
        NavigationToolCard("Legal Search", "legalSearch", R.drawable.ic_launcher_foreground, Color(0xFFEAF8F1), Color(0xFF328B66))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFEEF4FF), Color(0xFFE6ECF8))
                )
            )
            .padding(12.dp)
    ) {
        androidx.compose.material3.Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFB9C9F3)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF5579D9)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF5579D9), Color(0xFF738FDB), Color(0xFF5A78C7))
                        )
                    )
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tool Bunch",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        androidx.compose.material3.Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFC8D4EC)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBFF)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 130.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(cards) { card ->
                    ToolCardView(card = card) {
                        navController.navigate(card.route)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolCardView(card: ToolCard, onClick: () -> Unit) {
    androidx.compose.material3.Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, card.iconColor.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(
            containerColor = card.cardColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            card.imageRes?.let { imageRes ->
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            color = card.iconColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(imageRes),
                        contentDescription = card.title,
                        modifier = Modifier.size(40.dp),
                        colorFilter = ColorFilter.tint(card.iconColor)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = card.title,
                color = Color(0xFF1D2745),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

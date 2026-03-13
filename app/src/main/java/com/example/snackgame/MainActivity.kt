package com.example.snackgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SnackGameScreen()
            }
        }
    }
}

enum class Direction { UP, DOWN, LEFT, RIGHT }

data class Cell(val x: Int, val y: Int)

@Composable
fun SnackGameScreen() {
    val boardSize = 20
    var direction by remember { mutableStateOf(Direction.RIGHT) }
    var snake by remember {
        mutableStateOf(
            listOf(
                Cell(10, 10),
                Cell(9, 10),
                Cell(8, 10)
            )
        )
    }
    var food by remember { mutableStateOf(randomFood(boardSize, snake)) }
    var gameOver by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (!gameOver) {
            delay(180)

            val head = snake.first()
            val nextHead = when (direction) {
                Direction.UP -> Cell(head.x, head.y - 1)
                Direction.DOWN -> Cell(head.x, head.y + 1)
                Direction.LEFT -> Cell(head.x - 1, head.y)
                Direction.RIGHT -> Cell(head.x + 1, head.y)
            }

            val hitsWall = nextHead.x !in 0 until boardSize || nextHead.y !in 0 until boardSize
            val hitsSelf = snake.contains(nextHead)

            if (hitsWall || hitsSelf) {
                gameOver = true
            } else {
                snake = if (nextHead == food) {
                    val grown = listOf(nextHead) + snake
                    food = randomFood(boardSize, grown)
                    grown
                } else {
                    listOf(nextHead) + snake.dropLast(1)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111111))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (gameOver) "Game Over" else "Snack Length: ${snake.size}",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall
        )

        GameBoard(
            boardSize = boardSize,
            snake = snake,
            food = food,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        DirectionControls(onDirectionChange = { newDirection ->
            direction = when {
                direction == Direction.UP && newDirection == Direction.DOWN -> direction
                direction == Direction.DOWN && newDirection == Direction.UP -> direction
                direction == Direction.LEFT && newDirection == Direction.RIGHT -> direction
                direction == Direction.RIGHT && newDirection == Direction.LEFT -> direction
                else -> newDirection
            }
        })
    }
}

@Composable
fun GameBoard(
    boardSize: Int,
    snake: List<Cell>,
    food: Cell,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .border(4.dp, Color.Gray)
            .padding(4.dp)
            .background(Color.Black)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val cellWidth = size.width / boardSize
            val cellHeight = size.height / boardSize

            snake.forEachIndexed { index, part ->
                drawRect(
                    color = if (index == 0) Color(0xFF00E676) else Color(0xFF00C853),
                    topLeft = Offset(part.x * cellWidth, part.y * cellHeight),
                    size = androidx.compose.ui.geometry.Size(cellWidth, cellHeight)
                )
            }

            drawRect(
                color = Color(0xFFFF5252),
                topLeft = Offset(food.x * cellWidth, food.y * cellHeight),
                size = androidx.compose.ui.geometry.Size(cellWidth, cellHeight)
            )
        }
    }
}

@Composable
fun DirectionControls(onDirectionChange: (Direction) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { onDirectionChange(Direction.UP) }) {
            Text("Up")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onDirectionChange(Direction.LEFT) }, modifier = Modifier.size(width = 100.dp, height = 48.dp)) {
                Text("Left")
            }
            Button(onClick = { onDirectionChange(Direction.RIGHT) }, modifier = Modifier.size(width = 100.dp, height = 48.dp)) {
                Text("Right")
            }
        }
        Button(onClick = { onDirectionChange(Direction.DOWN) }) {
            Text("Down")
        }
    }
}

fun randomFood(boardSize: Int, snake: List<Cell>): Cell {
    var next = Cell(Random.nextInt(boardSize), Random.nextInt(boardSize))
    while (snake.contains(next)) {
        next = Cell(Random.nextInt(boardSize), Random.nextInt(boardSize))
    }
    return next
}

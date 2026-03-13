package com.example.snackgame;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private SnakeGameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView statusText = findViewById(R.id.statusText);
        gameView = findViewById(R.id.gameView);

        gameView.setStatusListener((length, isGameOver) -> {
            if (isGameOver) {
                statusText.setText(getString(R.string.game_over, length));
            } else {
                statusText.setText(getString(R.string.snack_length, length));
            }
        });

        Button upButton = findViewById(R.id.buttonUp);
        Button downButton = findViewById(R.id.buttonDown);
        Button leftButton = findViewById(R.id.buttonLeft);
        Button rightButton = findViewById(R.id.buttonRight);
        Button restartButton = findViewById(R.id.buttonRestart);

        upButton.setOnClickListener(v -> gameView.changeDirection(SnakeGameView.Direction.UP));
        downButton.setOnClickListener(v -> gameView.changeDirection(SnakeGameView.Direction.DOWN));
        leftButton.setOnClickListener(v -> gameView.changeDirection(SnakeGameView.Direction.LEFT));
        rightButton.setOnClickListener(v -> gameView.changeDirection(SnakeGameView.Direction.RIGHT));
        restartButton.setOnClickListener(v -> gameView.restart());
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.stop();
    }
}

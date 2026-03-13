package com.example.snackgame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnakeGameView extends View {
    public enum Direction {UP, DOWN, LEFT, RIGHT}

    public interface StatusListener {
        void onStatusChanged(int length, boolean gameOver);
    }

    private static final int BOARD_SIZE = 20;
    private static final long TICK_MS = 180L;

    private final Paint wallPaint = new Paint();
    private final Paint snakeHeadPaint = new Paint();
    private final Paint snakeBodyPaint = new Paint();
    private final Paint foodPaint = new Paint();
    private final Paint bgPaint = new Paint();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            step();
            if (running && !gameOver) {
                handler.postDelayed(this, TICK_MS);
            }
        }
    };

    private final List<Cell> snake = new ArrayList<>();
    private Direction direction = Direction.RIGHT;
    private Cell food;
    private boolean gameOver = false;
    private boolean running = false;
    private StatusListener statusListener;

    public SnakeGameView(Context context) {
        super(context);
        init();
    }

    public SnakeGameView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SnakeGameView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        wallPaint.setColor(Color.GRAY);
        snakeHeadPaint.setColor(Color.parseColor("#00E676"));
        snakeBodyPaint.setColor(Color.parseColor("#00C853"));
        foodPaint.setColor(Color.parseColor("#FF5252"));
        bgPaint.setColor(Color.BLACK);

        restart();
    }

    public void setStatusListener(StatusListener statusListener) {
        this.statusListener = statusListener;
        dispatchStatus();
    }

    public void start() {
        if (!running && !gameOver) {
            running = true;
            handler.postDelayed(ticker, TICK_MS);
        }
    }

    public void stop() {
        running = false;
        handler.removeCallbacks(ticker);
    }

    public void restart() {
        stop();
        snake.clear();
        snake.add(new Cell(10, 10));
        snake.add(new Cell(9, 10));
        snake.add(new Cell(8, 10));
        direction = Direction.RIGHT;
        gameOver = false;
        food = randomFood();
        dispatchStatus();
        invalidate();
    }

    public void changeDirection(Direction newDirection) {
        if ((direction == Direction.UP && newDirection == Direction.DOWN)
                || (direction == Direction.DOWN && newDirection == Direction.UP)
                || (direction == Direction.LEFT && newDirection == Direction.RIGHT)
                || (direction == Direction.RIGHT && newDirection == Direction.LEFT)) {
            return;
        }
        direction = newDirection;
    }

    private void step() {
        if (gameOver || snake.isEmpty()) {
            return;
        }

        Cell head = snake.get(0);
        Cell nextHead;
        switch (direction) {
            case UP:
                nextHead = new Cell(head.x, head.y - 1);
                break;
            case DOWN:
                nextHead = new Cell(head.x, head.y + 1);
                break;
            case LEFT:
                nextHead = new Cell(head.x - 1, head.y);
                break;
            default:
                nextHead = new Cell(head.x + 1, head.y);
                break;
        }

        boolean hitsWall = nextHead.x < 0 || nextHead.y < 0 || nextHead.x >= BOARD_SIZE || nextHead.y >= BOARD_SIZE;
        boolean hitsSelf = snake.contains(nextHead);

        if (hitsWall || hitsSelf) {
            gameOver = true;
            running = false;
            dispatchStatus();
            invalidate();
            return;
        }

        snake.add(0, nextHead);
        if (nextHead.equals(food)) {
            food = randomFood();
        } else {
            snake.remove(snake.size() - 1);
        }

        dispatchStatus();
        invalidate();
    }

    private void dispatchStatus() {
        if (statusListener != null) {
            statusListener.onStatusChanged(snake.size(), gameOver);
        }
    }

    private Cell randomFood() {
        Cell next;
        do {
            next = new Cell(random.nextInt(BOARD_SIZE), random.nextInt(BOARD_SIZE));
        } while (snake.contains(next));
        return next;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();
        canvas.drawRect(0, 0, width, height, wallPaint);

        float inset = 8f;
        float playLeft = inset;
        float playTop = inset;
        float playRight = width - inset;
        float playBottom = height - inset;

        canvas.drawRect(playLeft, playTop, playRight, playBottom, bgPaint);

        float cellWidth = (playRight - playLeft) / BOARD_SIZE;
        float cellHeight = (playBottom - playTop) / BOARD_SIZE;

        for (int i = 0; i < snake.size(); i++) {
            Cell part = snake.get(i);
            float left = playLeft + (part.x * cellWidth);
            float top = playTop + (part.y * cellHeight);
            Paint paint = i == 0 ? snakeHeadPaint : snakeBodyPaint;
            canvas.drawRect(left, top, left + cellWidth, top + cellHeight, paint);
        }

        float foodLeft = playLeft + (food.x * cellWidth);
        float foodTop = playTop + (food.y * cellHeight);
        canvas.drawRect(foodLeft, foodTop, foodLeft + cellWidth, foodTop + cellHeight, foodPaint);
    }

    private static final class Cell {
        final int x;
        final int y;

        Cell(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Cell)) return false;
            Cell cell = (Cell) obj;
            return x == cell.x && y == cell.y;
        }

        @Override
        public int hashCode() {
            return (31 * x) + y;
        }
    }
}

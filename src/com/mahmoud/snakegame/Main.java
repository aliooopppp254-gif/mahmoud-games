package com.mahmoud.snakegame;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class Main extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new GameView(this));
    }

    public static class GameView extends View {
        private Paint paint = new Paint();
        private Random random = new Random();
        private int screenW, screenH;
        private int cellSize = 40;
        private int cols, rows;
        private ArrayList<int[]> snake = new ArrayList<>();
        private int[] food = new int[2];
        private int dirX = 1, dirY = 0;
        private int nextDirX = 1, nextDirY = 0;
        private int score = 0;
        private boolean gameOver = false;
        private long lastMove = 0;
        private int moveDelay = 180;
        private boolean started = false;

        public GameView(Context context) {
            super(context);
            setFocusable(true);
            setFocusableInTouchMode(true);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            screenW = w;
            screenH = h;
            cols = w / cellSize;
            rows = (h - 120) / cellSize;
            resetGame();
        }

        private void resetGame() {
            snake.clear();
            int startX = cols / 2;
            int startY = rows / 2;
            snake.add(new int[]{startX, startY});
            snake.add(new int[]{startX - 1, startY});
            snake.add(new int[]{startX - 2, startY});
            dirX = 1; dirY = 0;
            nextDirX = 1; nextDirY = 0;
            score = 0;
            gameOver = false;
            started = false;
            moveDelay = 180;
            spawnFood();
            lastMove = System.currentTimeMillis();
            postInvalidateDelayed(16);
        }

        private void spawnFood() {
            boolean onSnake;
            do {
                food[0] = random.nextInt(cols);
                food[1] = random.nextInt(rows);
                onSnake = false;
                for (int[] s : snake) {
                    if (s[0] == food[0] && s[1] == food[1]) {
                        onSnake = true;
                        break;
                    }
                }
            } while (onSnake);
        }

        private void update() {
            if (gameOver) return;
            if (!started) return;
            long now = System.currentTimeMillis();
            if (now - lastMove < moveDelay) {
                postInvalidateDelayed(16);
                return;
            }
            lastMove = now;

            dirX = nextDirX;
            dirY = nextDirY;

            int[] head = snake.get(0);
            int newX = head[0] + dirX;
            int newY = head[1] + dirY;

            // Wall collision
            if (newX < 0 || newX >= cols || newY < 0 || newY >= rows) {
                gameOver = true;
                postInvalidateDelayed(16);
                return;
            }

            // Self collision
            for (int[] s : snake) {
                if (s[0] == newX && s[1] == newY) {
                    gameOver = true;
                    postInvalidateDelayed(16);
                    return;
                }
            }

            snake.add(0, new int[]{newX, newY});

            // Food
            if (newX == food[0] && newY == food[1]) {
                score += 10;
                spawnFood();
                if (moveDelay > 80) moveDelay -= 3;
            } else {
                snake.remove(snake.size() - 1);
            }

            postInvalidateDelayed(16);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (gameOver) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    resetGame();
                }
                return true;
            }
            if (!started) {
                started = true;
                lastMove = System.currentTimeMillis();
                return true;
            }
            float x = event.getX();
            float y = event.getY();
            int[] head = snake.get(0);
            float headX = head[0] * cellSize + cellSize / 2f;
            float headY = head[1] * cellSize + cellSize / 2f + 60;

            float dx = x - headX;
            float dy = y - headY;

            if (Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0 && dirX != -1) { nextDirX = 1; nextDirY = 0; }
                else if (dx < 0 && dirX != 1) { nextDirX = -1; nextDirY = 0; }
            } else {
                if (dy > 0 && dirY != -1) { nextDirX = 0; nextDirY = 1; }
                else if (dy < 0 && dirY != 1) { nextDirX = 0; nextDirY = -1; }
            }
            return true;
        }

        @Override
        public boolean onKeyDown(int keyCode, KeyEvent event) {
            if (gameOver) {
                if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER) {
                    resetGame();
                }
                return true;
            }
            if (!started) {
                started = true;
                lastMove = System.currentTimeMillis();
                return true;
            }
            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                case KeyEvent.KEYCODE_L:
                    if (dirX != -1) { nextDirX = 1; nextDirY = 0; }
                    break;
                case KeyEvent.KEYCODE_DPAD_LEFT:
                case KeyEvent.KEYCODE_J:
                    if (dirX != 1) { nextDirX = -1; nextDirY = 0; }
                    break;
                case KeyEvent.KEYCODE_DPAD_UP:
                case KeyEvent.KEYCODE_I:
                    if (dirY != 1) { nextDirX = 0; nextDirY = -1; }
                    break;
                case KeyEvent.KEYCODE_DPAD_DOWN:
                case KeyEvent.KEYCODE_K:
                    if (dirY != -1) { nextDirX = 0; nextDirY = 1; }
                    break;
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.BLACK);

            // Grid
            paint.setColor(Color.argb(30, 255, 255, 255));
            paint.setStrokeWidth(1);
            for (int i = 0; i <= cols; i++) {
                canvas.drawLine(i * cellSize, 60, i * cellSize, 60 + rows * cellSize, paint);
            }
            for (int i = 0; i <= rows; i++) {
                canvas.drawLine(0, 60 + i * cellSize, cols * cellSize, 60 + i * cellSize, paint);
            }

            // Food
            paint.setColor(Color.RED);
            canvas.drawCircle(food[0] * cellSize + cellSize / 2f, 60 + food[1] * cellSize + cellSize / 2f, cellSize / 2f - 4, paint);

            // Snake
            for (int i = 0; i < snake.size(); i++) {
                int[] s = snake.get(i);
                if (i == 0) paint.setColor(Color.GREEN);
                else paint.setColor(Color.argb(200, 0, 180, 0));
                canvas.drawRect(s[0] * cellSize + 2, 60 + s[1] * cellSize + 2, (s[0] + 1) * cellSize - 2, 60 + (s[1] + 1) * cellSize - 2, paint);
            }

            // Score
            paint.setColor(Color.WHITE);
            paint.setTextSize(40);
            canvas.drawText("النقاط: " + score, 20, 50, paint);

            // Start prompt
            if (!started && !gameOver) {
                paint.setColor(Color.YELLOW);
                paint.setTextSize(44);
                canvas.drawText("اضغط للبدء", screenW / 2f - 120, screenH / 2f, paint);
            }

            // Game over
            if (gameOver) {
                paint.setColor(Color.RED);
                paint.setTextSize(64);
                canvas.drawText("انتهت اللعبة", screenW / 2f - 200, screenH / 2f, paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(36);
                canvas.drawText("النقاط: " + score, screenW / 2f - 80, screenH / 2f + 60, paint);
                canvas.drawText("اضغط لإعادة البدء", screenW / 2f - 160, screenH / 2f + 120, paint);
            } else {
                update();
            }
        }
    }
}
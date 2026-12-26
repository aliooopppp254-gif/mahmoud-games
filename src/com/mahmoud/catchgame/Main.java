package com.mahmoud.catchgame;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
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
        private float paddleW = 220, paddleH = 34;
        private float paddleX, paddleY;
        private ArrayList<Ball> balls = new ArrayList<>();
        private int score = 0;
        private boolean gameOver = false;
        private long lastSpawn = 0;
        private int spawnDelay = 1100;
        private float ballSpeed = 11f;

        public GameView(Context context) {
            super(context);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            screenW = w;
            screenH = h;
            paddleX = w / 2f - paddleW / 2f;
            paddleY = h - 90;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (gameOver) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    resetGame();
                }
                return true;
            }
            float touchX = event.getX();
            paddleX = touchX - paddleW / 2f;
            if (paddleX < 0) paddleX = 0;
            if (paddleX > screenW - paddleW) paddleX = screenW - paddleW;
            return true;
        }

        private void resetGame() {
            balls.clear();
            score = 0;
            gameOver = false;
            ballSpeed = 11f;
            spawnDelay = 1100;
            lastSpawn = System.currentTimeMillis();
            paddleX = screenW / 2f - paddleW / 2f;
            postInvalidateDelayed(16);
        }

        private void update() {
            if (gameOver) return;
            long now = System.currentTimeMillis();
            if (now - lastSpawn > spawnDelay) {
                balls.add(new Ball(random.nextInt(screenW - 100) + 50, -50, 22 + random.nextInt(22), ballSpeed));
                lastSpawn = now;
                if (spawnDelay > 600) spawnDelay -= 40;
                if (ballSpeed < 24f) ballSpeed += 0.4f;
            }

            Iterator<Ball> it = balls.iterator();
            while (it.hasNext()) {
                Ball b = it.next();
                b.y += b.speed;
                if (b.y + b.radius >= paddleY && b.y - b.radius <= paddleY + paddleH &&
                    b.x >= paddleX && b.x <= paddleX + paddleW) {
                    score++;
                    it.remove();
                    continue;
                }
                if (b.y - b.radius > screenH) {
                    gameOver = true;
                    break;
                }
            }
            postInvalidateDelayed(16);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.BLACK);

            paint.setColor(Color.WHITE);
            paint.setTextSize(44);
            canvas.drawText("النقاط: " + score, 20, 70, paint);

            paint.setColor(Color.GREEN);
            canvas.drawRect(paddleX, paddleY, paddleX + paddleW, paddleY + paddleH, paint);

            paint.setColor(Color.RED);
            for (Ball b : balls) {
                canvas.drawCircle(b.x, b.y, b.radius, paint);
            }

            if (gameOver) {
                paint.setColor(Color.YELLOW);
                paint.setTextSize(84);
                canvas.drawText("انتهت اللعبة", screenW / 2f - 340, screenH / 2f, paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(44);
                canvas.drawText("اضغط لإعادة البدء", screenW / 2f - 220, screenH / 2f + 110, paint);
            } else {
                update();
            }
        }

        private class Ball {
            float x, y, radius, speed;
            Ball(float x, float y, float radius, float speed) {
                this.x = x;
                this.y = y;
                this.radius = radius;
                this.speed = speed;
            }
        }
    }
}
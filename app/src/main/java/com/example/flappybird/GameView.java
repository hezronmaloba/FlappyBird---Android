package com.example.flappybird;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    private Handler handler;
    private Runnable runnable;
    private final int UPDATE_MILLIS = 30;

    private int birdX, birdY;
    private int birdVelocity = 0;
    private final int GRAVITY = 3;
    private final int JUMP_VELOCITY = -30;
    private int birdRadius = 40;

    private List<Pipe> pipes;
    private int pipeWidth = 200;
    private int pipeGap = 450;
    private int pipeSpeed = 15;
    private Random random;

    private int score = 0;
    private boolean gameOver = false;
    private boolean gameStarted = false;

    private Paint birdPaint, pipePaint, scorePaint, textPaint;

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                invalidate();
            }
        };

        birdPaint = new Paint();
        birdPaint.setColor(Color.YELLOW);
        birdPaint.setAntiAlias(true);

        pipePaint = new Paint();
        pipePaint.setColor(Color.GREEN);
        pipePaint.setAntiAlias(true);

        scorePaint = new Paint();
        scorePaint.setColor(Color.BLACK);
        scorePaint.setTextSize(100);
        scorePaint.setTextAlign(Paint.Align.CENTER);
        scorePaint.setFakeBoldText(true);

        textPaint = new Paint();
        textPaint.setColor(Color.RED);
        textPaint.setTextSize(80);
        textPaint.setTextAlign(Paint.Align.CENTER);

        random = new Random();
        pipes = new ArrayList<>();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        initGame();
    }

    private void initGame() {
        birdX = getWidth() / 4;
        birdY = getHeight() / 2;
        birdVelocity = 0;
        pipes.clear();
        score = 0;
        gameOver = false;
        gameStarted = false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (gameStarted && !gameOver) {
            // Update bird
            birdVelocity += GRAVITY;
            birdY += birdVelocity;

            // Check boundaries
            if (birdY < 0) birdY = 0;
            if (birdY > getHeight() - birdRadius) {
                birdY = getHeight() - birdRadius;
                gameOver = true;
            }

            // Update pipes
            if (pipes.isEmpty() || pipes.get(pipes.size() - 1).x < getWidth() - 600) {
                int minPipeHeight = 100;
                int maxPipeHeight = getHeight() - pipeGap - 100;
                int topHeight = random.nextInt(maxPipeHeight - minPipeHeight) + minPipeHeight;
                pipes.add(new Pipe(getWidth(), topHeight));
            }

            for (int i = pipes.size() - 1; i >= 0; i--) {
                Pipe p = pipes.get(i);
                p.x -= pipeSpeed;

                // Collision detection
                if (birdX + birdRadius > p.x && birdX - birdRadius < p.x + pipeWidth) {
                    if (birdY - birdRadius < p.topHeight || birdY + birdRadius > p.topHeight + pipeGap) {
                        gameOver = true;
                    }
                }

                // Score update
                if (!p.passed && birdX > p.x + pipeWidth) {
                    p.passed = true;
                    score++;
                }

                if (p.x + pipeWidth < 0) {
                    pipes.remove(i);
                }
            }
        }

        // Draw bird
        canvas.drawCircle(birdX, birdY, birdRadius, birdPaint);

        // Draw pipes
        for (Pipe p : pipes) {
            canvas.drawRect(p.x, 0, p.x + pipeWidth, p.topHeight, pipePaint);
            canvas.drawRect(p.x, p.topHeight + pipeGap, p.x + pipeWidth, getHeight(), pipePaint);
        }

        // Draw score
        canvas.drawText("Score: " + score, getWidth() / 2, 150, scorePaint);

        if (!gameStarted) {
            canvas.drawText("Tap to Start", getWidth() / 2, getHeight() / 2, textPaint);
        } else if (gameOver) {
            canvas.drawText("Game Over!", getWidth() / 2, getHeight() / 2, textPaint);
            canvas.drawText("Tap to Restart", getWidth() / 2, getHeight() / 2 + 150, textPaint);
        } else {
            handler.postDelayed(runnable, UPDATE_MILLIS);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (!gameStarted) {
                gameStarted = true;
                invalidate();
            } else if (gameOver) {
                initGame();
                invalidate();
            } else {
                birdVelocity = JUMP_VELOCITY;
            }
        }
        return true;
    }

    private class Pipe {
        int x;
        int topHeight;
        boolean passed = false;

        Pipe(int x, int topHeight) {
            this.x = x;
            this.topHeight = topHeight;
        }
    }
}

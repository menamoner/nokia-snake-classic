package com.autopilot.nokiasnake;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new SnakeView(this));
    }

    private static class SnakeView extends View {
        private static final int COLS = 20;
        private static final int ROWS = 24;
        private static final int DIR_UP = 0, DIR_RIGHT = 1, DIR_DOWN = 2, DIR_LEFT = 3;

        private final int colorBg = Color.parseColor("#9BBC0F");
        private final int colorScreenBorder = Color.parseColor("#306230");
        private final int colorPixel = Color.parseColor("#0F380F");
        private final int colorPixelLight = Color.parseColor("#8BAC0F");
        private final int colorKeypad = Color.parseColor("#1F2421");
        private final int colorBtn = Color.parseColor("#3A423E");
        private final int colorBtnText = Color.parseColor("#E0E6E3");
        private final int colorWhatsApp = Color.parseColor("#25D366");
        private final int colorCopyright = Color.parseColor("#A8B5AE");

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Random random = new Random();
        private final SharedPreferences prefs;

        private final List<Point> snake = new ArrayList<>();
        private Point food = new Point(10, 10);
        private int direction = DIR_RIGHT;
        private int nextDirection = DIR_RIGHT;
        private int score = 0;
        private int highScore = 0;
        private boolean gameOver = false;
        private boolean paused = false;
        private long delayMs = 170;

        private RectF btnUp, btnDown, btnLeft, btnRight, btnCenter, footerRect;

        private final Runnable gameLoop = new Runnable() {
            @Override
            public void run() {
                if (!gameOver && !paused) {
                    updateGame();
                    invalidate();
                }
                handler.postDelayed(this, delayMs);
            }
        };

        public SnakeView(Context context) {
            super(context);
            prefs = context.getSharedPreferences("nokia_snake", Context.MODE_PRIVATE);
            highScore = prefs.getInt("high_score", 0);
            resetGame();
            handler.postDelayed(gameLoop, delayMs);
        }

        private void resetGame() {
            snake.clear();
            snake.add(new Point(8, 12));
            snake.add(new Point(7, 12));
            snake.add(new Point(6, 12));
            direction = DIR_RIGHT;
            nextDirection = DIR_RIGHT;
            score = 0;
            delayMs = 170;
            gameOver = false;
            paused = false;
            spawnFood();
        }

        private void spawnFood() {
            while (true) {
                int x = random.nextInt(COLS);
                int y = random.nextInt(ROWS);
                boolean onSnake = false;
                for (Point p : snake) {
                    if (p.x == x && p.y == y) {
                        onSnake = true;
                        break;
                    }
                }
                if (!onSnake) {
                    food.set(x, y);
                    break;
                }
            }
        }

        private void updateGame() {
            direction = nextDirection;
            Point head = snake.get(0);
            int nx = head.x;
            int ny = head.y;

            if (direction == DIR_UP) ny--;
            else if (direction == DIR_DOWN) ny++;
            else if (direction == DIR_LEFT) nx--;
            else if (direction == DIR_RIGHT) nx++;

            if (nx < 0) nx = COLS - 1;
            if (nx >= COLS) nx = 0;
            if (ny < 0) ny = ROWS - 1;
            if (ny >= ROWS) ny = 0;

            for (int i = 0; i < snake.size() - 1; i++) {
                Point p = snake.get(i);
                if (p.x == nx && p.y == ny) {
                    gameOver = true;
                    if (score > highScore) {
                        highScore = score;
                        prefs.edit().putInt("high_score", highScore).apply();
                    }
                    return;
                }
            }

            snake.add(0, new Point(nx, ny));
            if (nx == food.x && ny == food.y) {
                score += 10;
                if (score > highScore) {
                    highScore = score;
                    prefs.edit().putInt("high_score", highScore).apply();
                }
                if (delayMs > 75) delayMs -= 4;
                spawnFood();
            } else {
                snake.remove(snake.size() - 1);
            }
        }

        private void openWhatsApp() {
            try {
                String url = "https://wa.me/201552327599";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                getContext().startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "WhatsApp: 01552327599", Toast.LENGTH_LONG).show();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();

            canvas.drawColor(colorKeypad);

            float pad = w * 0.05f;
            float screenTop = pad;
            float screenHeight = h * 0.51f;
            float screenLeft = pad;
            float screenRight = w - pad;
            float screenBottom = screenTop + screenHeight;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colorScreenBorder);
            canvas.drawRoundRect(screenLeft - 10, screenTop - 10, screenRight + 10, screenBottom + 10, 24, 24, paint);

            paint.setColor(colorBg);
            canvas.drawRoundRect(screenLeft, screenTop, screenRight, screenBottom, 16, 16, paint);

            float headerH = screenHeight * 0.11f;
            paint.setColor(colorPixel);
            paint.setTypeface(Typeface.MONOSPACE);
            paint.setTextSize(headerH * 0.60f);
            paint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText("SCORE: " + score, screenLeft + 18, screenTop + headerH * 0.72f, paint);
            paint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText("BEST: " + highScore, screenRight - 18, screenTop + headerH * 0.72f, paint);

            paint.setStrokeWidth(4f);
            canvas.drawLine(screenLeft + 10, screenTop + headerH, screenRight - 10, screenTop + headerH, paint);

            float gridTop = screenTop + headerH + 10;
            float gridBottom = screenBottom - 12;
            float gridLeft = screenLeft + 12;
            float gridRight = screenRight - 12;

            float cellW = (gridRight - gridLeft) / COLS;
            float cellH = (gridBottom - gridTop) / ROWS;
            float cell = Math.min(cellW, cellH);

            float offsetX = gridLeft + ((gridRight - gridLeft) - cell * COLS) / 2f;
            float offsetY = gridTop + ((gridBottom - gridTop) - cell * ROWS) / 2f;

            paint.setColor(colorPixelLight);
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    float l = offsetX + c * cell + 2;
                    float t = offsetY + r * cell + 2;
                    canvas.drawRect(l, t, l + cell - 4, t + cell - 4, paint);
                }
            }

            paint.setColor(colorPixel);
            float fx = offsetX + food.x * cell + cell / 2f;
            float fy = offsetY + food.y * cell + cell / 2f;
            canvas.drawCircle(fx, fy, cell * 0.38f, paint);

            for (int i = 0; i < snake.size(); i++) {
                Point p = snake.get(i);
                float l = offsetX + p.x * cell + 1.5f;
                float t = offsetY + p.y * cell + 1.5f;
                canvas.drawRoundRect(l, t, l + cell - 3f, t + cell - 3f, 6, 6, paint);
            }

            if (gameOver || paused) {
                paint.setColor(colorBg);
                float boxW = (screenRight - screenLeft) * 0.76f;
                float boxH = screenHeight * 0.28f;
                float bx = (screenLeft + screenRight - boxW) / 2f;
                float by = (gridTop + gridBottom - boxH) / 2f;
                canvas.drawRect(bx, by, bx + boxW, by + boxH, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(6f);
                paint.setColor(colorPixel);
                canvas.drawRect(bx, by, bx + boxW, by + boxH, paint);

                paint.setStyle(Paint.Style.FILL);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(boxH * 0.30f);
                canvas.drawText(gameOver ? "GAME OVER" : "PAUSED", w / 2f, by + boxH * 0.45f, paint);
                paint.setTextSize(boxH * 0.20f);
                canvas.drawText(gameOver ? "Press OK to Restart" : "Press OK to Resume", w / 2f, by + boxH * 0.78f, paint);
            }

            float footerH = h * 0.065f;
            float footerBottom = h - (pad * 0.5f);
            float footerTop = footerBottom - footerH;
            footerRect = new RectF(screenLeft, footerTop, screenRight, footerBottom);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.parseColor("#28302C"));
            canvas.drawRoundRect(footerRect, 16, 16, paint);

            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            paint.setColor(colorCopyright);
            paint.setTextSize(footerH * 0.30f);
            canvas.drawText("© MINA MONIR", w / 2f, footerTop + footerH * 0.42f, paint);

            paint.setColor(colorWhatsApp);
            paint.setTextSize(footerH * 0.32f);
            canvas.drawText("WhatsApp: 01552327599 (Tap to Chat)", w / 2f, footerTop + footerH * 0.82f, paint);

            float padTop = screenBottom + h * 0.02f;
            float padBottom = footerTop - h * 0.015f;
            float cx = w / 2f;
            float cy = (padTop + padBottom) / 2f;
            float btnSize = Math.min(w * 0.22f, (padBottom - padTop) * 0.31f);
            float gap = btnSize * 1.12f;

            btnUp = new RectF(cx - btnSize / 2f, cy - gap - btnSize / 2f, cx + btnSize / 2f, cy - gap + btnSize / 2f);
            btnDown = new RectF(cx - btnSize / 2f, cy + gap - btnSize / 2f, cx + btnSize / 2f, cy + gap + btnSize / 2f);
            btnLeft = new RectF(cx - gap - btnSize / 2f, cy - btnSize / 2f, cx - gap + btnSize / 2f, cy + btnSize / 2f);
            btnRight = new RectF(cx + gap - btnSize / 2f, cy - btnSize / 2f, cx + gap + btnSize / 2f, cy + btnSize / 2f);
            btnCenter = new RectF(cx - btnSize * 0.44f, cy - btnSize * 0.44f, cx + btnSize * 0.44f, cy + btnSize * 0.44f);

            drawControlBtn(canvas, btnUp, "▲");
            drawControlBtn(canvas, btnDown, "▼");
            drawControlBtn(canvas, btnLeft, "◄");
            drawControlBtn(canvas, btnRight, "►");
            drawControlBtn(canvas, btnCenter, gameOver ? "↻" : "OK");
        }

        private void drawControlBtn(Canvas canvas, RectF rect, String label) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colorBtn);
            canvas.drawRoundRect(rect, 28, 28, paint);

            paint.setColor(colorBtnText);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(rect.height() * 0.42f);
            canvas.drawText(label, rect.centerX(), rect.centerY() + rect.height() * 0.15f, paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                float x = event.getX();
                float y = event.getY();

                if (btnUp != null && btnUp.contains(x, y)) {
                    if (direction != DIR_DOWN) nextDirection = DIR_UP;
                } else if (btnDown != null && btnDown.contains(x, y)) {
                    if (direction != DIR_UP) nextDirection = DIR_DOWN;
                } else if (btnLeft != null && btnLeft.contains(x, y)) {
                    if (direction != DIR_RIGHT) nextDirection = DIR_LEFT;
                } else if (btnRight != null && btnRight.contains(x, y)) {
                    if (direction != DIR_LEFT) nextDirection = DIR_RIGHT;
                } else if (btnCenter != null && btnCenter.contains(x, y)) {
                    if (gameOver) resetGame();
                    else paused = !paused;
                    invalidate();
                } else if (footerRect != null && footerRect.contains(x, y)) {
                    openWhatsApp();
                }
                return true;
            }
            return super.onTouchEvent(event);
        }
    }
}

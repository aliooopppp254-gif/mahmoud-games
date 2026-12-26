package com.mahmoud.openworld;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Bundle;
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
        private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Random random = new Random(42);
        private int screenW, screenH;
        private int worldW = 4000, worldH = 4000;
        private float camX, camY;
        private float playerX, playerY;
        private float playerSpeed = 4f;
        private float playerAngle = 0;
        private boolean moving = false;
        private float moveX, moveY;
        private long lastFrame = 0;

        // Joystick
        private float joyBaseX, joyBaseY, joyKnobX, joyKnobY;
        private float joyRadius = 80;
        private boolean joyActive = false;
        private int joyPointer = -1;

        // Time & Weather
        private float timeOfDay = 0.3f; // 0=midnight, 0.5=noon
        private float timeSpeed = 0.00005f;
        private int weather = 0; // 0=clear,1=rain,2=fog
        private long lastWeatherChange = 0;
        private ArrayList<float[]> rainDrops = new ArrayList<>();

        // World objects
        private ArrayList<Building> buildings = new ArrayList<>();
        private ArrayList<Tree> trees = new ArrayList<>();
        private ArrayList<NPC> npcs = new ArrayList<>();
        private ArrayList<Item> items = new ArrayList<>();

        // Player stats
        private int health = 100;
        private int stamina = 100;
        private int level = 1;
        private int xp = 0;
        private int gold = 0;
        private ArrayList<String> inventory = new ArrayList<>();
        private String currentQuest = "استكشف العالم";
        private int questProgress = 0;
        private int questTarget = 5;

        // Interaction
        private String interactionText = "";
        private long interactionTime = 0;
        private NPC talkingTo = null;
        private ArrayList<String> dialogLines = new ArrayList<>();
        private int dialogIndex = 0;

        // Minimap
        private boolean showMap = false;

        private class Building {
            float x, y, w, h;
            int type; // 0=house,1=shop,2=tower
            String name;
            Building(float x, float y, float w, float h, int type, String name) {
                this.x = x; this.y = y; this.w = w; this.h = h; this.type = type; this.name = name;
            }
        }

        private class Tree {
            float x, y, size;
            int type; // 0=oak,1=pine,2=palm
            Tree(float x, float y, float size, int type) {
                this.x = x; this.y = y; this.size = size; this.type = type;
            }
        }

        private class NPC {
            float x, y;
            String name;
            String[] dialog;
            int color;
            boolean questGiven = false;
            NPC(float x, float y, String name, String[] dialog, int color) {
                this.x = x; this.y = y; this.name = name; this.dialog = dialog; this.color = color;
            }
        }

        private class Item {
            float x, y;
            String name;
            int value;
            boolean collected = false;
            Item(float x, float y, String name, int value) {
                this.x = x; this.y = y; this.name = name; this.value = value;
            }
        }

        public GameView(Context context) {
            super(context);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            screenW = w;
            screenH = h;
            playerX = worldW / 2f;
            playerY = worldH / 2f;
            camX = playerX - screenW / 2f;
            camY = playerY - screenH / 2f;
            joyBaseX = 120;
            joyBaseY = screenH - 120;
            joyKnobX = joyBaseX;
            joyKnobY = joyBaseY;
            generateWorld();
        }

        private void generateWorld() {
            // Buildings
            String[] houseNames = {"منزل", "كوخ", "فيلا", "مزرعة"};
            for (int i = 0; i < 40; i++) {
                float x = random.nextFloat() * (worldW - 200) + 100;
                float y = random.nextFloat() * (worldH - 200) + 100;
                float w = 80 + random.nextInt(60);
                float h = 60 + random.nextInt(40);
                int type = random.nextInt(3);
                buildings.add(new Building(x, y, w, h, type, houseNames[random.nextInt(houseNames.length)]));
            }

            // Trees
            for (int i = 0; i < 300; i++) {
                float x = random.nextFloat() * worldW;
                float y = random.nextFloat() * worldH;
                float size = 20 + random.nextInt(30);
                trees.add(new Tree(x, y, size, random.nextInt(3)));
            }

            // NPCs
            npcs.add(new NPC(1800, 1600, "الحارس", new String[]{"مرحباً أيها المسافر!", "هذا العالم واسع وخطير.", "اجمع 5 كنوز لفتح الباب."}, Color.rgb(100, 150, 255)));
            npcs.add(new NPC(2200, 2000, "التاجر", new String[]{"أهلاً! أبيع سلع نادرة.", "لديك " + gold + " ذهب.", "تعال لاحقاً."}, Color.rgb(255, 200, 50)));
            npcs.add(new NPC(1500, 2500, "الساحر", new String[]{"السحر قديم هنا...", "احذر من الليل.", "الظلام يجلب الوحوش."}, Color.rgb(200, 100, 255)));
            npcs.add(new NPC(2800, 1200, "الصياد", new String[]{"الطرائد وفيرة هنا.", "استخدم القوس بحذر.", "الغابة مليئة بالحياة."}, Color.rgb(100, 200, 100)));
            npcs.add(new NPC(3200, 3000, "الملك", new String[]{"أنت البطل!", "أنقذ مملكتي.", "الجوائز بانتظارك."}, Color.rgb(255, 215, 0)));

            // Items (treasures)
            String[] itemNames = {"ذهب", "جوهرة", "مفتاح", "كتاب", "سيف"};
            for (int i = 0; i < 20; i++) {
                float x = random.nextFloat() * (worldW - 200) + 100;
                float y = random.nextFloat() * (worldH - 200) + 100;
                items.add(new Item(x, y, itemNames[random.nextInt(itemNames.length)], 10 + random.nextInt(40)));
            }

            // Rain drops
            for (int i = 0; i < 200; i++) {
                rainDrops.add(new float[]{random.nextFloat() * screenW, random.nextFloat() * screenH, 5 + random.nextFloat() * 10});
            }
        }

        private void update() {
            long now = System.currentTimeMillis();
            if (lastFrame == 0) lastFrame = now;
            float dt = (now - lastFrame) / 16f;
            lastFrame = now;

            // Time
            timeOfDay += timeSpeed * dt;
            if (timeOfDay > 1f) timeOfDay = 0f;

            // Weather change
            if (now - lastWeatherChange > 30000) {
                weather = random.nextInt(3);
                lastWeatherChange = now;
            }

            // Movement
            if (joyActive) {
                float dx = joyKnobX - joyBaseX;
                float dy = joyKnobY - joyBaseY;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist > 5) {
                    float nx = dx / dist;
                    float ny = dy / dist;
                    float speed = playerSpeed * Math.min(dist / joyRadius, 1f);
                    playerX += nx * speed * dt;
                    playerY += ny * speed * dt;
                    playerAngle = (float) Math.toDegrees(Math.atan2(ny, nx));
                    moving = true;
                    stamina = Math.max(0, stamina - 1);
                }
            } else {
                moving = false;
                stamina = Math.min(100, stamina + 1);
            }

            // Bounds
            playerX = Math.max(20, Math.min(worldW - 20, playerX));
            playerY = Math.max(20, Math.min(worldH - 20, playerY));

            // Camera follow
            float targetCamX = playerX - screenW / 2f;
            float targetCamY = playerY - screenH / 2f;
            camX += (targetCamX - camX) * 0.1f * dt;
            camY += (targetCamY - camY) * 0.1f * dt;
            camX = Math.max(0, Math.min(worldW - screenW, camX));
            camY = Math.max(0, Math.min(worldH - screenH, camY));

            // Collect items
            for (Item item : items) {
                if (!item.collected) {
                    float d = dist(playerX, playerY, item.x, item.y);
                    if (d < 30) {
                        item.collected = true;
                        inventory.add(item.name);
                        gold += item.value;
                        xp += 15;
                        questProgress++;
                        showInteraction("جمع: " + item.name + " (+" + item.value + " ذهب)");
                        if (questProgress >= questTarget) {
                            currentQuest = "أكملت المهمة!";
                            level++;
                            xp = 0;
                        }
                    }
                }
            }

            // Rain update
            if (weather == 1) {
                for (float[] drop : rainDrops) {
                    drop[1] += drop[2] * dt;
                    if (drop[1] > screenH) {
                        drop[1] = -10;
                        drop[0] = random.nextFloat() * screenW;
                    }
                }
            }

            // Dialog auto-close
            if (talkingTo != null && System.currentTimeMillis() - interactionTime > 4000) {
                talkingTo = null;
                dialogLines.clear();
            }

            postInvalidateDelayed(16);
        }

        private float dist(float x1, float y1, float x2, float y2) {
            float dx = x1 - x2, dy = y1 - y2;
            return (float) Math.sqrt(dx * dx + dy * dy);
        }

        private void showInteraction(String text) {
            interactionText = text;
            interactionTime = System.currentTimeMillis();
        }

        private void talkTo(NPC npc) {
            talkingTo = npc;
            dialogLines.clear();
            for (String line : npc.dialog) {
                dialogLines.add(line);
            }
            dialogIndex = 0;
            interactionTime = System.currentTimeMillis();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            int pointerIndex = event.getActionIndex();
            int pointerId = event.getPointerId(pointerIndex);

            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                float x = event.getX(pointerIndex);
                float y = event.getY(pointerIndex);

                // Joystick touch
                float d = dist(x, y, joyBaseX, joyBaseY);
                if (d < joyRadius * 2) {
                    joyActive = true;
                    joyPointer = pointerId;
                    joyKnobX = Math.max(joyBaseX - joyRadius, Math.min(joyBaseX + joyRadius, x));
                    joyKnobY = Math.max(joyBaseY - joyRadius, Math.min(joyBaseY + joyRadius, y));
                    return true;
                }

                // Check NPC interaction
                for (NPC npc : npcs) {
                    float sx = npc.x - camX;
                    float sy = npc.y - camY;
                    if (dist(x, y, sx, sy) < 60) {
                        talkTo(npc);
                        return true;
                    }
                }

                // Map toggle (top right)
                if (x > screenW - 80 && y < 80) {
                    showMap = !showMap;
                    return true;
                }

                // Inventory toggle
                if (x > screenW - 80 && y > screenH - 80) {
                    showMap = false;
                    return true;
                }
            }

            if (action == MotionEvent.ACTION_MOVE) {
                if (joyActive) {
                    for (int i = 0; i < event.getPointerCount(); i++) {
                        if (event.getPointerId(i) == joyPointer) {
                            float x = event.getX(i);
                            float y = event.getY(i);
                            float dx = x - joyBaseX;
                            float dy = y - joyBaseY;
                            float d = (float) Math.sqrt(dx * dx + dy * dy);
                            if (d > joyRadius) {
                                dx = dx / d * joyRadius;
                                dy = dy / d * joyRadius;
                            }
                            joyKnobX = joyBaseX + dx;
                            joyKnobY = joyBaseY + dy;
                        }
                    }
                }
            }

            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
                if (pointerId == joyPointer) {
                    joyActive = false;
                    joyPointer = -1;
                    joyKnobX = joyBaseX;
                    joyKnobY = joyBaseY;
                }
            }

            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            update();

            // Sky color based on time
            int skyColor;
            if (timeOfDay < 0.25f) {
                skyColor = Color.rgb(10, 10, 40); // night
            } else if (timeOfDay < 0.35f) {
                skyColor = Color.rgb(255, 120, 50); // sunrise
            } else if (timeOfDay < 0.65f) {
                skyColor = Color.rgb(135, 206, 235); // day
            } else if (timeOfDay < 0.75f) {
                skyColor = Color.rgb(255, 100, 50); // sunset
            } else {
                skyColor = Color.rgb(20, 20, 60); // dusk
            }
            canvas.drawColor(skyColor);

            // Ground
            paint.setColor(Color.rgb(34, 139, 34));
            canvas.drawRect(0, 0, screenW, screenH, paint);

            // Grid lines (world)
            paint.setColor(Color.argb(20, 0, 0, 0));
            paint.setStrokeWidth(1);
            float gridStartX = (float) Math.floor(camX / 200) * 200 - camX;
            float gridStartY = (float) Math.floor(camY / 200) * 200 - camY;
            for (float x = gridStartX; x < screenW; x += 200) {
                canvas.drawLine(x, 0, x, screenH, paint);
            }
            for (float y = gridStartY; y < screenH; y += 200) {
                canvas.drawLine(0, y, screenW, y, paint);
            }

            // Draw trees
            for (Tree t : trees) {
                float sx = t.x - camX;
                float sy = t.y - camY;
                if (sx < -50 || sx > screenW + 50 || sy < -50 || sy > screenH + 50) continue;
                if (t.type == 0) {
                    paint.setColor(Color.rgb(34, 100, 34));
                    canvas.drawCircle(sx, sy, t.size, paint);
                    paint.setColor(Color.rgb(101, 67, 33));
                    canvas.drawRect(sx - 4, sy, sx + 4, sy + t.size * 0.8f, paint);
                } else if (t.type == 1) {
                    paint.setColor(Color.rgb(0, 100, 0));
                    canvas.drawTriangle(sx, sy - t.size, sx - t.size * 0.6f, sy + t.size * 0.5f, sx + t.size * 0.6f, sy + t.size * 0.5f, paint);
                    paint.setColor(Color.rgb(101, 67, 33));
                    canvas.drawRect(sx - 3, sy + t.size * 0.5f, sx + 3, sy + t.size, paint);
                } else {
                    paint.setColor(Color.rgb(0, 150, 0));
                    canvas.drawCircle(sx, sy, t.size * 0.7f, paint);
                    paint.setColor(Color.rgb(139, 90, 43));
                    canvas.drawRect(sx - 3, sy, sx + 3, sy + t.size, paint);
                }
            }

            // Draw buildings
            for (Building b : buildings) {
                float sx = b.x - camX;
                float sy = b.y - camY;
                if (sx < -100 || sx > screenW + 100 || sy < -100 || sy > screenH + 100) continue;
                int color;
                switch (b.type) {
                    case 0: color = Color.rgb(180, 120, 80); break;
                    case 1: color = Color.rgb(100, 100, 180); break;
                    default: color = Color.rgb(150, 150, 150); break;
                }
                paint.setColor(color);
                canvas.drawRect(sx, sy, sx + b.w, sy + b.h, paint);
                paint.setColor(Color.rgb(80, 50, 30));
                canvas.drawRect(sx + b.w * 0.35f, sy + b.h * 0.5f, sx + b.w * 0.65f, sy + b.h, paint);
                // Roof
                paint.setColor(Color.rgb(120, 60, 30));
                canvas.drawTriangle(sx - 5, sy, sx + b.w / 2, sy - 25, sx + b.w + 5, sy, paint);
                // Name
                paint.setColor(Color.WHITE);
                paint.setTextSize(12);
                canvas.drawText(b.name, sx + 5, sy - 30, paint);
            }

            // Draw items
            for (Item item : items) {
                if (item.collected) continue;
                float sx = item.x - camX;
                float sy = item.y - camY;
                if (sx < -20 || sx > screenW + 20 || sy < -20 || sy > screenH + 20) continue;
                paint.setColor(Color.rgb(255, 215, 0));
                canvas.drawCircle(sx, sy, 12, paint);
                paint.setColor(Color.rgb(200, 170, 0));
                canvas.drawCircle(sx, sy, 8, paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(10);
                canvas.drawText(item.name, sx - 15, sy - 18, paint);
            }

            // Draw NPCs
            for (NPC npc : npcs) {
                float sx = npc.x - camX;
                float sy = npc.y - camY;
                if (sx < -30 || sx > screenW + 30 || sy < -30 || sy > screenH + 30) continue;
                paint.setColor(npc.color);
                canvas.drawCircle(sx, sy, 18, paint);
                paint.setColor(Color.WHITE);
                canvas.drawCircle(sx, sy - 5, 6, paint);
                paint.setColor(Color.BLACK);
                canvas.drawCircle(sx - 3, sy - 6, 2, paint);
                canvas.drawCircle(sx + 3, sy - 6, 2, paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(12);
                canvas.drawText(npc.name, sx - 20, sy - 25, paint);
            }

            // Draw player
            float px = playerX - camX;
            float py = playerY - camY;
            paint.setColor(Color.rgb(50, 50, 200));
            canvas.drawCircle(px, py, 16, paint);
            paint.setColor(Color.rgb(255, 220, 180));
            canvas.drawCircle(px, py - 4, 10, paint);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(px - 3, py - 6, 2, paint);
            canvas.drawCircle(px + 3, py - 6, 2, paint);
            // Direction indicator
            float rad = (float) Math.toRadians(playerAngle);
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(3);
            canvas.drawLine(px, py, px + (float) Math.cos(rad) * 25, py + (float) Math.sin(rad) * 25, paint);

            // Weather effects
            if (weather == 1) { // Rain
                paint.setColor(Color.argb(100, 200, 200, 255));
                paint.setStrokeWidth(2);
                for (float[] drop : rainDrops) {
                    canvas.drawLine(drop[0], drop[1], drop[0] + 2, drop[1] + 15, paint);
                }
            } else if (weather == 2) { // Fog
                paint.setColor(Color.argb(60, 200, 200, 200));
                canvas.drawRect(0, 0, screenW, screenH, paint);
            }

            // Night overlay
            if (timeOfDay < 0.25f || timeOfDay > 0.75f) {
                float darkness = 0.6f;
                if (timeOfDay > 0.75f) darkness = (timeOfDay - 0.75f) * 2.4f;
                else if (timeOfDay < 0.25f) darkness = (0.25f - timeOfDay) * 2.4f;
                darkness = Math.min(0.7f, darkness);
                paint.setColor(Color.argb((int)(darkness * 200), 0, 0, 30));
                canvas.drawRect(0, 0, screenW, screenH, paint);
            }

            // HUD - Top bar
            paint.setColor(Color.argb(180, 0, 0, 0));
            canvas.drawRect(0, 0, screenW, 70, paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(24);
            canvas.drawText("❤ " + health, 20, 45, paint);
            canvas.drawText("⚡ " + stamina, 130, 45, paint);
            canvas.drawText("⭐ Lv." + level, 260, 45, paint);
            canvas.drawText("💰 " + gold, 370, 45, paint);
            // Time
            String timeStr;
            if (timeOfDay < 0.25f) timeStr = "🌙 ليل";
            else if (timeOfDay < 0.5f) timeStr = "🌅 صباح";
            else if (timeOfDay < 0.75f) timeStr = "☀️ ظهر";
            else timeStr = "🌆 مساء";
            canvas.drawText(timeStr, screenW - 150, 45, paint);

            // Quest
            paint.setColor(Color.argb(180, 0, 0, 0));
            canvas.drawRect(0, 70, screenW, 100, paint);
            paint.setColor(Color.YELLOW);
            paint.setTextSize(18);
            canvas.drawText("📋 " + currentQuest + " (" + questProgress + "/" + questTarget + ")", 20, 92, paint);

            // Joystick
            paint.setColor(Color.argb(80, 255, 255, 255));
            canvas.drawCircle(joyBaseX, joyBaseY, joyRadius, paint);
            paint.setColor(Color.argb(150, 255, 255, 255));
            canvas.drawCircle(joyKnobX, joyKnobY, 30, paint);

            // Map button
            paint.setColor(Color.argb(150, 0, 0, 0));
            canvas.drawCircle(screenW - 50, 40, 30, paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(20);
            canvas.drawText("🗺", screenW - 60, 48, paint);

            // Interaction text
            if (interactionText.length() > 0 && System.currentTimeMillis() - interactionTime < 3000) {
                paint.setColor(Color.argb(200, 0, 0, 0));
                canvas.drawRoundRect(screenW / 2f - 200, screenH - 120, screenW / 2f + 200, screenH - 80, 15, 15, paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(20);
                canvas.drawText(interactionText, screenW / 2f - 180, screenH - 95, paint);
            }

            // Dialog
            if (talkingTo != null && dialogIndex < dialogLines.size()) {
                paint.setColor(Color.argb(220, 0, 0, 0));
                canvas.drawRoundRect(50, screenH - 200, screenW - 50, screenH - 60, 20, 20, paint);
                paint.setColor(talkingTo.color);
                paint.setTextSize(22);
                canvas.drawText(talkingTo.name + ":", 70, screenH - 170, paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(18);
                canvas.drawText(dialogLines.get(dialogIndex), 70, screenH - 130, paint);
                paint.setColor(Color.GRAY);
                paint.setTextSize(14);
                canvas.drawText("اضغط للإغلاق", screenW / 2f - 60, screenH - 75, paint);
            }

            // Minimap
            if (showMap) {
                float mapSize = 250;
                float mapX = screenW - mapSize - 20;
                float mapY = 90;
                paint.setColor(Color.argb(200, 0, 0, 0));
                canvas.drawRoundRect(mapX, mapY, mapX + mapSize, mapY + mapSize, 15, 15, paint);
                // World border
                paint.setColor(Color.argb(100, 255, 255, 255));
                canvas.drawRect(mapX + 5, mapY + 5, mapX + mapSize - 5, mapY + mapSize - 5, paint);
                // Player dot
                float mx = mapX + 5 + (playerX / worldW) * (mapSize - 10);
                float my = mapY + 5 + (playerY / worldH) * (mapSize - 10);
                paint.setColor(Color.GREEN);
                canvas.drawCircle(mx, my, 5, paint);
                // NPC dots
                paint.setColor(Color.YELLOW);
                for (NPC npc : npcs) {
                    float nx = mapX + 5 + (npc.x / worldW) * (mapSize - 10);
                    float ny = mapY + 5 + (npc.y / worldH) * (mapSize - 10);
                    canvas.drawCircle(nx, ny, 3, paint);
                }
                // Item dots
                paint.setColor(Color.rgb(255, 215, 0));
                for (Item item : items) {
                    if (item.collected) continue;
                    float ix = mapX + 5 + (item.x / worldW) * (mapSize - 10);
                    float iy = mapY + 5 + (item.y / worldH) * (mapSize - 10);
                    canvas.drawCircle(ix, iy, 2, paint);
                }
            }

            // Inventory count
            paint.setColor(Color.WHITE);
            paint.setTextSize(14);
            canvas.drawText("📦 " + inventory.size() + " items", screenW - 120, screenH - 20, paint);
        }

        // Helper for triangle drawing
        private void drawTriangle(float x1, float y1, float x2, float y2, float x3, float y3, Paint p, Canvas c) {
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(x1, y1);
            path.lineTo(x2, y2);
            path.lineTo(x3, y3);
            path.close();
            c.drawPath(path, p);
        }
    }
}
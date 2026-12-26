package com.mahmoud.gtaopenworld;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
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
        private Random random = new Random(7);
        private int screenW, screenH;
        private int worldW = 6000, worldH = 6000;
        private float camX, camY;
        private float playerX, playerY;
        private float playerSpeed = 5f;
        private float playerAngle = 0;
        private boolean onFoot = true;
        private Vehicle currentVehicle = null;
        private long lastFrame = 0;

        // Joystick
        private float joyBaseX, joyBaseY, joyKnobX, joyKnobY;
        private float joyRadius = 90;
        private boolean joyActive = false;
        private int joyPointer = -1;
        private float joyDx = 0, joyDy = 0;

        // Action buttons
        private float btnShootX, btnShootY, btnEnterX, btnEnterY, btnMapX, btnMapY;
        private float btnRadius = 45;

        // Time & Weather
        private float timeOfDay = 0.4f;
        private float timeSpeed = 0.00003f;
        private int weather = 0;
        private long lastWeatherChange = 0;
        private ArrayList<float[]> rainDrops = new ArrayList<>();

        // World
        private ArrayList<Building> buildings = new ArrayList<>();
        private ArrayList<Road> roads = new ArrayList<>();
        private ArrayList<Tree> trees = new ArrayList<>();
        private ArrayList<NPC> npcs = new ArrayList<>();
        private ArrayList<Item> items = new ArrayList<>();
        private ArrayList<Vehicle> vehicles = new ArrayList<>();
        private ArrayList<Bullet> bullets = new ArrayList<>();
        private ArrayList<Police> police = new ArrayList<>();

        // Player stats
        private int health = 100;
        private int armor = 0;
        private int money = 500;
        private int wanted = 0;
        private long lastWantedDecay = 0;
        private int weapon = 0; // 0=fist,1=pistol,2=rifle,3=shotgun
        private int ammo = 0;
        private int kills = 0;
        private int missionsDone = 0;

        // Mission
        private Mission currentMission = null;
        private long missionStartTime = 0;
        private String missionText = "ابحث عن مهمة (M على الخريطة)";
        private boolean missionActive = false;

        // UI
        private String interactionText = "";
        private long interactionTime = 0;
        private boolean showMap = false;
        private boolean showInventory = false;
        private NPC talkingTo = null;
        private ArrayList<String> dialogLines = new ArrayList<>();
        private int dialogIndex = 0;

        // Districts
        private String[] districtNames = {"وسط المدينة", "الضاحية", "المنطقة الصناعية", "الشاطئ", "الجبال"};
        private int currentDistrict = 0;

        // Classes
        private class Building {
            float x, y, w, h;
            int type; // 0=house,1=shop,2=skyscraper,3=warehouse,4=hospital,5=police
            String name;
            int color;
            Building(float x, float y, float w, float h, int type, String name, int color) {
                this.x=x; this.y=y; this.w=w; this.h=h; this.type=type; this.name=name; this.color=color;
            }
        }
        private class Road {
            float x1,y1,x2,y2; int width;
            Road(float x1,float y1,float x2,float y2,int width){this.x1=x1;this.y1=y1;this.x2=x2;this.y2=y2;this.width=width;}
        }
        private class Tree {
            float x,y,size; int type;
            Tree(float x,float y,float size,int type){this.x=x;this.y=y;this.size=size;this.type=type;}
        }
        private class NPC {
            float x,y; String name; String[] dialog; int color; boolean isPolice; boolean isGang; boolean isPedestrian;
            float vx,vy; long lastMove;
            NPC(float x,float y,String name,String[] dialog,int color,boolean police,boolean gang,boolean ped){
                this.x=x;this.y=y;this.name=name;this.dialog=dialog;this.color=color;this.isPolice=police;this.isGang=gang;this.isPedestrian=ped;
                this.vx=0;this.vy=0;this.lastMove=System.currentTimeMillis();
            }
        }
        private class Item {
            float x,y; String name; int value; boolean collected;
            Item(float x,float y,String name,int value){this.x=x;this.y=y;this.name=name;this.value=value;this.collected=false;}
        }
        private class Vehicle {
            float x,y; float angle; float speed; int type; String name; int color; boolean occupied;
            Vehicle(float x,float y,int type,String name,int color){this.x=x;this.y=y;this.type=type;this.name=name;this.color=color;this.angle=0;this.speed=0;this.occupied=false;}
        }
        private class Bullet {
            float x,y; float vx,vy; int damage; boolean active;
            Bullet(float x,float y,float vx,float vy,int damage){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.damage=damage;this.active=true;}
        }
        private class Police {
            float x,y; float angle; float speed; int state; // 0=search,1=chase
            Police(float x,float y){this.x=x;this.y=y;this.angle=0;this.speed=4;this.state=0;}
        }
        private class Mission {
            String title; String desc; float targetX,targetY; int reward; int type; // 0=go,1=kill,2=collect
            Mission(String t,String d,float tx,float ty,int r,int type){this.title=t;this.desc=d;this.targetX=tx;this.targetY=ty;this.reward=r;this.type=type;}
        }

        public GameView(Context context){super(context);}

        @Override
        protected void onSizeChanged(int w,int h,int oldw,int oldh){
            super.onSizeChanged(w,h,oldw,oldh);
            screenW=w; screenH=h;
            playerX=worldW/2f; playerY=worldH/2f;
            camX=playerX-screenW/2f; camY=playerY-screenH/2f;
            joyBaseX=130; joyBaseY=screenH-130;
            joyKnobX=joyBaseX; joyKnobY=joyBaseY;
            btnShootX=screenW-80; btnShootY=screenH-180;
            btnEnterX=screenW-80; btnEnterY=screenH-280;
            btnMapX=screenW-80; btnMapY=80;
            generateWorld();
        }

        private void generateWorld(){
            // Roads (grid)
            for(int i=0;i<worldW;i+=400){
                roads.add(new Road(i,0,i,worldH,60));
            }
            for(int i=0;i<worldH;i+=400){
                roads.add(new Road(0,i,worldW,i,60));
            }
            // Diagonal roads
            roads.add(new Road(0,0,worldW,worldH,40));
            roads.add(new Road(worldW,0,0,worldH,40));

            // Buildings
            String[] names={"منزل","متجر","ناطحة سحاب","مستودع","مستشفى","قسم شرطة","مطعم","بنك","كازينو","فندق"};
            int[] colors={Color.rgb(180,120,80),Color.rgb(100,100,180),Color.rgb(150,150,150),Color.rgb(120,100,80),Color.rgb(255,100,100),Color.rgb(50,50,150),Color.rgb(200,150,100),Color.rgb(100,150,100),Color.rgb(200,100,200),Color.rgb(150,150,200)};
            for(int i=0;i<200;i++){
                float x=random.nextFloat()*(worldW-300)+150;
                float y=random.nextFloat()*(worldH-300)+150;
                // avoid roads
                boolean onRoad=false;
                for(Road r:roads){ if(Math.abs(x-r.x1)<40 && Math.abs(y-r.y1)<40){onRoad=true;break;} }
                if(onRoad) continue;
                float w=60+random.nextInt(120);
                float h=50+random.nextInt(80);
                int type=random.nextInt(6);
                buildings.add(new Building(x,y,w,h,type,names[type],colors[type]));
            }

            // Trees
            for(int i=0;i<500;i++){
                float x=random.nextFloat()*worldW;
                float y=random.nextFloat()*worldH;
                trees.add(new Tree(x,y,15+random.nextInt(25),random.nextInt(3)));
            }

            // Vehicles
            String[] carNames={"سيدان","SUV","شاحنة","رياضة","موتوسيكل","شرطة","إسعاف"};
            int[] carColors={Color.RED,Color.BLUE,Color.GREEN,Color.YELLOW,Color.MAGENTA,Color.WHITE,Color.rgb(255,100,100)};
            for(int i=0;i<60;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                int type=random.nextInt(7);
                vehicles.add(new Vehicle(x,y,type,carNames[type],carColors[type]));
            }

            // NPCs
            String[] pedNames={"مواطن","تاجر","سائح","عامل"};
            String[][] pedDialogs={{"مرحباً!","كيف حالك؟"},{"أبيع سلع نادرة.","تعال لاحقاً."},{"هذا المكان جميل!","أنا سائح."},{"أعمل بجد.","الحياة صعبة."}};
            for(int i=0;i<80;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                int ti=random.nextInt(4);
                npcs.add(new NPC(x,y,pedNames[ti],pedDialogs[ti],Color.rgb(100+random.nextInt(100),100+random.nextInt(100),100+random.nextInt(100)),false,false,true));
            }
            // Gang members
            for(int i=0;i<30;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                npcs.add(new NPC(x,y,"عصابة",new String[]{"أنت في أرضنا!","أخرج!","سنقتلك!"},Color.rgb(150,0,0),false,true,false));
            }
            // Police
            for(int i=0;i<20;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                npcs.add(new NPC(x,y,"شرطي",new String[]{"أوقف!","أنت مطلوب!","استسلم!"},Color.rgb(0,0,150),true,false,false));
            }

            // Items
            String[] itemNames={"مال","ذخيرة","درع","صحة","مفتاح"};
            for(int i=0;i<40;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                items.add(new Item(x,y,itemNames[random.nextInt(5)],10+random.nextInt(40)));
            }

            // Rain
            for(int i=0;i<300;i++) rainDrops.add(new float[]{random.nextFloat()*screenW,random.nextFloat()*screenH,5+random.nextFloat()*15});

            // Police units
            for(int i=0;i<5;i++) police.add(new Police(random.nextFloat()*worldW,random.nextFloat()*worldH));
        }

        private void update(){
            long now=System.currentTimeMillis();
            if(lastFrame==0) lastFrame=now;
            float dt=(now-lastFrame)/16f;
            lastFrame=now;

            timeOfDay+=timeSpeed*dt;
            if(timeOfDay>1f) timeOfDay=0f;
            if(now-lastWeatherChange>45000){ weather=random.nextInt(4); lastWeatherChange=now; }

            // Movement
            if(joyActive){
                float dx=joyKnobX-joyBaseX;
                float dy=joyKnobY-joyBaseY;
                float dist=(float)Math.sqrt(dx*dx+dy*dy);
                if(dist>5){
                    joyDx=dx/dist; joyDy=dy/dist;
                    float speedMult=Math.min(dist/joyRadius,1f);
                    if(onFoot){
                        playerX+=joyDx*playerSpeed*speedMult*dt;
                        playerY+=joyDy*playerSpeed*speedMult*dt;
                        playerAngle=(float)Math.toDegrees(Math.atan2(joyDy,joyDx));
                    } else if(currentVehicle!=null){
                        currentVehicle.angle+=(joyDx*3*dt);
                        currentVehicle.speed=Math.min(currentVehicle.speed+0.5f*speedMult*dt,8f);
                        float rad=(float)Math.toRadians(currentVehicle.angle);
                        currentVehicle.x+=Math.cos(rad)*currentVehicle.speed*dt;
                        currentVehicle.y+=Math.sin(rad)*currentVehicle.speed*dt;
                        playerX=currentVehicle.x; playerY=currentVehicle.y;
                        playerAngle=currentVehicle.angle;
                    }
                }
            } else {
                joyDx=0; joyDy=0;
                if(currentVehicle!=null) currentVehicle.speed*=0.95f;
            }

            playerX=Math.max(20,Math.min(worldW-20,playerX));
            playerY=Math.max(20,Math.min(worldH-20,playerY));

            float targetCamX=playerX-screenW/2f;
            float targetCamY=playerY-screenH/2f;
            camX+=(targetCamX-camX)*0.12f*dt;
            camY+=(targetCamY-camY)*0.12f*dt;
            camX=Math.max(0,Math.min(worldW-screenW,camX));
            camY=Math.max(0,Math.min(worldH-screenH,camY));

            // Collect items
            for(Item item:items){
                if(!item.collected){
                    float d=dist(playerX,playerY,item.x,item.y);
                    if(d<35){
                        item.collected=true;
                        if(item.name.equals("مال")){ money+=item.value*10; showInteraction("+$"+item.value*10); }
                        else if(item.name.equals("ذخيرة")){ ammo+=20; showInteraction("+20 ذخيرة"); }
                        else if(item.name.equals("درع")){ armor=Math.min(100,armor+25); showInteraction("+25 درع"); }
                        else if(item.name.equals("صحة")){ health=Math.min(100,health+25); showInteraction("+25 صحة"); }
                        else if(item.name.equals("مفتاح")){ money+=50; showInteraction("مفتاح! +$50"); }
                    }
                }
            }

            // Bullets
            for(Bullet b:bullets){
                if(!b.active) continue;
                b.x+=b.vx*dt; b.y+=b.vy*dt;
                if(b.x<0||b.x>worldW||b.y<0||b.y>worldH){b.active=false;continue;}
                // Hit NPCs
                for(NPC npc:npcs){
                    if(dist(b.x,b.y,npc.x,npc.y)<20){
                        b.active=false;
                        if(npc.isGang){ kills++; money+=50; xpGain(20); showInteraction("قتل عصابة +$50"); }
                        else if(npc.isPolice){ wanted=Math.min(5,wanted+1); showInteraction("⚠️ مطلوب!"); }
                        else { money-=100; showInteraction("⚠️ مدني! -$100"); }
                        npc.x=-1000; npc.y=-1000;
                        break;
                    }
                }
                // Hit police
                for(Police p:police){
                    if(dist(b.x,b.y,p.x,p.y)<20){ b.active=false; p.x=-1000; p.y=-1000; kills++; money+=100; showInteraction("شرطي قتل +$100"); break; }
                }
            }
            // Remove inactive
            ArrayList<Bullet> activeBullets=new ArrayList<>();
            for(Bullet b:bullets) if(b.active) activeBullets.add(b);
            bullets=activeBullets;

            // NPC movement (pedestrians wander)
            for(NPC npc:npcs){
                if(npc.x<-500) continue;
                if(npc.isPedestrian){
                    if(now-npc.lastMove>2000){ npc.vx=(random.nextFloat()-0.5f)*2; npc.vy=(random.nextFloat()-0.5f)*2; npc.lastMove=now; }
                    npc.x+=npc.vx*dt; npc.y+=npc.vy*dt;
                    npc.x=Math.max(20,Math.min(worldW-20,npc.x));
                    npc.y=Math.max(20,Math.min(worldH-20,npc.y));
                }
            }

            // Police AI
            if(wanted>0){
                for(Police p:police){
                    if(p.x<-500) continue;
                    float d=dist(p.x,p.y,playerX,playerY);
                    if(d<800){
                        float dx=playerX-p.x; float dy=playerY-p.y;
                        float dd=(float)Math.sqrt(dx*dx+dy*dy);
                        p.x+=dx/dd*p.speed*dt; p.y+=dy/dd*p.speed*dt;
                        p.angle=(float)Math.toDegrees(Math.atan2(dy,dx));
                        if(d<30){
                            health-=1; if(health<=0){ health=100; money=Math.max(0,money-500); wanted=0; showInteraction("أُلقي القبض عليك! -$500"); }
                        }
                    }
                }
            }

            // Wanted decay
            if(wanted>0 && now-lastWantedDecay>10000){
                wanted--; lastWantedDecay=now;
                if(wanted==0) showInteraction("تم إلغاء الملاحقة");
            }

            // Mission check
            if(missionActive && currentMission!=null){
                float d=dist(playerX,playerY,currentMission.targetX,currentMission.targetY);
                if(d<40){
                    money+=currentMission.reward; missionsDone++; missionActive=false;
                    showInteraction("مهمة مكتملة! +$"+currentMission.reward);
                    missionText="ابحث عن مهمة جديدة";
                }
            }

            // Rain
            if(weather==1){
                for(float[] drop:rainDrops){ drop[1]+=drop[2]*dt; if(drop[1]>screenH){drop[1]=-10;drop[0]=random.nextFloat()*screenW;} }
            }

            // Dialog auto-close
            if(talkingTo!=null && now-interactionTime>5000){ talkingTo=null; dialogLines.clear(); }

            postInvalidateDelayed(16);
        }

        private void xpGain(int amt){ /* placeholder */ }

        private float dist(float x1,float y1,float x2,float y2){ float dx=x1-x2,dy=y1-y2; return (float)Math.sqrt(dx*dx+dy*dy); }

        private void showInteraction(String text){ interactionText=text; interactionTime=System.currentTimeMillis(); }

        private void talkTo(NPC npc){
            talkingTo=npc; dialogLines.clear();
            for(String line:npc.dialog) dialogLines.add(line);
            dialogIndex=0; interactionTime=System.currentTimeMillis();
        }

        private void shoot(){
            if(onFoot){
                if(weapon==0){ showInteraction("لكمة!"); return; }
                if(ammo<=0){ showInteraction("لا ذخيرة!"); return; }
                ammo--;
                float rad=(float)Math.toRadians(playerAngle);
                float vx=(float)Math.cos(rad)*15; float vy=(float)Math.sin(rad)*15;
                bullets.add(new Bullet(playerX,playerY,vx,vy,weapon==1?25:weapon==2?40:60));
                if(wanted<5) wanted=Math.min(5,wanted+1);
            }
        }

        private void enterVehicle(){
            if(onFoot){
                for(Vehicle v:vehicles){
                    if(dist(playerX,playerY,v.x,v.y)<50 && !v.occupied){
                        currentVehicle=v; v.occupied=true; onFoot=false;
                        showInteraction("ركبت "+v.name);
                        return;
                    }
                }
                showInteraction("لا توجد سيارة قريبة");
            } else {
                if(currentVehicle!=null){ currentVehicle.occupied=false; currentVehicle=null; onFoot=true; showInteraction("نزلت"); }
            }
        }

        private void startMission(){
            float tx=random.nextFloat()*(worldW-200)+100;
            float ty=random.nextFloat()*(worldH-200)+100;
            String[] titles={"توصيل","قتل","جمع","هروب"};
            int type=random.nextInt(4);
            int reward=200+random.nextInt(800);
            currentMission=new Mission(titles[type]+" مهمة",titles[type],tx,ty,reward,type);
            missionActive=true;
            missionText=currentMission.title+" — اذهب إلى العلامة";
            showInteraction("مهمة جديدة: "+currentMission.title);
        }

        private void drawTriangle(Canvas c,float x1,float y1,float x2,float y2,float x3,float y3,Paint p){
            Path path=new Path(); path.moveTo(x1,y1); path.lineTo(x2,y2); path.lineTo(x3,y3); path.close(); c.drawPath(path,p);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event){
            int action=event.getActionMasked();
            int pointerIndex=event.getActionIndex();
            int pointerId=event.getPointerId(pointerIndex);

            if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){
                float x=event.getX(pointerIndex); float y=event.getY(pointerIndex);

                // Joystick
                if(dist(x,y,joyBaseX,joyBaseY)<joyRadius*2){
                    joyActive=true; joyPointer=pointerId;
                    joyKnobX=Math.max(joyBaseX-joyRadius,Math.min(joyBaseX+joyRadius,x));
                    joyKnobY=Math.max(joyBaseY-joyRadius,Math.min(joyBaseY+joyRadius,y));
                    return true;
                }
                // Shoot button
                if(dist(x,y,btnShootX,btnShootY)<btnRadius){ shoot(); return true; }
                // Enter vehicle
                if(dist(x,y,btnEnterX,btnEnterY)<btnRadius){ enterVehicle(); return true; }
                // Map
                if(dist(x,y,btnMapX,btnMapY)<btnRadius){ showMap=!showMap; return true; }
                // NPC talk
                for(NPC npc:npcs){
                    if(npc.x<-500) continue;
                    float sx=npc.x-camX; float sy=npc.y-camY;
                    if(dist(x,y,sx,sy)<40){ talkTo(npc); return true; }
                }
                // Inventory toggle (bottom left)
                if(x<100 && y>screenH-100){ showInventory=!showInventory; return true; }
            }

            if(action==MotionEvent.ACTION_MOVE){
                if(joyActive){
                    for(int i=0;i<event.getPointerCount();i++){
                        if(event.getPointerId(i)==joyPointer){
                            float x=event.getX(i); float y=event.getY(i);
                            float dx=x-joyBaseX; float dy=y-joyBaseY;
                            float d=(float)Math.sqrt(dx*dx+dy*dy);
                            if(d>joyRadius){ dx=dx/d*joyRadius; dy=dy/d*joyRadius; }
                            joyKnobX=joyBaseX+dx; joyKnobY=joyBaseY+dy;
                        }
                    }
                }
            }

            if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){
                if(pointerId==joyPointer){ joyActive=false; joyPointer=-1; joyKnobX=joyBaseX; joyKnobY=joyBaseY; }
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            update();

            // Sky
            int skyColor;
            if(timeOfDay<0.2f) skyColor=Color.rgb(5,5,25);
            else if(timeOfDay<0.3f) skyColor=Color.rgb(255,100,40);
            else if(timeOfDay<0.7f) skyColor=Color.rgb(100,180,230);
            else if(timeOfDay<0.8f) skyColor=Color.rgb(255,80,30);
            else skyColor=Color.rgb(15,15,40);
            canvas.drawColor(skyColor);

            // Ground
            paint.setColor(Color.rgb(40,120,40));
            canvas.drawRect(0,0,screenW,screenH,paint);

            // Roads
            paint.setColor(Color.rgb(60,60,60));
            for(Road r:roads){
                float x1=r.x1-camX, y1=r.y1-camY, x2=r.x2-camX, y2=r.y2-camY;
                paint.setStrokeWidth(r.width);
                canvas.drawLine(x1,y1,x2,y2,paint);
            }
            // Road markings
            paint.setColor(Color.YELLOW);
            paint.setStrokeWidth(2);
            for(Road r:roads){
                float x1=r.x1-camX, y1=r.y1-camY, x2=r.x2-camX, y2=r.y2-camY;
                canvas.drawLine(x1,y1,x2,y2,paint);
            }

            // Buildings
            for(Building b:buildings){
                float sx=b.x-camX, sy=b.y-camY;
                if(sx<-100||sx>screenW+100||sy<-100||sy>screenH+100) continue;
                paint.setColor(b.color);
                canvas.drawRect(sx,sy,sx+b.w,sy+b.h,paint);
                // Windows
                paint.setColor(Color.argb(150,255,255,150));
                for(float wx=sx+8;wx<sx+b.w-8;wx+=18){
                    for(float wy=sy+8;wy<sy+b.h-8;wy+=18){
                        canvas.drawRect(wx,wy,wx+10,wy+10,paint);
                    }
                }
                // Roof
                paint.setColor(Color.rgb(80,40,20));
                drawTriangle(canvas,sx-5,sy,sx+b.w/2,sy-20,sx+b.w+5,sy,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(11);
                canvas.drawText(b.name,sx+3,sy-25,paint);
            }

            // Trees
            for(Tree t:trees){
                float sx=t.x-camX, sy=t.y-camY;
                if(sx<-30||sx>screenW+30||sy<-30||sy>screenH+30) continue;
                if(t.type==0){ paint.setColor(Color.rgb(34,100,34)); canvas.drawCircle(sx,sy,t.size,paint); paint.setColor(Color.rgb(101,67,33)); canvas.drawRect(sx-3,sy,sx+3,sy+t.size*0.7f,paint); }
                else if(t.type==1){ paint.setColor(Color.rgb(0,120,0)); drawTriangle(canvas,sx,sy-t.size,sx-t.size*0.5f,sy+t.size*0.4f,sx+t.size*0.5f,sy+t.size*0.4f,paint); paint.setColor(Color.rgb(101,67,33)); canvas.drawRect(sx-2,sy+t.size*0.4f,sx+2,sy+t.size,paint); }
                else { paint.setColor(Color.rgb(0,150,0)); canvas.drawCircle(sx,sy,t.size*0.6f,paint); paint.setColor(Color.rgb(139,90,43)); canvas.drawRect(sx-2,sy,sx+2,sy+t.size,paint); }
            }

            // Items
            for(Item item:items){
                if(item.collected) continue;
                float sx=item.x-camX, sy=item.y-camY;
                if(sx<-20||sx>screenW+20||sy<-20||sy>screenH+20) continue;
                paint.setColor(Color.rgb(255,215,0));
                canvas.drawCircle(sx,sy,10,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(9);
                canvas.drawText(item.name,sx-12,sy-14,paint);
            }

            // Vehicles
            for(Vehicle v:vehicles){
                if(v.occupied) continue;
                float sx=v.x-camX, sy=v.y-camY;
                if(sx<-40||sx>screenW+40||sy<-40||sy>screenH+40) continue;
                paint.setColor(v.color);
                canvas.save();
                canvas.translate(sx,sy);
                canvas.rotate(v.angle);
                canvas.drawRect(-20,-12,20,12,paint);
                paint.setColor(Color.argb(150,100,150,255));
                canvas.drawRect(-12,-8,12,8,paint);
                canvas.restore();
            }

            // NPCs
            for(NPC npc:npcs){
                if(npc.x<-500) continue;
                float sx=npc.x-camX, sy=npc.y-camY;
                if(sx<-30||sx>screenW+30||sy<-30||sy>screenH+30) continue;
                paint.setColor(npc.color);
                canvas.drawCircle(sx,sy,14,paint);
                paint.setColor(Color.rgb(255,220,180));
                canvas.drawCircle(sx,sy-3,8,paint);
                paint.setColor(Color.BLACK);
                canvas.drawCircle(sx-2,sy-4,2,paint);
                canvas.drawCircle(sx+2,sy-4,2,paint);
                if(npc.isPolice){ paint.setColor(Color.WHITE); paint.setTextSize(9); canvas.drawText("P",sx-3,sy+3,paint); }
                if(npc.isGang){ paint.setColor(Color.RED); paint.setTextSize(9); canvas.drawText("G",sx-3,sy+3,paint); }
            }

            // Police units
            for(Police p:police){
                if(p.x<-500) continue;
                float sx=p.x-camX, sy=p.y-camY;
                if(sx<-30||sx>screenW+30||sy<-30||sy>screenH+30) continue;
                paint.setColor(Color.rgb(0,0,180));
                canvas.drawCircle(sx,sy,16,paint);
                paint.setColor(Color.WHITE);
                canvas.drawCircle(sx,sy-4,8,paint);
                paint.setColor(Color.RED);
                canvas.drawCircle(sx-3,sy-5,2,paint);
                canvas.drawCircle(sx+3,sy-5,2,paint);
                paint.setColor(Color.YELLOW);
                paint.setTextSize(9);
                canvas.drawText("POLICE",sx-20,sy-22,paint);
            }

            // Bullets
            paint.setColor(Color.YELLOW);
            for(Bullet b:bullets){
                if(!b.active) continue;
                float sx=b.x-camX, sy=b.y-camY;
                canvas.drawCircle(sx,sy,4,paint);
            }

            // Mission marker
            if(missionActive && currentMission!=null){
                float mx=currentMission.targetX-camX, my=currentMission.targetY-camY;
                paint.setColor(Color.rgb(255,215,0));
                paint.setStrokeWidth(3);
                canvas.drawCircle(mx,my,25,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(14);
                canvas.drawText("M",mx-5,my+5,paint);
            }

            // Player
            float px=playerX-camX, py=playerY-camY;
            if(onFoot){
                paint.setColor(Color.rgb(50,50,200));
                canvas.drawCircle(px,py,16,paint);
                paint.setColor(Color.rgb(255,220,180));
                canvas.drawCircle(px,py-4,10,paint);
                paint.setColor(Color.BLACK);
                canvas.drawCircle(px-3,py-6,2,paint);
                canvas.drawCircle(px+3,py-6,2,paint);
                float rad=(float)Math.toRadians(playerAngle);
                paint.setColor(Color.WHITE);
                paint.setStrokeWidth(3);
                canvas.drawLine(px,py,px+(float)Math.cos(rad)*25,py+(float)Math.sin(rad)*25,paint);
            } else if(currentVehicle!=null){
                paint.setColor(currentVehicle.color);
                canvas.save();
                canvas.translate(px,py);
                canvas.rotate(currentVehicle.angle);
                canvas.drawRect(-25,-15,25,15,paint);
                paint.setColor(Color.argb(150,100,150,255));
                canvas.drawRect(-15,-10,15,10,paint);
                canvas.restore();
                // Player in car
                paint.setColor(Color.rgb(255,220,180));
                canvas.drawCircle(px,py-2,8,paint);
            }

            // Weather
            if(weather==1){
                paint.setColor(Color.argb(120,200,200,255));
                paint.setStrokeWidth(2);
                for(float[] drop:rainDrops) canvas.drawLine(drop[0],drop[1],drop[0]+2,drop[1]+15,paint);
            } else if(weather==2){
                paint.setColor(Color.argb(80,200,200,200));
                canvas.drawRect(0,0,screenW,screenH,paint);
            } else if(weather==3){
                paint.setColor(Color.argb(40,255,255,200));
                canvas.drawRect(0,0,screenW,screenH,paint);
            }

            // Night overlay
            if(timeOfDay<0.25f||timeOfDay>0.75f){
                float darkness=0.5f;
                if(timeOfDay>0.75f) darkness=(timeOfDay-0.75f)*2f;
                else if(timeOfDay<0.25f) darkness=(0.25f-timeOfDay)*2f;
                darkness=Math.min(0.75f,darkness);
                paint.setColor(Color.argb((int)(darkness*220),0,0,20));
                canvas.drawRect(0,0,screenW,screenH,paint);
            }

            // HUD Top
            paint.setColor(Color.argb(180,0,0,0));
            canvas.drawRect(0,0,screenW,80,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(22);
            canvas.drawText("❤ "+health,15,35,paint);
            canvas.drawText("🛡 "+armor,110,35,paint);
            canvas.drawText("💰 $"+money,210,35,paint);
            canvas.drawText("⭐ "+wanted+"★",360,35,paint);
            canvas.drawText("🔫 "+(weapon==0?"قبضة":weapon==1?"مسدس":weapon==2?"بندقية":"شوزن"),500,35,paint);
            canvas.drawText("📦 "+ammo,680,35,paint);
            String timeStr;
            if(timeOfDay<0.25f) timeStr="🌙 ليل";
            else if(timeOfDay<0.5f) timeStr="🌅 صباح";
            else if(timeOfDay<0.75f) timeStr="☀️ ظهر";
            else timeStr="🌆 مساء";
            canvas.drawText(timeStr,screenW-120,35,paint);
            paint.setTextSize(14);
            canvas.drawText("Kills:"+kills+" Missions:"+missionsDone,15,65,paint);

            // Mission bar
            paint.setColor(Color.argb(180,0,0,0));
            canvas.drawRect(0,80,screenW,110,paint);
            paint.setColor(Color.YELLOW);
            paint.setTextSize(16);
            canvas.drawText("📋 "+missionText,15,100,paint);

            // Joystick
            paint.setColor(Color.argb(80,255,255,255));
            canvas.drawCircle(joyBaseX,joyBaseY,joyRadius,paint);
            paint.setColor(Color.argb(160,255,255,255));
            canvas.drawCircle(joyKnobX,joyKnobY,35,paint);

            // Buttons
            // Shoot
            paint.setColor(Color.argb(150,200,50,50));
            canvas.drawCircle(btnShootX,btnShootY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(24);
            canvas.drawText("🔫",btnShootX-12,btnShootY+8,paint);
            // Enter vehicle
            paint.setColor(Color.argb(150,50,150,50));
            canvas.drawCircle(btnEnterX,btnEnterY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(20);
            canvas.drawText(onFoot?"🚗":"🚶",btnEnterX-12,btnEnterY+8,paint);
            // Map
            paint.setColor(Color.argb(150,50,50,150));
            canvas.drawCircle(btnMapX,btnMapY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(24);
            canvas.drawText("🗺",btnMapX-12,btnMapY+8,paint);

            // Interaction text
            if(interactionText.length()>0 && System.currentTimeMillis()-interactionTime<3000){
                paint.setColor(Color.argb(200,0,0,0));
                canvas.drawRoundRect(screenW/2f-220,screenH-130,screenW/2f+220,screenH-90,15,15,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(18);
                canvas.drawText(interactionText,screenW/2f-200,screenH-105,paint);
            }

            // Dialog
            if(talkingTo!=null && dialogIndex<dialogLines.size()){
                paint.setColor(Color.argb(230,0,0,0));
                canvas.drawRoundRect(40,screenH-220,screenW-40,screenH-60,20,20,paint);
                paint.setColor(talkingTo.color);
                paint.setTextSize(20);
                canvas.drawText(talkingTo.name+":",60,screenH-190,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(16);
                canvas.drawText(dialogLines.get(dialogIndex),60,screenH-150,paint);
                paint.setColor(Color.GRAY);
                paint.setTextSize(13);
                canvas.drawText("اضغط للإغلاق",screenW/2f-60,screenH-75,paint);
            }

            // Minimap
            if(showMap){
                float mapSize=280;
                float mapX=screenW-mapSize-20; float mapY=100;
                paint.setColor(Color.argb(220,0,0,0));
                canvas.drawRoundRect(mapX,mapY,mapX+mapSize,mapY+mapSize,15,15,paint);
                paint.setColor(Color.argb(100,255,255,255));
                canvas.drawRect(mapX+5,mapY+5,mapX+mapSize-5,mapY+mapSize-5,paint);
                // Player
                float mx=mapX+5+(playerX/worldW)*(mapSize-10);
                float my=mapY+5+(playerY/worldH)*(mapSize-10);
                paint.setColor(Color.GREEN);
                canvas.drawCircle(mx,my,6,paint);
                // NPCs
                paint.setColor(Color.YELLOW);
                for(NPC npc:npcs){ if(npc.x<-500) continue; float nx=mapX+5+(npc.x/worldW)*(mapSize-10); float ny=mapY+5+(npc.y/worldH)*(mapSize-10); canvas.drawCircle(nx,ny,2,paint); }
                // Police
                paint.setColor(Color.BLUE);
                for(Police p:police){ if(p.x<-500) continue; float px2=mapX+5+(p.x/worldW)*(mapSize-10); float py2=mapY+5+(p.y/worldH)*(mapSize-10); canvas.drawCircle(px2,py2,3,paint); }
                // Mission
                if(missionActive && currentMission!=null){
                    float mmx=mapX+5+(currentMission.targetX/worldW)*(mapSize-10);
                    float mmy=mapY+5+(currentMission.targetY/worldH)*(mapSize-10);
                    paint.setColor(Color.rgb(255,215,0));
                    canvas.drawCircle(mmx,mmy,5,paint);
                }
                // Legend
                paint.setColor(Color.WHITE);
                paint.setTextSize(11);
                canvas.drawText("🟢 أنت  🟡 NPCs  🔵 شرطة  🟡 M",mapX+10,mapY+mapSize+18,paint);
            }

            // Inventory panel
            if(showInventory){
                paint.setColor(Color.argb(220,0,0,0));
                canvas.drawRoundRect(20,screenH/2-150,300,screenH/2+150,15,15,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(18);
                canvas.drawText("📦 المخزون",40,screenH/2-120,paint);
                paint.setTextSize(14);
                canvas.drawText("💰 $"+money,40,screenH/2-90,paint);
                canvas.drawText("🔫 سلاح: "+(weapon==0?"قبضة":weapon==1?"مسدس":weapon==2?"بندقية":"شوزن"),40,screenH/2-65,paint);
                canvas.drawText("📦 ذخيرة: "+ammo,40,screenH/2-40,paint);
                canvas.drawText("🛡 درع: "+armor,40,screenH/2-15,paint);
                canvas.drawText("❤ صحة: "+health,40,screenH/2+10,paint);
                canvas.drawText("⭐ مطلوب: "+wanted,40,screenH/2+35,paint);
                canvas.drawText("🎯 مهام: "+missionsDone,40,screenH/2+60,paint);
                canvas.drawText("💀 قتل: "+kills,40,screenH/2+85,paint);
                paint.setColor(Color.GRAY);
                canvas.drawText("اضغط I للإغلاق",40,screenH/2+120,paint);
            }

            // Bottom hint
            paint.setColor(Color.argb(120,0,0,0));
            canvas.drawRect(0,screenH-30,screenW,screenH,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(12);
            canvas.drawText("Joystick: حركة | 🔫: إطلاق | 🚗: ركوب/نزول | 🗺: خريطة | I: مخزون | اضغط NPC للتحدث",10,screenH-10,paint);
        }
    }
}
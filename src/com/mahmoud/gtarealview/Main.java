package com.mahmoud.gtarealview;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.Random;

public class Main extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(new GameView(this));
    }

    public static class GameView extends View {
        private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Random random = new Random(2024);
        private int screenW, screenH;
        private int worldW = 10000, worldH = 10000;
        private float camX, camY;
        private float playerX, playerY;
        private float playerSpeed = 7f;
        private float playerAngle = 0;
        private boolean onFoot = true;
        private Vehicle currentVehicle = null;
        private long lastFrame = 0;

        // Camera perspective: 0=third person, 1=first person
        private int cameraMode = 0;

        // Joystick (bottom left)
        private float joyBaseX, joyBaseY, joyKnobX, joyKnobY;
        private float joyRadius = 100;
        private boolean joyActive = false;
        private int joyPointer = -1;

        // Action buttons (right side)
        private float btnShootX, btnShootY;
        private float btnEnterX, btnEnterY;
        private float btnMapX, btnMapY;
        private float btnWeaponX, btnWeaponY;
        private float btnCamX, btnCamY;
        private float btnRadius = 50;

        // Time & Weather
        private float timeOfDay = 0.4f;
        private float timeSpeed = 0.000015f;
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
        private int money = 2000;
        private int wanted = 0;
        private long lastWantedDecay = 0;
        private int weapon = 1;
        private int ammo = 100;
        private int kills = 0;
        private int missionsDone = 0;

        // Mission
        private boolean missionActive = false;
        private String missionText = "ابحث عن مهمة (M)";
        private float missionTargetX, missionTargetY;
        private int missionReward = 0;

        // UI
        private String interactionText = "";
        private long interactionTime = 0;
        private boolean showMap = false;
        private boolean showInventory = false;
        private NPC talkingTo = null;
        private ArrayList<String> dialogLines = new ArrayList<>();
        private int dialogIndex = 0;

        // Classes
        private class Building {
            float x, y, w, h; int type; String name; int color;
            Building(float x, float y, float w, float h, int type, String name, int color) {
                this.x=x; this.y=y; this.w=w; this.h=h; this.type=type; this.name=name; this.color=color;
            }
        }
        private class Road {
            float x1,y1,x2,y2; int width; boolean highway;
            Road(float x1,float y1,float x2,float y2,int width,boolean hw){this.x1=x1;this.y1=y1;this.x2=x2;this.y2=y2;this.width=width;this.highway=hw;}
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
            float x,y; float angle; float speed; int type; String name; int color; boolean occupied; float maxSpeed;
            Vehicle(float x,float y,int type,String name,int color,float maxSpeed){this.x=x;this.y=y;this.type=type;this.name=name;this.color=color;this.angle=0;this.speed=0;this.occupied=false;this.maxSpeed=maxSpeed;}
        }
        private class Bullet {
            float x,y; float vx,vy; int damage; boolean active;
            Bullet(float x,float y,float vx,float vy,int damage){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.damage=damage;this.active=true;}
        }
        private class Police {
            float x,y; float angle; float speed;
            Police(float x,float y){this.x=x;this.y=y;this.angle=0;this.speed=6;}
        }

        public GameView(Context context){super(context);}

        @Override
        protected void onSizeChanged(int w,int h,int oldw,int oldh){
            super.onSizeChanged(w,h,oldw,oldh);
            screenW=w; screenH=h;
            playerX=worldW/2f; playerY=worldH/2f;
            camX=playerX-screenW/2f; camY=playerY-screenH/2f;
            joyBaseX=150; joyBaseY=screenH-150;
            joyKnobX=joyBaseX; joyKnobY=joyBaseY;
            btnShootX=screenW-100; btnShootY=screenH-150;
            btnEnterX=screenW-100; btnEnterY=screenH-270;
            btnMapX=screenW-100; btnMapY=100;
            btnWeaponX=screenW-220; btnWeaponY=screenH-150;
            btnCamX=screenW-220; btnCamY=screenH-270;
            generateWorld();
        }

        private void generateWorld(){
            // Roads
            for(int i=0;i<worldW;i+=800){
                roads.add(new Road(i,0,i,worldH,90,true));
            }
            for(int i=0;i<worldH;i+=800){
                roads.add(new Road(0,i,worldW,i,90,true));
            }
            for(int i=400;i<worldW;i+=800){
                roads.add(new Road(i,0,i,worldH,45,false));
            }
            for(int i=400;i<worldH;i+=800){
                roads.add(new Road(0,i,worldW,i,45,false));
            }
            roads.add(new Road(0,0,worldW,worldH,70,true));
            roads.add(new Road(worldW,0,0,worldH,70,true));

            // Buildings
            String[] names={"منزل","متجر","ناطحة سحاب","مستودع","مستشفى","قسم شرطة","مطعم","بنك","كازينو","فندق","مصنع","مدرسة"," church","مكتبة"};
            int[] colors={Color.rgb(180,120,80),Color.rgb(100,100,180),Color.rgb(150,150,150),Color.rgb(120,100,80),Color.rgb(255,100,100),Color.rgb(50,50,150),Color.rgb(200,150,100),Color.rgb(100,150,100),Color.rgb(200,100,200),Color.rgb(150,150,200),Color.rgb(120,120,120),Color.rgb(200,200,100),Color.rgb(200,180,150),Color.rgb(150,180,200)};
            for(int i=0;i<400;i++){
                float x=random.nextFloat()*(worldW-500)+250;
                float y=random.nextFloat()*(worldH-500)+250;
                boolean onRoad=false;
                for(Road r:roads){ if(Math.abs(x-r.x1)<60 && Math.abs(y-r.y1)<60){onRoad=true;break;} }
                if(onRoad) continue;
                float w=90+random.nextInt(180);
                float h=70+random.nextInt(120);
                int type=random.nextInt(14);
                buildings.add(new Building(x,y,w,h,type,names[type],colors[type]));
            }

            // Trees
            for(int i=0;i<1000;i++){
                float x=random.nextFloat()*worldW;
                float y=random.nextFloat()*worldH;
                trees.add(new Tree(x,y,15+random.nextInt(35),random.nextInt(3)));
            }

            // Vehicles
            String[] carNames={"سيدان","SUV","شاحنة","رياضة","موتوسيكل","شرطة","إسعاف","تاكسي","حافلة","لوري","Ferrari","Lambo"};
            int[] carColors={Color.RED,Color.BLUE,Color.GREEN,Color.YELLOW,Color.MAGENTA,Color.WHITE,Color.rgb(255,100,100),Color.rgb(255,200,0),Color.rgb(100,100,100),Color.rgb(80,80,80),Color.rgb(200,0,0),Color.rgb(255,200,0)};
            float[] maxSpeeds={8f,7f,6f,12f,9f,8f,7f,8f,6f,5f,14f,13f};
            for(int i=0;i<120;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                int type=random.nextInt(12);
                vehicles.add(new Vehicle(x,y,type,carNames[type],carColors[type],maxSpeeds[type]));
            }

            // NPCs
            String[] pedNames={"مواطن","تاجر","سائح","عامل","ممرضة","شرطي","متسوق","سائق"};
            String[][] pedDialogs={{"مرحباً!","كيف حالك؟"},{"أبيع سلع نادرة.","تعال لاحقاً."},{"هذا المكان جميل!","أنا سائح."},{"أعمل بجد.","الحياة صعبة."},{"أنا ممرضة.","الصحة مهمة."},{"أوقف!","أنت مطلوب!"},{"أتسوق.","أريد شراء."},{"أنا سائق.","أوصل الركاب."}};
            for(int i=0;i<200;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                int ti=random.nextInt(8);
                boolean isPolice = ti==5;
                npcs.add(new NPC(x,y,pedNames[ti],pedDialogs[ti],Color.rgb(100+random.nextInt(100),100+random.nextInt(100),100+random.nextInt(100)),isPolice,false,true));
            }
            for(int i=0;i<60;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                npcs.add(new NPC(x,y,"عصابة",new String[]{"أنت في أرضنا!","أخرج!","سنقتلك!"},Color.rgb(150,0,0),false,true,false));
            }

            // Items
            String[] itemNames={"مال","ذخيرة","درع","صحة","مفتاح","سلاح","ستيرويد"};
            for(int i=0;i<80;i++){
                float x=random.nextFloat()*(worldW-100)+50;
                float y=random.nextFloat()*(worldH-100)+50;
                items.add(new Item(x,y,itemNames[random.nextInt(7)],10+random.nextInt(40)));
            }

            // Rain
            for(int i=0;i<500;i++) rainDrops.add(new float[]{random.nextFloat()*screenW,random.nextFloat()*screenH,5+random.nextFloat()*15});

            // Police units
            for(int i=0;i<15;i++) police.add(new Police(random.nextFloat()*worldW,random.nextFloat()*worldH));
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
                    float nx=dx/dist, ny=dy/dist;
                    float speedMult=Math.min(dist/joyRadius,1f);
                    if(onFoot){
                        playerX+=nx*playerSpeed*speedMult*dt;
                        playerY+=ny*playerSpeed*speedMult*dt;
                        playerAngle=(float)Math.toDegrees(Math.atan2(ny,nx));
                    } else if(currentVehicle!=null){
                        currentVehicle.angle+=(nx*5*dt);
                        currentVehicle.speed=Math.min(currentVehicle.speed+1f*speedMult*dt,currentVehicle.maxSpeed);
                        float rad=(float)Math.toRadians(currentVehicle.angle);
                        currentVehicle.x+=Math.cos(rad)*currentVehicle.speed*dt;
                        currentVehicle.y+=Math.sin(rad)*currentVehicle.speed*dt;
                        playerX=currentVehicle.x; playerY=currentVehicle.y;
                        playerAngle=currentVehicle.angle;
                    }
                }
            } else {
                if(currentVehicle!=null) currentVehicle.speed*=0.90f;
            }

            playerX=Math.max(20,Math.min(worldW-20,playerX));
            playerY=Math.max(20,Math.min(worldH-20,playerY));

            // Camera
            float targetCamX, targetCamY;
            if(cameraMode==0){ // third person
                targetCamX=playerX-screenW/2f;
                targetCamY=playerY-screenH/2f;
            } else { // first person
                targetCamX=playerX-screenW/2f;
                targetCamY=playerY-screenH/2f;
            }
            camX+=(targetCamX-camX)*0.2f*dt;
            camY+=(targetCamY-camY)*0.2f*dt;
            camX=Math.max(0,Math.min(worldW-screenW,camX));
            camY=Math.max(0,Math.min(worldH-screenH,camY));

            // Collect items
            for(Item item:items){
                if(!item.collected){
                    float d=dist(playerX,playerY,item.x,item.y);
                    if(d<45){
                        item.collected=true;
                        if(item.name.equals("مال")){ money+=item.value*10; showInteraction("+$"+item.value*10); }
                        else if(item.name.equals("ذخيرة")){ ammo+=40; showInteraction("+40 ذخيرة"); }
                        else if(item.name.equals("درع")){ armor=Math.min(100,armor+35); showInteraction("+35 درع"); }
                        else if(item.name.equals("صحة")){ health=Math.min(100,health+35); showInteraction("+35 صحة"); }
                        else if(item.name.equals("مفتاح")){ money+=150; showInteraction("مفتاح! +$150"); }
                        else if(item.name.equals("سلاح")){ weapon=Math.min(3,weapon+1); showInteraction("سلاح جديد!"); }
                        else if(item.name.equals("ستيرويد")){ health=100; armor=100; showInteraction("ستيرويد! صحة+درع full"); }
                    }
                }
            }

            // Bullets
            for(Bullet b:bullets){
                if(!b.active) continue;
                b.x+=b.vx*dt; b.y+=b.vy*dt;
                if(b.x<0||b.x>worldW||b.y<0||b.y>worldH){b.active=false;continue;}
                for(NPC npc:npcs){
                    if(npc.x<-500) continue;
                    if(dist(b.x,b.y,npc.x,npc.y)<22){
                        b.active=false;
                        if(npc.isGang){ kills++; money+=100; showInteraction("قتل عصابة +$100"); }
                        else if(npc.isPolice){ wanted=Math.min(5,wanted+1); showInteraction("⚠️ مطلوب!"); }
                        else { money=Math.max(0,money-200); showInteraction("⚠️ مدني! -$200"); }
                        npc.x=-1000; npc.y=-1000;
                        break;
                    }
                }
                for(Police p:police){
                    if(p.x<-500) continue;
                    if(dist(b.x,b.y,p.x,p.y)<22){ b.active=false; p.x=-1000; p.y=-1000; kills++; money+=200; showInteraction("شرطي قتل +$200"); break; }
                }
            }
            ArrayList<Bullet> activeBullets=new ArrayList<>();
            for(Bullet b:bullets) if(b.active) activeBullets.add(b);
            bullets=activeBullets;

            // NPC movement
            for(NPC npc:npcs){
                if(npc.x<-500) continue;
                if(npc.isPedestrian){
                    if(now-npc.lastMove>1200){ npc.vx=(random.nextFloat()-0.5f)*4; npc.vy=(random.nextFloat()-0.5f)*4; npc.lastMove=now; }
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
                    if(d<1500){
                        float dx=playerX-p.x; float dy=playerY-p.y;
                        float dd=(float)Math.sqrt(dx*dx+dy*dy);
                        p.x+=dx/dd*p.speed*dt; p.y+=dy/dd*p.speed*dt;
                        p.angle=(float)Math.toDegrees(Math.atan2(dy,dx));
                        if(d<40){
                            if(armor>0){ armor-=2; } else { health-=3; }
                            if(health<=0){ health=100; armor=0; money=Math.max(0,money-2000); wanted=0; showInteraction("أُلقي القبض عليك! -$2000"); }
                        }
                    }
                }
            }

            // Wanted decay
            if(wanted>0 && now-lastWantedDecay>7000){
                wanted--; lastWantedDecay=now;
                if(wanted==0) showInteraction("تم إلغاء الملاحقة");
            }

            // Mission check
            if(missionActive){
                float d=dist(playerX,playerY,missionTargetX,missionTargetY);
                if(d<60){
                    money+=missionReward; missionsDone++; missionActive=false;
                    showInteraction("مهمة مكتملة! +$"+missionReward);
                    missionText="ابحث عن مهمة جديدة";
                }
            }

            // Rain
            if(weather==1){
                for(float[] drop:rainDrops){ drop[1]+=drop[2]*dt; if(drop[1]>screenH){drop[1]=-10;drop[0]=random.nextFloat()*screenW;} }
            }

            // Dialog auto-close
            if(talkingTo!=null && now-interactionTime>6000){ talkingTo=null; dialogLines.clear(); }

            postInvalidateDelayed(16);
        }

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
                float speed=weapon==1?20f:weapon==2?25f:18f;
                float vx=(float)Math.cos(rad)*speed; float vy=(float)Math.sin(rad)*speed;
                int dmg=weapon==1?30:weapon==2?50:70;
                bullets.add(new Bullet(playerX,playerY,vx,vy,dmg));
                if(wanted<5) wanted=Math.min(5,wanted+1);
            }
        }

        private void enterVehicle(){
            if(onFoot){
                for(Vehicle v:vehicles){
                    if(dist(playerX,playerY,v.x,v.y)<70 && !v.occupied){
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

        private void changeWeapon(){
            weapon=(weapon+1)%4;
            String[] names={"قبضة","مسدس","بندقية","شوزن"};
            showInteraction("سلاح: "+names[weapon]);
        }

        private void toggleCamera(){
            cameraMode=(cameraMode+1)%2;
            showInteraction(cameraMode==0?"منظور ثالث":"منظور أول");
        }

        private void startMission(){
            missionTargetX=random.nextFloat()*(worldW-200)+100;
            missionTargetY=random.nextFloat()*(worldH-200)+100;
            String[] titles={"توصيل","قتل","جمع","هروب","سرقة","ملاحقة"};
            int type=random.nextInt(6);
            missionReward=500+random.nextInt(1500);
            missionActive=true;
            missionText=titles[type]+" — اذهب إلى العلامة (M)";
            showInteraction("مهمة جديدة: "+titles[type]);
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

                if(dist(x,y,joyBaseX,joyBaseY)<joyRadius*1.5f){
                    joyActive=true; joyPointer=pointerId;
                    joyKnobX=Math.max(joyBaseX-joyRadius,Math.min(joyBaseX+joyRadius,x));
                    joyKnobY=Math.max(joyBaseY-joyRadius,Math.min(joyBaseY+joyRadius,y));
                    return true;
                }
                if(dist(x,y,btnShootX,btnShootY)<btnRadius){ shoot(); return true; }
                if(dist(x,y,btnEnterX,btnEnterY)<btnRadius){ enterVehicle(); return true; }
                if(dist(x,y,btnMapX,btnMapY)<btnRadius){ showMap=!showMap; return true; }
                if(dist(x,y,btnWeaponX,btnWeaponY)<btnRadius){ changeWeapon(); return true; }
                if(dist(x,y,btnCamX,btnCamY)<btnRadius){ toggleCamera(); return true; }
                for(NPC npc:npcs){
                    if(npc.x<-500) continue;
                    float sx=npc.x-camX; float sy=npc.y-camY;
                    if(dist(x,y,sx,sy)<40){ talkTo(npc); return true; }
                }
                if(x<80 && y<80){ showInventory=!showInventory; return true; }
                if(x>screenW/2-60 && x<screenW/2+60 && y<60){ startMission(); return true; }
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
            for(Road r:roads){
                float x1=r.x1-camX, y1=r.y1-camY, x2=r.x2-camX, y2=r.y2-camY;
                paint.setColor(r.highway?Color.rgb(50,50,50):Color.rgb(70,70,70));
                paint.setStrokeWidth(r.width);
                canvas.drawLine(x1,y1,x2,y2,paint);
                paint.setColor(r.highway?Color.YELLOW:Color.WHITE);
                paint.setStrokeWidth(2);
                canvas.drawLine(x1,y1,x2,y2,paint);
            }

            // Buildings
            for(Building b:buildings){
                float sx=b.x-camX, sy=b.y-camY;
                if(sx<-150||sx>screenW+150||sy<-150||sy>screenH+150) continue;
                paint.setColor(b.color);
                canvas.drawRect(sx,sy,sx+b.w,sy+b.h,paint);
                paint.setColor(Color.argb(150,255,255,150));
                for(float wx=sx+10;wx<sx+b.w-10;wx+=20){
                    for(float wy=sy+10;wy<sy+b.h-10;wy+=20){
                        canvas.drawRect(wx,wy,wx+12,wy+12,paint);
                    }
                }
                paint.setColor(Color.rgb(80,40,20));
                drawTriangle(canvas,sx-5,sy,sx+b.w/2,sy-25,sx+b.w+5,sy,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(10);
                canvas.drawText(b.name,sx+3,sy-30,paint);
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
                if(sx<-50||sx>screenW+50||sy<-50||sy>screenH+50) continue;
                paint.setColor(v.color);
                canvas.save();
                canvas.translate(sx,sy);
                canvas.rotate(v.angle);
                canvas.drawRect(-28,-16,28,16,paint);
                paint.setColor(Color.argb(150,100,150,255));
                canvas.drawRect(-20,-12,20,12,paint);
                paint.setColor(Color.BLACK);
                canvas.drawCircle(-20,-16,6,paint);
                canvas.drawCircle(20,-16,6,paint);
                canvas.drawCircle(-20,16,6,paint);
                canvas.drawCircle(20,16,6,paint);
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
                canvas.drawText("POLICE",sx-22,sy-22,paint);
            }

            // Bullets
            paint.setColor(Color.YELLOW);
            for(Bullet b:bullets){
                if(!b.active) continue;
                float sx=b.x-camX, sy=b.y-camY;
                canvas.drawCircle(sx,sy,4,paint);
            }

            // Mission marker
            if(missionActive){
                float mx=missionTargetX-camX, my=missionTargetY-camY;
                paint.setColor(Color.rgb(255,215,0));
                paint.setStrokeWidth(3);
                canvas.drawCircle(mx,my,25,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(14);
                canvas.drawText("M",mx-5,my+5,paint);
            }

            // Player rendering based on camera mode
            float px=playerX-camX, py=playerY-camY;
            if(cameraMode==0){ // Third person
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
                    canvas.drawRect(-32,-18,32,18,paint);
                    paint.setColor(Color.argb(150,100,150,255));
                    canvas.drawRect(-22,-14,22,14,paint);
                    paint.setColor(Color.BLACK);
                    canvas.drawCircle(-22,-18,7,paint);
                    canvas.drawCircle(22,-18,7,paint);
                    canvas.drawCircle(-22,18,7,paint);
                    canvas.drawCircle(22,18,7,paint);
                    canvas.restore();
                    paint.setColor(Color.rgb(255,220,180));
                    canvas.drawCircle(px,py-2,8,paint);
                }
            } else { // First person
                // Draw hands/weapon in first person
                if(onFoot){
                    paint.setColor(Color.rgb(255,220,180));
                    // Left hand
                    canvas.drawCircle(screenW/2-60,screenH-80,25,paint);
                    // Right hand
                    canvas.drawCircle(screenW/2+60,screenH-80,25,paint);
                    // Weapon
                    if(weapon>0){
                        paint.setColor(Color.rgb(80,80,80));
                        canvas.drawRect(screenW/2+30,screenH-120,screenW/2+90,screenH-60,paint);
                        paint.setColor(Color.rgb(40,40,40));
                        canvas.drawRect(screenW/2+80,screenH-110,screenW/2+100,screenH-70,paint);
                    }
                } else if(currentVehicle!=null){
                    // Draw car interior
                    paint.setColor(Color.rgb(60,60,60));
                    canvas.drawRect(0,screenH-200,screenW,screenH,paint);
                    paint.setColor(Color.rgb(40,40,40));
                    canvas.drawCircle(screenW/2,screenH-100,60,paint);
                    paint.setColor(Color.rgb(200,200,200));
                    canvas.drawCircle(screenW/2,screenH-100,50,paint);
                    paint.setColor(Color.rgb(100,100,100));
                    canvas.drawRect(screenW/2-80,screenH-180,screenW/2+80,screenH-160,paint);
                }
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
            canvas.drawRect(0,0,screenW,70,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(20);
            canvas.drawText("❤ "+health,15,30,paint);
            canvas.drawText("🛡 "+armor,100,30,paint);
            canvas.drawText("💰 $"+money,190,30,paint);
            canvas.drawText("⭐ "+wanted+"★",320,30,paint);
            canvas.drawText("🔫 "+(weapon==0?"قبضة":weapon==1?"مسدس":weapon==2?"بندقية":"شوزن"),420,30,paint);
            canvas.drawText("📦 "+ammo,580,30,paint);
            String timeStr;
            if(timeOfDay<0.25f) timeStr="🌙 ليل";
            else if(timeOfDay<0.5f) timeStr="🌅 صباح";
            else if(timeOfDay<0.75f) timeStr="☀️ ظهر";
            else timeStr="🌆 مساء";
            canvas.drawText(timeStr,screenW-120,30,paint);
            paint.setTextSize(13);
            canvas.drawText("Kills:"+kills+" Missions:"+missionsDone,15,55,paint);
            canvas.drawText(cameraMode==0?"📷 3rd Person":"📷 1st Person",screenW-200,55,paint);

            // Mission bar
            paint.setColor(Color.argb(180,0,0,0));
            canvas.drawRect(0,70,screenW,95,paint);
            paint.setColor(Color.YELLOW);
            paint.setTextSize(15);
            canvas.drawText("📋 "+missionText,15,88,paint);

            // Joystick
            paint.setColor(Color.argb(80,255,255,255));
            canvas.drawCircle(joyBaseX,joyBaseY,joyRadius,paint);
            paint.setColor(Color.argb(160,255,255,255));
            canvas.drawCircle(joyKnobX,joyKnobY,35,paint);

            // Buttons
            paint.setColor(Color.argb(150,200,50,50));
            canvas.drawCircle(btnShootX,btnShootY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(24);
            canvas.drawText("🔫",btnShootX-12,btnShootY+8,paint);

            paint.setColor(Color.argb(150,50,150,50));
            canvas.drawCircle(btnEnterX,btnEnterY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(20);
            canvas.drawText(onFoot?"🚗":"🚶",btnEnterX-12,btnEnterY+8,paint);

            paint.setColor(Color.argb(150,50,50,150));
            canvas.drawCircle(btnMapX,btnMapY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(24);
            canvas.drawText("🗺",btnMapX-12,btnMapY+8,paint);

            paint.setColor(Color.argb(150,150,50,150));
            canvas.drawCircle(btnWeaponX,btnWeaponY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(16);
            canvas.drawText("⚔",btnWeaponX-8,btnWeaponY+6,paint);

            paint.setColor(Color.argb(150,50,150,150));
            canvas.drawCircle(btnCamX,btnCamY,btnRadius,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(16);
            canvas.drawText("📷",btnCamX-8,btnCamY+6,paint);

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
                float mapSize=300;
                float mapX=screenW-mapSize-20; float mapY=100;
                paint.setColor(Color.argb(220,0,0,0));
                canvas.drawRoundRect(mapX,mapY,mapX+mapSize,mapY+mapSize,15,15,paint);
                paint.setColor(Color.argb(100,255,255,255));
                canvas.drawRect(mapX+5,mapY+5,mapX+mapSize-5,mapY+mapSize-5,paint);
                float mx=mapX+5+(playerX/worldW)*(mapSize-10);
                float my=mapY+5+(playerY/worldH)*(mapSize-10);
                paint.setColor(Color.GREEN);
                canvas.drawCircle(mx,my,6,paint);
                paint.setColor(Color.YELLOW);
                for(NPC npc:npcs){ if(npc.x<-500) continue; float nx=mapX+5+(npc.x/worldW)*(mapSize-10); float ny=mapY+5+(npc.y/worldH)*(mapSize-10); canvas.drawCircle(nx,ny,2,paint); }
                paint.setColor(Color.BLUE);
                for(Police p:police){ if(p.x<-500) continue; float px2=mapX+5+(p.x/worldW)*(mapSize-10); float py2=mapY+5+(p.y/worldH)*(mapSize-10); canvas.drawCircle(px2,py2,3,paint); }
                if(missionActive){
                    float mmx=mapX+5+(missionTargetX/worldW)*(mapSize-10);
                    float mmy=mapY+5+(missionTargetY/worldH)*(mapSize-10);
                    paint.setColor(Color.rgb(255,215,0));
                    canvas.drawCircle(mmx,mmy,5,paint);
                }
                paint.setColor(Color.WHITE);
                paint.setTextSize(11);
                canvas.drawText("🟢 أنت  🟡 NPCs  🔵 شرطة  🟡 M",mapX+10,mapY+mapSize+18,paint);
            }

            // Inventory panel
            if(showInventory){
                paint.setColor(Color.argb(220,0,0,0));
                canvas.drawRoundRect(20,screenH/2-180,320,screenH/2+180,15,15,paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(18);
                canvas.drawText("📦 المخزون",40,screenH/2-150,paint);
                paint.setTextSize(14);
                canvas.drawText("💰 $"+money,40,screenH/2-120,paint);
                canvas.drawText("🔫 سلاح: "+(weapon==0?"قبضة":weapon==1?"مسدس":weapon==2?"بندقية":"شوزن"),40,screenH/2-95,paint);
                canvas.drawText("📦 ذخيرة: "+ammo,40,screenH/2-70,paint);
                canvas.drawText("🛡 درع: "+armor,40,screenH/2-45,paint);
                canvas.drawText("❤ صحة: "+health,40,screenH/2-20,paint);
                canvas.drawText("⭐ مطلوب: "+wanted,40,screenH/2+5,paint);
                canvas.drawText("🎯 مهام: "+missionsDone,40,screenH/2+30,paint);
                canvas.drawText("💀 قتل: "+kills,40,screenH/2+55,paint);
                canvas.drawText("📷 منظور: "+(cameraMode==0?"ثالث":"أول"),40,screenH/2+80,paint);
                paint.setColor(Color.GRAY);
                canvas.drawText("اضغط I للإغلاق",40,screenH/2+110,paint);
            }

            // Bottom hint
            paint.setColor(Color.argb(120,0,0,0));
            canvas.drawRect(0,screenH-25,screenW,screenH,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(11);
            canvas.drawText("Joystick: حركة | 🔫: إطلاق | 🚗: ركوب/نزول | ⚔: تغيير سلاح | 📷: تغيير منظور | 🗺: خريطة | I: مخزون | M: مهمة",10,screenH-8,paint);
        }
    }
}
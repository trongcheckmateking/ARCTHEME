package vn.luuly.arcplus;
import android.graphics.Canvas;
import android.graphics.Paint;
import static vn.luuly.arcplus.Atlas.*;

/** Vector backdrops for collection cards. The caller saves canvas state. */
final class CollectionCover {
 static void draw(Canvas c,Paint p,int f){
  p.setStyle(Paint.Style.STROKE);
  p.setStrokeWidth(2.6f);
  switch(f){
   case SUNFLOWER: case HONEY: case FIREWORK: case MOONCAKE: case SPRING: case REEF: case JELLYFISH: case PRISM: case WING: case FROST: case BERRY: case AXO: case SHROOM: case CLOISON: case PEONY: case DUN: case STAINED: case AZUL: case TROPIC:
    c.translate(321,104);
    int n=f==DUN||f==CLOISON?16:f==TROPIC?7:10;
    for(int i=0;i<n;i++){
     c.rotate(360f/n);c.drawOval(-24,22,24,139,p);
     if(f==DUN||f==STAINED)c.drawLine(0,45,0,175,p);
    }
    c.drawCircle(0,0,72,p);break;
   case TENT: case CAMPFIRE: case MOUNTAIN48: case CACTUS: case LILY: case MATCHA: case BALLOON: case WHALE: case SUMMER: case AUTUMN: case WINTER: case FROG: case PUFFIN: case OTTER: case WYRM: case PHOENIX: case MELON: case MOONGATE: case PENDANT: case KOI: case CLOUDCN: case WAVE: case AERO:
    c.drawCircle(325,51,43,p);
    p.setStyle(Paint.Style.FILL);c.drawCircle(325,51,34,p);
    p.setStyle(Paint.Style.STROKE);
    for(int i=0;i<6;i++){
     float t=136+i*16;c.drawArc(65,t,320,t+159,194,130,false,p);c.drawArc(251,t-32,506,t+127,208,131,false,p);
    } break;
   case PIANOKEY: case EQUALIZER: case DECK: case RIBBON: case NEONBOT: case BITCASTLE: case KNOT: case DECO: case CARPET: case SEAL: case MAHJONG: case PALACE:
    c.translate(352,108);if(f==KNOT||f==DECO||f==CARPET)c.rotate(45);
    for(int i=0;i<9;i++){
     float r=i*16+27; c.drawRoundRect(-r,-r,r,r,8,8,p);
    }break;
   case FAN: case SHELL: case BAMBOOINK: case PANDAGARDEN:
    c.translate(292,230);
    for(int i=0;i<18;i++){c.rotate(11);c.drawLine(0,0,321,0,p);}
    c.drawCircle(0,0,175,p);c.drawCircle(0,0,185,p);break;
   case ASTRONAUT: case ROCKET: case ORBITAL: case BLACKHOLE: case HEADSET: case COMPASS48: case DIVER: case GEARBOT: case BITSPACE: case PORTAL: case COOKIE: case SATURN: case GEAR: case CASSETTE: case DONUT:
    c.translate(313,95);c.rotate(-29);
    c.drawCircle(0,0,72,p);c.drawCircle(0,0,83,p);
    if(f==SATURN){
     c.drawOval(-166,-35,166,35,p);c.drawOval(-162,-27,162,27,p);
    }else for(int i=0;i<24;i++){c.rotate(15);c.drawRect(-6,97,6,121,p);}
    break;
   case TORII: case DARUMA: case KOINOBORI: case BOT: case DRONE: case BITFOREST: case BITHEART: case WAFFLE: case TOAST: case POCKET: case HARBOR: case BAUHAUS:
    for(int i=0;i<8;i++)for(int j=0;j<6;j++){
     int x=152+33*i,y=4+37*j;
     if((i+3*j)%5==0)p.setStyle(Paint.Style.FILL);
     c.drawRect(x,y,x+22,y+24,p);p.setStyle(Paint.Style.STROKE);
    }break;
   default:
    for(int i=0;i<12;i++){
     int x=130+i*67%282,y=13+i*83%196;
     c.drawCircle(x,y,16+(i*5)%20,p);
    }
  }
 }
}


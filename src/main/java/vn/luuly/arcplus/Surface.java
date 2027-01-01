package vn.luuly.arcplus;

import android.graphics.*;
import java.util.Random;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Paint one transparent 240 px icon surface. All geometry is in the same space as the original marks. */
class Surface {
 final GlassStyle g;
 final Canvas c;
 final Path path;
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 final Random r;
 final int f,v,hi,lo,ink;
 final float deep,fine,shine,dx,dy,rim;
 static final int W=0xffffffff,K=0xff0c1022,GOLD=0xffffcf79;
 private final boolean toy;
 Surface(GlassStyle style,Canvas cv){
  c=cv;g=style;f=Themes.family(g);v=(g.material-40)%6;
  r=new Random(f*107L+v*7481L);
  hi=g.top();lo=g.bottom();ink=g.tint==null?Palette.ink(hi,lo):g.tint;
  deep=g.depth*.01f;fine=g.prism*.01f;shine=g.light*.01f;rim=g.rim*.01f;
  dx=Finish.x(g.angle);dy=Finish.y(g.angle);
  toy=f==BEAR||f==CAT;
  path=new Path(Lens.shape(g.curve));
  if(toy||f==COTTON){
   Matrix m=new Matrix();m.setScale(toy?.896f:.91f,toy?.785f:.91f,120,120);
   if(toy)m.postTranslate(0,17);path.transform(m);
  }
 }
 static Bitmap make(GlassStyle g){
  Bitmap bitmap=Finish.empty();
  Canvas canvas=new Canvas(bitmap);int family=Themes.family(g);
  Surface surface=family>=NONLA?new StudioArt(g,canvas):
    family>=ASTRONAUT?new VoyageArt(g,canvas):
    family>=BITCASTLE?new AdventureArt(g,canvas):
    family>=WYRM?new MagicArt(g,canvas):
    family>=BOBA?new BakeryArt(g,canvas):
    family>=SHIBA?new PetArt(g,canvas):
    family>=STAINED?new WorldArt(g,canvas):family>=CLOISON?new ChinaArt(g,canvas):new Surface(g,canvas);
  surface.paintPlate();return bitmap;
 }
 static float cos(double a){return (float)Math.cos(a);}
 static float sin(double a){return (float)Math.sin(a);}
 static final float TAU=(float)(Math.PI*2);
 float rand(float n){return n*r.nextFloat();}
 float jitter(float n){return rand(2*n)-n;}
 int save(){return c.save();}
 void restore(int n){c.restoreToCount(n);}
 void color(int argb){p.setColor(argb);p.setShader(null);p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
 void line(int argb,float w,float x1,float y1,float x2,float y2){color(argb);p.setStrokeWidth(w);c.drawLine(x1,y1,x2,y2,p);}
 void dot(int col,float x,float y,float radius){if(radius>0){color(col);c.drawCircle(x,y,radius,p);}}
 void oval(int col,float x,float y,float a,float b){color(col);c.drawOval(x-a,y-b,x+a,y+b,p);}
 void box(int col,float x,float y,float a,float b,float rad){color(col);c.drawRoundRect(x,y,a,b,rad,rad,p);}
 void poly(int col,float... pts){
  Path q=new Path();q.moveTo(pts[0],pts[1]);for(int j=2;j<pts.length;j+=2)q.lineTo(pts[j],pts[j+1]);
  q.close();color(col);c.drawPath(q,p);
 }
 void stroke(Path q,int col,float w){if(w<=0)return;color(col);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);c.drawPath(q,p);}
 void curve(int col,float width,float x,float y,float a,float b,float u,float v,float l,float t){
  Path q=new Path();q.moveTo(x,y);q.cubicTo(a,b,u,v,l,t);stroke(q,col,width);
 }
 void ring(int col,float x,float y,float radius,float w){
  color(col);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);c.drawCircle(x,y,radius,p);
 }
 void star(float x,float y,float radius,float thin,int color){
  poly(color,x,y-radius,x+thin*radius,y-thin*radius,x+radius*.87f,y,x+thin*radius,y+thin*radius,x,y+radius,x-thin*radius,y+thin*radius,x-radius*.87f,y,x-thin*radius,y-thin*radius);
 }
 void wash(Shader shader,float a){
  color(alpha(W,a));p.setShader(shader);c.drawRect(-140,-140,380,380,p);p.setShader(null);
 }
 void glow(int col,float x,float y,float sz){
  wash(new RadialGradient(x,y,sz,col,col&0xffffff,Shader.TileMode.CLAMP),1);
 }
 void mask(Shader shader){
  color(W);p.setShader(shader);c.drawPath(path,p);p.setShader(null);
 }
 void grain(int n,float size,float strength){
  int count=(int)(n*(.23f+.77f*fine));float[] pts=new float[count*2];
  for(int i=0;i<pts.length;i++)pts[i]=rand(240);
  color(alpha(W,strength*fine));p.setStrokeWidth(size);c.drawPoints(pts,p);
  color(alpha(K,strength*fine));p.setStrokeWidth(size*.77f);
  int st=save();c.rotate(180,120,120);c.drawPoints(pts,p);restore(st);
 }
 void rim(float width,float scale){
  if(rim<=0)return;
  Finish.stroke(c,path,p,Finish.lighting(g,alpha(W,.82f*shine),alpha(K,.58f*deep)),W,width*rim,scale);
 }
 void padded(float amount){
  wash(new RadialGradient(120+dx*28,120+dy*28,149,new int[]{alpha(W,.22f*shine),0x00ffffff,alpha(K,.39f*deep)},new float[]{0,.52f,1},Shader.TileMode.CLAMP),amount);
  Shader light=Finish.lighting(g,alpha(W,.63f*shine),alpha(K,.73f));
  for(int j=9;j>0;j--)Finish.stroke(c,path,p,light,alpha(W,(10-j)*.032f*amount*deep),j*6,1);
 }
 void stitch(float factor,int shade,int thread,float width,float length){
  int save=save();c.scale(factor,factor,120,toy?137:120);
  color(shade);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width+1);
  p.setPathEffect(new DashPathEffect(new float[]{length,length*.75f},2));
  c.translate(0,1.5f);c.drawPath(path,p);c.translate(0,-1.5f);p.setStrokeWidth(width);p.setColor(thread);c.drawPath(path,p);p.setPathEffect(null);
  restore(save);
 }
 void paintPlate(){
  if(toy)Textile.ears(this);
  mask(Finish.gradient(g));
  int st=save();c.clipPath(path);
  if(f==COTTON||toy||f>=KNIT&&f<=QUILT)Textile.paint(this);
  else if(f==BALL)Sports.paint(this);
  else if(f>=IRON&&f<=GEL||f>=COIN&&f<=ICE)Substance.paint(this);
  else if(f>=ANIME&&f<=CHIP)Future.paint(this);
  else if(f>=MANGA&&f<=SWEET)PrintArt.paint(this);
  else if(f>=FLUTE)StudioFinishes.paint(this);
  else if(f>=LANTERN)Craft.paint(this);
  else Landscape.paint(this);
  restore(st);
  if(f==COTTON||toy)Textile.halo(this);
  if(f==STAMP){
   color(W);p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
   PathMeasure m=new PathMeasure(path,true);float[] pt=new float[2];int n=Math.round(m.getLength()/16);
   for(int j=0;j<n;j++){m.getPosTan(j*m.getLength()/n,pt,null);c.drawCircle(pt[0],pt[1],4.3f,p);}
   p.setXfermode(null);
  }
 }
 static Bitmap compose(Bitmap mark,GlassStyle g,boolean phone){
  int f=Themes.family(g);
  boolean toy=f==BEAR||f==CAT;
  final Bitmap target=Finish.empty(),logo=Finish.empty();
  Canvas c=new Canvas(target),layer=new Canvas(logo);Rect bounds=new Rect(0,0,240,240);
  Paint p=new Paint(3);p.setAlpha(Math.round(g.opacity*2.55f));c.drawBitmap(Finish.base(g),null,bounds,p);p.setAlpha(255);
  float cx=120+g.x,cy=120+g.y+(toy?17:f==NOTE?7:f>=CLOISON?Atelier.lift(f):0);
  float size=(phone?106:120)*g.size*.01f;
  Bitmap colored=g.tint==null?mark:Art.tone(mark,g.tint,true);
  layer.rotate(g.rotation,cx,cy);
  layer.drawBitmap(colored,null,new RectF(cx-size,cy-size,cx+size,cy+size),p);
  if(colored!=mark)colored.recycle();
  if(f==DOTS)Future.matrix(logo,g);
  if(toy||f==COTTON)c.clipPath(new Surface(g,c).path);
  else if(f>=CLOISON)c.clipPath(Atelier.outline(g));
  else c.clipPath(Lens.shape(g.curve));
  float dx=-Finish.x(g.angle),dy=-Finish.y(g.angle),d=g.depth*.01f,sh=g.shadow*.01f,h=g.light*.01f;
  int tint=g.tint!=null?g.tint:Palette.ink(g.top(),g.bottom());
  boolean dark=Color.luminance(tint)<.23;
  int contrast=dark?W:K;
  if(f==BALL&&(g.material-40)%6==5)contrast=W;
  if(f==ANIME||f==MANGA||f==POP||f==SWEET||f==FELT||f==Y2K||f==SYNTH){
   float w=(f==POP?7:f==SYNTH?5:4)*g.rim*.01f;
   if(w>0)for(int j=0;j<8;j++)Finish.ink(c,logo,w*cos(j*TAU/8),w*sin(j*TAU/8),alpha(contrast,.98f));
  }
  if(f==DOTS||f==CHIP||f==SPACE||f==HARBOR){
   if(sh>0)Finish.haze(c,logo,0,0,alpha(tint,.74f*sh),10+d*9);
  }else if(sh>0){
   Finish.haze(c,logo,dx*(2+5*d),dy*(2+5*d),alpha(K,.63f*sh),3+8*d);
  }
  boolean inset=f==IRON||f==STONE||f==LEATHER||f==WOOD||f==COIN||f==DRUM||f==MARBLE||f==SEAL||f==MAHJONG||f==PENDANT;
  if(inset){
   Finish.ink(c,logo,dx*(1+2*d),dy*(1+2*d),alpha(W,.82f*h));
   Finish.ink(c,logo,-dx*2,-dy*2,alpha(K,.88f*sh));
  }else if(f!=DOTS&&f!=AZUL&&f!=POCKET&&f!=BAMBOOINK&&f!=BAUHAUS){
   int edge=dark?mix(tint,K,.65f):mix(tint,loColor(g),.52f);
   if(sh>0)for(int k=Math.round(4*d);k>0;k--)Finish.ink(c,logo,dx*k,dy*k,alpha(edge,sh));
   Finish.ink(c,logo,-dx*1.75f,-dy*1.75f,alpha(W,.8f*h));
  }
  c.drawBitmap(logo,null,bounds,p);
  if(toy||f==COTTON||f==FELT||f==KNIT||f==VELVET)Textile.thread(c,logo,g);
  logo.recycle();return target;
 }
 private static int loColor(GlassStyle s){return mix(s.bottom(),K,.53f);}
}

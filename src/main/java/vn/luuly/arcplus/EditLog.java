package vn.luuly.arcplus;
import java.util.ArrayList;

/** Each gesture is one step, whatever the number of slider events. */
final class EditLog {
 static final class Record{
  final String source;final GlassStyle style;final int fields;
  Record(String s,GlassStyle g,int mask){source=s;style=g;fields=mask;}
  boolean matches(String s,GlassStyle g,int mask){return source.equals(s)&&fields==mask&&style.encode().equals(g.encode());}
 }
 final ArrayList<Record> log=new ArrayList<>();
 int cursor=-1;
 void clear(){log.clear();cursor=-1;}
 boolean back(){return cursor>0;}
 boolean forward(){return cursor+1<log.size();}
 void accept(String source,GlassStyle style,int fields){
  if(cursor>=0&&log.get(cursor).matches(source,style,fields))return;
  while(log.size()>cursor+1)log.remove(log.size()-1);
  log.add(new Record(source,style,fields));cursor++;
  if(log.size()>40){log.remove(0);cursor--;}
 }
 Record move(int delta){cursor=Math.min(log.size()-1,Math.max(0,cursor+delta));return log.get(cursor);}
}

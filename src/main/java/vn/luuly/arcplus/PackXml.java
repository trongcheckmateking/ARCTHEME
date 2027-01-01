package vn.luuly.arcplus;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class PackXml {
 public static final class Tag {
  final String name; final LinkedHashMap<String,String> attrs;
  public Tag(String name,String... pairs) {this.name=name; attrs=new LinkedHashMap<>(); for(int i=0;i<pairs.length;i+=2) attrs.put(pairs[i],pairs[i+1]);}
 }
 static final class LE extends ByteArrayOutputStream {
  void i(int v){write(v);write(v>>>8);write(v>>>16);write(v>>>24);}
  void h(int v){write(v);write(v>>>8);}
  void bytes(byte[] x){write(x,0,x.length);}
  void header(int type,int hs,int size){h(type);h(hs);i(size);}
  void len(int n){if(n>127)write((n>>>8)|128);write(n&255);}
 }
 private static String esc(String x){return x.replace("&","&amp;").replace("\"","&quot;").replace("<","&lt;").replace(">","&gt;");}
 public static byte[] text(List<Tag> tags) {
  StringBuilder b=new StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n");
  for(Tag t:tags){b.append("  <").append(t.name);t.attrs.forEach((k,v)->b.append(' ').append(k).append("=\"").append(esc(v)).append('"'));b.append(" />\n");}
  return b.append("</resources>\n").toString().getBytes(StandardCharsets.UTF_8);
 }
 public static byte[] binary(List<Tag> tags) {
  LinkedHashMap<String,Integer> pool=new LinkedHashMap<>();
  pool.put("resources",0);
  for(Tag t:tags){pool.computeIfAbsent(t.name,x->pool.size());t.attrs.forEach((k,v)->{pool.computeIfAbsent(k,x->pool.size());pool.computeIfAbsent(v,x->pool.size());});}
  LE strings=new LE(),offs=new LE();
  for(String s:pool.keySet()){offs.i(strings.size());byte[] utf=s.getBytes(StandardCharsets.UTF_8);strings.len(s.length());strings.len(utf.length);strings.bytes(utf);strings.write(0);}
  while(strings.size()%4!=0)strings.write(0);
  LE content=new LE();int start=28+offs.size();content.header(1,28,start+strings.size());content.i(pool.size());content.i(0);content.i(0x100);content.i(start);content.i(0);content.bytes(offs.toByteArray());content.bytes(strings.toByteArray());
  startTag(content,pool,new Tag("resources"));
  for(Tag t:tags){startTag(content,pool,t);endTag(content,pool,t.name);}
  endTag(content,pool,"resources");
  LE doc=new LE();doc.header(3,8,8+content.size());doc.bytes(content.toByteArray());return doc.toByteArray();
 }
 private static void startTag(LE b,Map<String,Integer> p,Tag t){
  b.header(0x102,16,36+t.attrs.size()*20);b.i(1);b.i(-1);b.i(-1);b.i(p.get(t.name));b.h(20);b.h(20);b.h(t.attrs.size());b.h(0);b.h(0);b.h(0);
  t.attrs.forEach((k,v)->{b.i(-1);b.i(p.get(k));if(t.name.equals("scale")&&k.equals("factor")){b.i(-1);b.h(8);b.write(0);b.write(4);b.i(Float.floatToIntBits(Float.parseFloat(v)));}else{b.i(p.get(v));b.h(8);b.write(0);b.write(3);b.i(p.get(v));}});
 }
 private static void endTag(LE b,Map<String,Integer> p,String tag){b.header(0x103,16,24);b.i(1);b.i(-1);b.i(-1);b.i(p.get(tag));}
}

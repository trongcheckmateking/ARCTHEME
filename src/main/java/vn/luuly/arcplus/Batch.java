package vn.luuly.arcplus;
import android.content.*;
import android.content.pm.ResolveInfo;
import java.util.*;
import org.json.*;

/** Membership is independent of the launcher's list order and filtered search results. */
final class Batch {
 static final int GLASS=1,TINT=2,SHAPE=4,LAYOUT=8,LIGHT=16,ALL=31;
 static final int DEFAULT=GLASS|TINT|SHAPE|LIGHT;
 static final int[] flags={GLASS,TINT,LIGHT,SHAPE,LAYOUT};
 static final String[] labels={"Chủ đề và nền","Màu logo","Ánh sáng, viền và bóng","Hình dáng icon","Cỡ, vị trí và góc logo"};
 final LinkedHashSet<String> keys=new LinkedHashSet<>();
 private final SharedPreferences groups;
 private final SharedPreferences options;
 boolean selecting,editing;
 int mask;
 String name="";
 Batch(Context c){
  options=c.getSharedPreferences("local",0);
  groups=c.getSharedPreferences("icon_groups",0);
  mask=options.getInt("fields",DEFAULT)&ALL;
  if(mask==0)mask=DEFAULT;
 }
 void enter(){selecting=true;editing=false;}
 void toggle(String key){if(!keys.add(key))keys.remove(key);name="";}
 void clear(){keys.clear();name="";selecting=false;editing=false;}
 void save(String id){
  if(id.isEmpty()||keys.isEmpty())return;
  groups.edit().putString(id,new JSONArray(keys).toString()).apply();name=id;
 }
 void remove(String id){groups.edit().remove(id).apply();if(name.equals(id))name="";}
 SortedSet<String> names(){return new TreeSet<>(groups.getAll().keySet());}
 List<String> members(String id){
  List<String> out=new ArrayList<>();
  try{JSONArray j=new JSONArray(groups.getString(id,"[]"));for(int i=0;i<j.length();i++)out.add(j.getString(i));}catch(JSONException ignored){}
  return out;
 }
 int recall(String id,Set<String> available){
  List<String> saved=members(id);clear();enter();name=id;
  for(String k:saved)if(available.contains(k))keys.add(k);
  return saved.size()-keys.size();
 }
 void rememberMask(){if(mask!=0)options.edit().putInt("fields",mask).apply();}
 static GlassStyle merge(GlassStyle base,GlassStyle draft,int mask){
  GlassStyle p=(mask&LAYOUT)!=0?draft:base;
  GlassStyle g=(mask&GLASS)!=0?draft:base;
  GlassStyle h=(mask&LIGHT)!=0?draft:base;
  return new GlassStyle((mask&TINT)!=0?draft.tint:base.tint,(mask&SHAPE)!=0?draft.curve:base.curve,
   g.opacity,h.light,p.size,p.x,p.y,g.material,h.depth,h.prism,h.angle,g.first,g.last,g.swatch,
   h.rim,h.shadow,p.rotation,g.middle,g.direction,g.stop);
 }
 Custom preview(String key,Map<String,Custom> edits,GlassStyle global,GlassStyle draft){
  Custom was=edits.get(key);
  GlassStyle old=was==null||was.own==null?global:was.own;
  GlassStyle next=merge(old,draft,mask);
  return new Custom(was==null?"":was.source,next.encode().equals(global.encode())?null:next);
 }
 Map<String,Custom> changes(Map<String,Custom> edits,GlassStyle global,GlassStyle draft,Set<String> available){
  Map<String,Custom> result=new HashMap<>(edits);
  if(mask!=0)for(String k:keys)if(available.contains(k)){
   Custom choice=preview(k,edits,global,draft);
   if(choice.isDefault())result.remove(k);else result.put(k,choice);
  }
  return result;
 }
 static String serialize(Map<String,Custom> edits)throws JSONException{
  JSONObject j=new JSONObject();
  for(Map.Entry<String,Custom> entry:edits.entrySet())j.put(entry.getKey(),entry.getValue().json());
  return j.toString();
 }
 static Map<String,Custom> read(String json)throws JSONException{
  JSONObject j=new JSONObject(json);Map<String,Custom> out=new HashMap<>();
  for(Iterator<String> it=j.keys();it.hasNext();){String key=it.next();out.put(key,Custom.read(j.getJSONObject(key)));}
  return out;
 }
}

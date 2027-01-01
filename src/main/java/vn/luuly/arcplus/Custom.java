package vn.luuly.arcplus;
import org.json.JSONObject;
final class Custom {
 final String source;
 final GlassStyle own;
 Custom(String key,GlassStyle local){source=key==null?"":key;own=local;}
 static Custom auto(){return new Custom("",null);}
 boolean isDefault(){return source.isEmpty()&&own==null;}
 boolean isPhoto(){return source.matches("photo_[0-9a-f]{32}");}
 JSONObject json()throws org.json.JSONException{JSONObject j=new JSONObject();j.put("source",source);if(own!=null)j.put("style",own.encode());return j;}
 static Custom read(JSONObject j){return new Custom(j.optString("source",""),j.has("style")?GlassStyle.decode(j.optString("style","")):null);}
}

package vn.luuly.arcplus;
import java.io.*;
import java.util.*;
import org.xmlpull.v1.XmlPullParser;

public final class Catalog {
 final LinkedHashSet<String> names=new LinkedHashSet<>();
 final LinkedHashMap<String,String> labels=new LinkedHashMap<>();
 final LinkedHashMap<String,String> packages=new LinkedHashMap<>(), components=new LinkedHashMap<>();
 public Catalog(InputStream list,InputStream xml) throws Exception {
  try(BufferedReader b=new BufferedReader(new InputStreamReader(list,"UTF-8"))){
   String l;while((l=b.readLine())!=null){String[] p=l.split("\t",-1);if(p.length<6)continue;names.add(p[0]);labels.put(p[0],p[1]);categories.put(p[0],p[3]); if(p[4].equals("1"))added.add(p[0]); terms.put(p[0],fold(p[1]+" "+p[2]+" "+p[5]));for(String pkg:p[2].split(" "))if(!pkg.isEmpty()){String prior=packages.put(pkg,p[0]);if(prior!=null&&!prior.equals(p[0]))throw new IOException("Ambiguous package: "+pkg);}}
  }
  // Process the bundled mapping as a stream. Only the lookup tables survive startup.
  try(InputStream in=xml){
   XmlPullParser parser=android.util.Xml.newPullParser();parser.setInput(in,"UTF-8");
   for(int e=parser.next();e!=XmlPullParser.END_DOCUMENT;e=parser.next()){
    if(e!=XmlPullParser.START_TAG||!"item".equals(parser.getName()))continue;
    String c=parser.getAttributeValue(null,"component"),d=parser.getAttributeValue(null,"drawable");
    if(c==null||!c.startsWith("ComponentInfo{")||!c.endsWith("}")||!names.contains(d))continue;
    String key=normalize(c.substring(14,c.length()-1)),previous=components.put(key,d);
    if(previous!=null&&!previous.equals(d))throw new IOException("Ambiguous component: "+key);
   }
  }
 }
 static String normalize(String c){int slash=c.indexOf('/');if(slash>=0&&slash+1<c.length()&&c.charAt(slash+1)=='.')return c.substring(0,slash+1)+c.substring(0,slash)+c.substring(slash+1);return c;}
 public String resolve(String component){String c=normalize(component);String exact=components.get(c);if(exact!=null)return exact;int slash=c.indexOf('/');return slash<0?null:packages.get(c.substring(0,slash));}
 final Map<String,String> terms=new HashMap<>(),categories=new HashMap<>(),aliases=new HashMap<>();
 final Set<String> added=new HashSet<>();
 private static final java.util.regex.Pattern SEPARATORS=java.util.regex.Pattern.compile("[^\\p{L}\\p{N}]");
 static String fold(String s){return SEPARATORS.matcher(java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('đ','d'),java.text.Normalizer.Form.NFKD)).replaceAll("");}
 void loadAliases(InputStream in)throws IOException{
  try(BufferedReader b=new BufferedReader(new InputStreamReader(in,"UTF-8"))){
   String l;while((l=b.readLine())!=null){String[] p=l.split("\t");if(p.length!=2||!names.contains(p[1]))continue;
    String norm=fold(p[0]);String prev=aliases.get(norm);
    aliases.put(norm,prev!=null&&!prev.equals(p[1])?"":p[1]);terms.put(p[1],terms.get(p[1])+norm);}
  }
 }
 static final String PHONE="luuly_phone", CONTACTS="luuly_contacts";
 static boolean dialRole(String name){return PHONE.equals(name)||CONTACTS.equals(name);}
 private static String phoneOrContacts(String component,String label,String known){
   // Many OEM launchers expose two activities within Contacts. Never apply
   // the package default until the specific launcher identity was checked.
   String cls=component.substring(component.indexOf('/')+1);
   String simple=cls.substring(cls.lastIndexOf('.')+1).toLowerCase(Locale.ROOT);
   if(simple.contains("dialtact")||simple.startsWith("dialer")||simple.startsWith("dialpad")
      ||simple.startsWith("phonefrontdoor")||simple.startsWith("phoneactivity")||simple.startsWith("phonelauncher")
      ||simple.startsWith("calllog")||simple.startsWith("recentcalls"))return PHONE;
   if(simple.startsWith("peopleactivity")||simple.startsWith("contactslauncher")||simple.startsWith("contactstab")
      ||simple.startsWith("contactslist")||simple.startsWith("contactsactivity")||simple.startsWith("contactsmain")
      ||simple.startsWith("allcontacts")||simple.startsWith("launchcontacts"))return CONTACTS;
   switch(label){
    case "dienthoai":case "goidien":case "quayso":case "banphimgoi":case "trinhquayso":
    case "phone":case "dialer":case "dialpad":case "calls":case "phoneapp":
    case "电话":case "電話":case "拨号":case "撥號":case "通话":case "通話":case "拨号盘":return PHONE;
    case "danhba":case "lienhe":case "contacts":case "people":case "phonebook":
    case "联系人":case "聯絡人":case "通讯录":case "通訊錄":return CONTACTS;
    default:return known;
   }
 }
 String match(String component,String label){
   String pkg=component.split("/")[0], key=fold(label);
   String known=resolve(component);
   if(dialRole(known))return phoneOrContacts(component,key,known);
   if("elittdtu".equals(key)&&"luuly_tdtu".equals(known))return "luuly_elittdtu";
   if("trolytrochoi".equals(key)&&"luuly_games".equals(known))return "luuly_gamehelper";
   if(known!=null)return known;
   if(key.matches("(chatgpt|messenger|facebook)[0-9]{1,2}"))key=key.replaceAll("[0-9]+$","");
   if(key.startsWith("无畏契约"))key="无畏契约";
   if(pkg.matches("com\\.(oplus|oppo|coloros|heytap|realme|nearme)\\..+")){
    if(key.equals("tailieu"))return "luuly_opdocs";
    if(key.equals("anh"))return "luuly_gallery";
    if(key.equals("lich"))return "luuly_calendar";
    if(key.equals("dich"))return "luuly_translatecn";
   }
   String hit=aliases.get(key);
   return hit==null||hit.isEmpty()?null:hit;
 }
}

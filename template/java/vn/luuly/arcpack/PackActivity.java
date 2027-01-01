package vn.luuly.arcpack;
import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.*;
import android.content.Intent;
import android.view.Gravity;

/** Read-only instructions. Installing a pack never changes the default launcher. */
public class PackActivity extends Activity {
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void line(LinearLayout box,String value,int size,int color,int top){
  TextView t=new TextView(this);
  t.setText(value);t.setTextSize(size);t.setTextColor(color);
  t.setLineSpacing(dp(3),1);t.setPadding(0,dp(top),0,0);box.addView(t);
 }
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  String title=getApplicationInfo().loadLabel(getPackageManager()).toString();
  ScrollView page=new ScrollView(this);page.setBackgroundColor(0xff080a10);page.setFitsSystemWindows(true);
  LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
  box.setPadding(dp(25),dp(58),dp(25),dp(55));page.addView(box);
  ImageView mark=new ImageView(this);mark.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
  box.addView(mark,dp(88),dp(88));
  line(box,"ĐÃ CÀI BỘ BIỂU TƯỢNG",12,0xff77efdc,25);
  line(box,title,28,0xfffafafa,6);
  line(box,"1   Nhấn giữ vùng trống trên màn hình chính.",17,0xffe8eaf0,26);
  line(box,"2   Mở Biểu tượng → Art+ nếu máy hỗ trợ.",17,0xffe8eaf0,18);
  line(box,"3   Chọn "+title+" rồi bấm Áp dụng.",17,0xffe8eaf0,18);
  line(box,"Nếu vừa cập nhật, hãy chọn lại bộ này. Hình nền và màn hình chính vẫn giữ nguyên.",15,0xffabb4c6,25);
  TextView home=new TextView(this);home.setText("Về màn hình chính");home.setTextSize(16);
  home.setTextColor(0xff0a1716);home.setGravity(Gravity.CENTER);home.setMinHeight(dp(53));
  GradientDrawable bg=new GradientDrawable();bg.setColor(0xff77efdc);bg.setCornerRadius(dp(19));home.setBackground(bg);
  home.setOnClickListener(v->{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));finish();});
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(28);box.addView(home,lp);
  setContentView(page);
 }
}

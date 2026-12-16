package com.hoang.graphicsoptimizer;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
  int bg=Color.rgb(15,17,20), panel=Color.rgb(29,32,37), accent=Color.rgb(90,210,145), muted=Color.rgb(170,178,188);
  LinearLayout root; SharedPreferences prefs;
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
  GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));d.setStroke(dp(1),Color.rgb(55,60,68));return d;}
  TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
  void space(LinearLayout box,int h){View v=new View(this);box.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
  LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(16),dp(14),dp(16),dp(14));c.setBackground(shape(panel));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);root.addView(c,p);return c;}
  void button(LinearLayout c,String text,Runnable run){Button b=new Button(this);b.setText(text);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setBackground(shape(Color.rgb(48,55,63)));c.addView(b,new LinearLayout.LayoutParams(-1,dp(48)));b.setOnClickListener(v->run.run());}
  void slider(LinearLayout c,String title,String key,int initial){c.addView(label(title,14,Color.WHITE));SeekBar s=new SeekBar(this);s.setMax(100);s.setProgress(prefs.getInt(key,initial));c.addView(s);TextView val=label(s.getProgress()+"%",12,muted);c.addView(val);s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean u){val.setText(n+"%");if(u)prefs.edit().putInt(key,n).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});space(c,8);}
  @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("optimizer",0);build();}
  void build(){ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(bg);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(24),dp(16),dp(24));scroll.addView(root);setContentView(scroll);
    TextView title=label("HOANG GRAPHICS",22,Color.WHITE);title.setTypeface(null,Typeface.BOLD);root.addView(title);TextView sub=label("OPTIMIZER  •  ANDROID ALPHA 0.1",11,accent);root.addView(sub);space(root,18);
    LinearLayout c=card();c.addView(label("Chế độ hoạt động",16,Color.WHITE));button(c,"Basic Mode",()->Toast.makeText(this,"Basic Mode đang hoạt động",0).show());space(c,8);button(c,"Advanced Mode (Shizuku)",()->{boolean installed;try{getPackageManager().getPackageInfo("moe.shizuku.privileged.api",0);installed=true;}catch(Exception e){installed=false;}new AlertDialog.Builder(this).setTitle("Shizuku").setMessage(installed?"Đã phát hiện Shizuku. Bản alpha chưa thực thi lệnh đặc quyền.":"Chưa phát hiện Shizuku.").setPositiveButton("OK",null).show();});
    c=card();c.addView(label("Hồ sơ tối ưu",16,Color.WHITE));for(String p:new String[]{"Performance","Balanced","Quality"})button(c,p,()->{prefs.edit().putString("profile",p).apply();Toast.makeText(this,"Đã lưu hồ sơ "+p,0).show();});
    c=card();c.addView(label("Tùy chỉnh mục tiêu",16,Color.WHITE));c.addView(label("Các thanh này lưu cấu hình trong ứng dụng; chưa thay đổi đồ họa game bên ngoài.",12,muted));slider(c,"Texture quality","texture",50);slider(c,"Distant detail / LOD target","lod",35);slider(c,"Shadow quality","shadow",20);slider(c,"Resolution target","resolution",70);
    c=card();c.addView(label("Thiết bị",16,Color.WHITE));c.addView(label("Android "+Build.VERSION.RELEASE+" • "+Build.MANUFACTURER+" "+Build.MODEL,12,muted));space(c,8);button(c,"Chọn và mở game đã cài",()->showGames());
    c=card();c.addView(label("Giới hạn bản Alpha",15,Color.WHITE));c.addView(label("Android không cho ứng dụng thông thường tự sửa bộ render của game khác. LOD, xóa cây/nhà, texture và blur chỉ hoạt động khi game cung cấp cấu hình hoặc API hỗ trợ. Shizuku chưa được dùng để sửa game trong bản này.",12,muted));
  }
  void showGames(){Intent q=new Intent(Intent.ACTION_MAIN,null);q.addCategory(Intent.CATEGORY_LAUNCHER);java.util.List<ResolveInfo> list=getPackageManager().queryIntentActivities(q,0);java.util.Collections.sort(list,(a,b)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));String[] names=new String[list.size()];for(int i=0;i<list.size();i++)names[i]=list.get(i).loadLabel(getPackageManager()).toString();if(names.length==0){Toast.makeText(this,"Không tìm thấy ứng dụng",0).show();return;}new AlertDialog.Builder(this).setTitle("Chọn game / ứng dụng để mở").setItems(names,(d,which)->{String pkg=list.get(which).activityInfo.packageName;Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);if(launch!=null)startActivity(launch);}).setNegativeButton("Đóng",null).show();}
}

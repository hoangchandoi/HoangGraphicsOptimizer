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
import rikka.shizuku.Shizuku;
import java.io.*;
import java.util.regex.*;

public class MainActivity extends Activity {
  int bg=Color.rgb(15,17,20), panel=Color.rgb(29,32,37), accent=Color.rgb(90,210,145), muted=Color.rgb(170,178,188);
  LinearLayout root;
  TextView status, resolution;
  int physicalW=0, physicalH=0;
  static final int REQ=301;
  final Shizuku.OnRequestPermissionResultListener permissionListener=(code,result)->runOnUiThread(()->{
    if(code==REQ && result==PackageManager.PERMISSION_GRANTED) refreshDisplay();
    else toast("Chưa được cấp quyền Shizuku");
  });
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
  GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));d.setStroke(dp(1),Color.rgb(55,60,68));return d;}
  TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
  void space(LinearLayout box,int h){View v=new View(this);box.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
  LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(16),dp(14),dp(16),dp(14));c.setBackground(shape(panel));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);root.addView(c,p);return c;}
  void button(LinearLayout c,String text,Runnable run){Button b=new Button(this);b.setText(text);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setBackground(shape(Color.rgb(48,55,63)));c.addView(b,new LinearLayout.LayoutParams(-1,dp(48)));b.setOnClickListener(v->run.run());}
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
  boolean ready(){try{return Shizuku.pingBinder();}catch(Exception e){return false;}}
  boolean allowed(){try{return ready() && Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}catch(Exception e){return false;}}
  void requestAccess(){
    if(!ready()){new AlertDialog.Builder(this).setTitle("Shizuku chưa chạy").setMessage("Cài Shizuku, bật Wireless debugging trong Developer options và khởi động Shizuku. Sau đó quay lại ứng dụng.").setPositiveButton("Mở hướng dẫn", (d,w)->startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://shizuku.rikka.app/")))).setNegativeButton("Đóng",null).show();return;}
    if(allowed()){refreshDisplay();return;}
    try{Shizuku.requestPermission(REQ);}catch(Exception e){toast("Không thể yêu cầu quyền: "+e.getMessage());}
  }
  String shell(String command) throws Exception {
    java.lang.Process p=Shizuku.newProcess(new String[]{"sh","-c",command},null,null);
    ByteArrayOutputStream out=new ByteArrayOutputStream();
    InputStream in=p.getInputStream();byte[] buf=new byte[1024];int n;
    while((n=in.read(buf))!=-1)out.write(buf,0,n);
    int code=p.waitFor();String text=out.toString("UTF-8").trim();
    if(code!=0)throw new Exception(text.isEmpty()?"Lệnh thất bại (mã "+code+")":text);
    return text;
  }
  void refreshDisplay(){
    if(!allowed()){status.setText("Shizuku: chưa cấp quyền");return;}
    status.setText("Shizuku: đã kết nối • đang đọc màn hình...");
    new Thread(()->{try{
      String out=shell("wm size");
      Matcher m=Pattern.compile("Physical size: (\\d+)x(\\d+)").matcher(out);
      if(!m.find())m=Pattern.compile("(\\d+)x(\\d+)").matcher(out);
      if(!m.find())throw new Exception("Không đọc được độ phân giải: "+out);
      physicalW=Integer.parseInt(m.group(1));physicalH=Integer.parseInt(m.group(2));
      runOnUiThread(()->{status.setText("Shizuku: đã kết nối");resolution.setText("Độ phân giải gốc: "+physicalW+" × "+physicalH);});
    }catch(Exception e){runOnUiThread(()->{status.setText("Lỗi: "+e.getMessage());});}}).start();
  }
  void setScale(int percent){
    if(!allowed()){requestAccess();return;}
    if(physicalW==0||physicalH==0){refreshDisplay();toast("Đang đọc độ phân giải, thử lại sau");return;}
    int w=Math.max(320,(physicalW*percent/100)/2*2),h=Math.max(480,(physicalH*percent/100)/2*2);
    new Thread(()->{try{String out=shell("wm size "+w+"x"+h);runOnUiThread(()->{resolution.setText("Đang dùng: "+w+" × "+h+" ("+percent+"%)");toast("Đã áp dụng độ phân giải "+percent+"%. Nếu giao diện bất thường, nhấn Khôi phục.");});}
      catch(Exception e){runOnUiThread(()->toast("Không áp dụng được: "+e.getMessage()));}}).start();
  }
  void resetScale(){
    if(!allowed()){requestAccess();return;}
    new Thread(()->{try{shell("wm size reset");runOnUiThread(()->{resolution.setText("Đã khôi phục độ phân giải mặc định");toast("Đã khôi phục. Nếu chưa đúng, khởi động lại máy.");});}
      catch(Exception e){runOnUiThread(()->toast("Khôi phục lỗi: "+e.getMessage()));}}).start();
  }
  @Override public void onCreate(Bundle b){super.onCreate(b);Shizuku.addRequestPermissionResultListener(permissionListener);build();}
  @Override protected void onDestroy(){Shizuku.removeRequestPermissionResultListener(permissionListener);super.onDestroy();}
  void build(){
    ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(bg);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(24),dp(16),dp(24));scroll.addView(root);setContentView(scroll);
    TextView title=label("HOANG GRAPHICS",22,Color.WHITE);title.setTypeface(null,Typeface.BOLD);root.addView(title);root.addView(label("OPTIMIZER • ANDROID 0.2 ALPHA",11,accent));space(root,18);
    LinearLayout c=card();c.addView(label("Giảm độ phân giải màn hình",17,Color.WHITE));space(c,6);c.addView(label("Tính năng thực tế: yêu cầu Shizuku để thay đổi độ phân giải hiển thị toàn hệ thống. Game có thể render ít pixel hơn, giảm tải GPU trên một số máy. Không chỉnh LOD hoặc texture bên trong game.",12,muted));space(c,10);
    resolution=label("Chưa đọc độ phân giải",14,Color.WHITE);c.addView(resolution);status=label("Shizuku: chưa kiểm tra",12,muted);c.addView(status);space(c,10);
    button(c,"1 • Kết nối / cấp quyền Shizuku",()->requestAccess());space(c,8);
    button(c,"Giảm nhẹ • 90%",()->setScale(90));space(c,6);
    button(c,"Cân bằng • 80%",()->setScale(80));space(c,6);
    button(c,"Mạnh • 70%",()->setScale(70));space(c,6);
    button(c,"Rất thấp • 60%",()->new AlertDialog.Builder(this).setTitle("Xác nhận giảm mạnh").setMessage("Màn hình có thể mờ và giao diện có thể nhỏ hoặc lệch. Bạn có thể khôi phục ngay trong ứng dụng. Tiếp tục?").setPositiveButton("Áp dụng 60%",(d,w)->setScale(60)).setNegativeButton("Hủy",null).show());space(c,6);
    button(c,"Khôi phục độ phân giải mặc định",()->new AlertDialog.Builder(this).setTitle("Khôi phục?").setMessage("Đưa kích thước màn hình về mặc định của Android.").setPositiveButton("Khôi phục",(d,w)->resetScale()).setNegativeButton("Hủy",null).show());
    c=card();c.addView(label("Lưu ý quan trọng",15,Color.WHITE));c.addView(label("• Cần cài và khởi động Shizuku. Android 11 trở lên có thể khởi động bằng Wireless debugging, không cần PC.\n• Thay đổi này áp dụng toàn hệ thống, không chỉ riêng game.\n• FPS không được đảm bảo tăng; một số game tự render ở độ phân giải riêng.\n• Không xóa cây, nhà hoặc vật thể xa. Muốn có LOD/texture phải hỗ trợ theo từng game.\n• Dùng nút Khôi phục nếu chữ hoặc giao diện bị nhỏ/mờ.",12,muted));
  }
}

package io.github.test2049micro.dotsboost;
import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import android.view.*;
public class Main extends Activity{
 LinearLayout col;TextView state,value;Button toggle;
 Handler h=new Handler(Looper.getMainLooper());
 TextView text(String s,int size){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(0,20,0,20);col.addView(t);return t;
 }
 Button button(String s,View.OnClickListener action){
  Button b=new Button(this);b.setText(s);b.setOnClickListener(action);col.addView(b);return b;
 }
 void set(int mb){
  getSharedPreferences("settings",0).edit().putInt("mb",Math.max(50,Math.min(900,mb))).apply();
  value.setText("目标增益  "+Boost.db(Boost.gain(this)));
  if(Boost.running)startService(new Intent(this,Boost.class));
 }
 final Runnable refresh=this::update; void update(){
  String s=Boost.status;
  if(!state.getText().toString().equals(s))state.setText(s);
  String label=Boost.running?"停止增强":"启动增强";
  if(!toggle.getText().toString().equals(label))toggle.setText(label);
  h.postDelayed(refresh,700);
 }
 public void onCreate(Bundle b){
  super.onCreate(b);ScrollView scroll=new ScrollView(this);col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
  int m=(int)(24*getResources().getDisplayMetrics().density);col.setPadding(m,m,m,m);scroll.addView(col);setContentView(scroll);
  text("Dots 外放增强",28).setAccessibilityHeading(true);
  text("仅增强 ChatGPT 的语音通话。使用听筒或耳机时暂停。",17);
  state=text("",18);state.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  toggle=button("启动增强",v->{
   Intent i=new Intent(this,Boost.class);
   if(Boost.running)stopService(i);
   else if(checkSelfPermission("android.permission.DUMP")!=0)Boost.status="需要先通过电脑授予系统诊断权限";
   else startForegroundService(i);
  });
  value=text("目标增益  "+Boost.db(Boost.gain(this)),23);value.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  button("降低 0.5 分贝",v->set(Boost.gain(this)-50));
  button("提高 0.5 分贝",v->set(Boost.gain(this)+50));
  button("恢复默认值 +4.5 分贝",v->set(450));
  text("范围为 +0.5 至 +9 分贝。若声音刺耳或失真，请降低增益。手机重启后需手动启动。",16);
  text("仅在本机读取音频会话状态，不录音、不联网。",15);
  button("关于与开源许可",v->{
   try(java.io.InputStream in=getAssets().open("NOTICE.txt")){
    String notice=new java.util.Scanner(in,"UTF-8").useDelimiter("\\A").next();
    new AlertDialog.Builder(this).setTitle("Dots 外放增强 · 1.0.0-beta.1")
     .setMessage(notice).setPositiveButton("关闭",null).show();
   }catch(java.io.IOException e){Toast.makeText(this,"无法打开许可文件",Toast.LENGTH_SHORT).show();}
  });
 }
 protected void onResume(){super.onResume();h.post(refresh);}
 protected void onPause(){h.removeCallbacks(refresh);super.onPause();}
}

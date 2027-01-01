package io.github.test2049micro.dotsboost;
import android.app.*;
import android.content.*;
import android.media.*;
import android.media.audiofx.LoudnessEnhancer;
import android.os.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.List;

// Adapted from Something v1.2, MIT. See LICENSE.
public class Boost extends Service {
 static volatile String status="已停止";
 static volatile boolean running;
 static int gain(Context c){return Math.max(50,Math.min(900,c.getSharedPreferences("settings",0).getInt("mb",450)));}
 static String db(int mb){return "+"+(mb/100.0)+" 分贝";}
 AudioManager audio;
 HandlerThread thread;
 Handler worker;
 int uid,session;
 LoudnessEnhancer fx;
 volatile boolean closed;
 final Runnable scan=this::scan;
 final AudioManager.OnCommunicationDeviceChangedListener route=d->{release();schedule(100);};
 final AudioManager.OnModeChangedListener mode=m->{release();schedule(100);};
 final Watch playback=new Watch(this);
 static final class Watch extends AudioManager.AudioPlaybackCallback {
  final Boost owner; Watch(Boost b){owner=b;}
  public void onPlaybackConfigChanged(List<AudioPlaybackConfiguration> c){owner.schedule(0);}
 };
 void schedule(long ms){if(!closed){worker.removeCallbacks(scan);worker.postDelayed(scan,ms);}}
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){
  audio=getSystemService(AudioManager.class);
  thread=new HandlerThread("voice-filter");thread.start();worker=new Handler(thread.getLooper());
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("voice","外放增强",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
  startForeground(1,new Notification.Builder(this,"voice").setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
   .setContentTitle("Dots 外放增强").setContentText("仅监测 ChatGPT 语音，点按调节或停止").setContentIntent(open).setOngoing(true).build());
  audio.addOnCommunicationDeviceChangedListener(worker::post,route);
  audio.addOnModeChangedListener(worker::post,mode);
  audio.registerAudioPlaybackCallback(playback,worker);
  running=true;
 }
 public int onStartCommand(Intent intent,int flags,int id){

  schedule(0);return START_NOT_STICKY;
 }
 int port(){
  if(audio.getMode()!=AudioManager.MODE_IN_COMMUNICATION)return 0;
  AudioDeviceInfo d=audio.getCommunicationDevice();
  return d!=null && d.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER?d.getId():0;
 }
 void release(){if(fx!=null){fx.release();fx=null;}session=0;}
 Filter read(int p)throws Exception{
  Filter f=new Filter();
  ProcessBuilder b=new ProcessBuilder("/system/bin/dumpsys","-t","2","audio");
  java.lang.Process proc=b.redirectErrorStream(true).start();
  try(BufferedReader r=new BufferedReader(new InputStreamReader(proc.getInputStream()))){
   String s;while((s=r.readLine())!=null)f.add(s,uid,p);
   if(!proc.waitFor(500,TimeUnit.MILLISECONDS)||proc.exitValue()!=0||!f.readable)throw new IOException();
  }finally{proc.destroy();}
  return f;
 }
 boolean checked;
 void scan(){
  if(closed)return;
  long delay=3000;
  try{
   uid=getPackageManager().getPackageUid("com.openai.chatgpt",0);
   int p=port();
   if(p==0){
    release();
    if(!checked){read(0);checked=true;}
    status="等待 ChatGPT 使用手机外放通话";
    return;
   }
   delay=600;
   Filter f=read(p);checked=true;int id=f.pick();
   if(closed||id==0||port()!=p){release();status="等待符合条件的语音播放";return;}
   if(session!=id){release();fx=new LoudnessEnhancer(id);session=id;}
   int mb=gain(this);
   if(!fx.hasControl())throw new IllegalStateException();
   fx.setTargetGain(mb);
   if(fx.setEnabled(true)!=0||!fx.getEnabled()||Math.round(fx.getTargetGain())!=mb)throw new IllegalStateException();
   status="正在增强 ChatGPT 外放，"+db(mb);
  }catch(Exception e){release();checked=false;status="增强未生效，"+e.getClass().getSimpleName();}
  finally{schedule(delay);}
 }
 protected void dump(FileDescriptor fd,PrintWriter out,String[] args){out.println("DotsBoost "+status+" configured="+gain(this)+" checked="+checked+" attached="+(session>0));}
 public void onDestroy(){
  closed=true;running=false;
  audio.unregisterAudioPlaybackCallback(playback);audio.removeOnModeChangedListener(mode);audio.removeOnCommunicationDeviceChangedListener(route);
  worker.removeCallbacksAndMessages(null);worker.post(()->{release();status="已停止";thread.quitSafely();});
  super.onDestroy();
 }
}

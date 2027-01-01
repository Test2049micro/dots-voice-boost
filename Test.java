package io.github.test2049micro.dotsboost;
class Test {
 public static void main(String[] args){
 String a="AudioPlaybackConfiguration piid:1 deviceIds:[3] type:android.media.AudioTrack u/pid:123/321 state:started attr:AudioAttributes: usage=USAGE_VOICE_COMMUNICATION content=CONTENT_TYPE_SPEECH flags=0 sessionId:77 mutedState:none end";
 String[] tests={a,a.replace("[3]","[2]"),a.replace("[3]","[16]"),a.replace("[3]","[3, 16]"),a.replace("123","1234"),a.replace("started","paused"),a.replace("started","stopped"),a.replace("VOICE_COMMUNICATION","MEDIA"),a.replace("77","0"),a.replace("none","streamVolume"),"",a.replace("SPEECH","MUSIC")};
 for(int i=0;i<tests.length;i++){Filter f=new Filter();f.add(tests[i],123,3);if(f.pick()!=(i==0?77:0))throw new AssertionError(i);}
 Filter f=new Filter(); f.add(a,123,3);f.add(tests[4],123,3);if(f.pick()!=0)throw new AssertionError();
 System.out.println("13 filter checks passed");
 }
}

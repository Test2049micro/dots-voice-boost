package io.github.test2049micro.dotsboost;
import java.util.*;
import java.util.regex.*;
final class Filter {
 static final Pattern SESSION=Pattern.compile(" sessionId:([1-9][0-9]*) ");
 final Set<Integer> good=new HashSet<>(), bad=new HashSet<>();
 boolean readable;
 void add(String line,int uid,int port) {
  if(!line.contains("AudioPlaybackConfiguration piid:")) return;
  readable=true;
  Matcher m=SESSION.matcher(line);
  if(!m.find())return;
  int id=Integer.parseInt(m.group(1));
  if(port>0 && uid>0 && line.contains(" u/pid:"+uid+"/") &&
    line.contains(" deviceIds:["+port+"] ") && line.contains(" state:started ") &&
    line.contains(" usage=USAGE_VOICE_COMMUNICATION ") &&
    line.contains(" content=CONTENT_TYPE_SPEECH ") && line.contains(" mutedState:none ")) good.add(id);
  else bad.add(id);
 }
 int pick(){good.removeAll(bad);return good.size()==1?good.iterator().next():0;}
}

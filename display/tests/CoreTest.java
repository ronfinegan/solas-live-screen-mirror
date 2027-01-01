import ie.solaslive.display.*;
import java.util.*;
public class CoreTest {
 public static void main(String[] args) {
  check(PlaylistRules.supported("WELCOME.JPG")); check(!PlaylistRules.supported("payload.apk"));
  check(!PlaylistRules.supported("video.mp4.exe")); check(PlaylistRules.video("a.MP4"));
  check(PlaylistRules.seconds(-10)==3); check(PlaylistRules.seconds(900)==120);
  check(PlaylistRules.ordered(Arrays.asList("02.mp4","x.txt","01.png")).equals(Arrays.asList("01.png","02.mp4")));
  check(!PlaylistRules.cloudAllowed(false,100,1)); check(!PlaylistRules.cloudAllowed(true,100,100));
  check(PlaylistRules.cloudAllowed(true,100,99));
  List<CloudContracts.Item> remote=Arrays.asList(new CloudContracts.Item("keep","image.png","v2",5));
  check(CloudContracts.obsolete(new HashSet<>(Arrays.asList("keep","remove")),remote).equals(Collections.singleton("remove")));
  System.out.println("Core tests passed: formats, ordering, duration, entitlement expiry, reconciliation.");
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
}

package ie.solaslive.display;
import java.util.*;
/** Pure playlist rules shared by local import and future cloud synchronisation. */
public final class PlaylistRules {
    public static boolean supported(String name) {
        String n=name.toLowerCase(Locale.ROOT);
        return n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".mp4");
    }
    public static boolean video(String name) { return name.toLowerCase(Locale.ROOT).endsWith(".mp4"); }
    public static int seconds(int n) { return Math.max(3, Math.min(120,n)); }
    public static List<String> ordered(Collection<String> names) {
        List<String> result=new ArrayList<>();
        for(String n:names) if(supported(n)) result.add(n);
        result.sort(String.CASE_INSENSITIVE_ORDER); return result;
    }
    public static boolean cloudAllowed(boolean verified, long expires, long now) { return verified && expires>now; }
    private PlaylistRules() {}
}

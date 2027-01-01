package ie.solaslive.display;
import java.util.*;
/** Provider-neutral model. No credentials or paid bypass are embedded in the application. */
public final class CloudContracts {
 public enum Provider { MICROSOFT_365, GOOGLE_DRIVE }
 public static final class Item {
  public final String id,name,revision; public final long size;
  public Item(String id,String name,String revision,long size){this.id=id;this.name=name;this.revision=revision;this.size=size;}
 }
 public interface FolderSource {
  List<Item> list(String folderId) throws Exception;
  java.io.InputStream download(Item item) throws Exception;
 }
 /** Compute changes only after ALL provider pages have been fetched successfully. */
 public static Set<String> obsolete(Set<String> cached, List<Item> completeRemoteListing) {
  Set<String> old=new HashSet<>(cached); for(Item item:completeRemoteListing) old.remove(item.id); return old;
 }
 private CloudContracts(){}
}

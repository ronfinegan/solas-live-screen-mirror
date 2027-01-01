package ie.solaslive.display;
import org.json.*;
import java.io.*;
import java.util.*;
/** Adapter foundation; not enabled in preview UI. Caller supplies a current delegated access token. */
public final class MicrosoftFolderSource implements CloudContracts.FolderSource {
 private final String token,drive;private final Map<String,String> links=new HashMap<>();
 public MicrosoftFolderSource(String token,String drive){this.token=token;this.drive=drive;}
 public List<CloudContracts.Item> list(String folder)throws Exception{
  ArrayList<CloudContracts.Item> result=new ArrayList<>();Map<String,String> staged=new HashMap<>();
  String url="https://graph.microsoft.com/v1.0/drives/"+CloudHttp.part(drive)+"/items/"+CloudHttp.part(folder)+"/children?$top=200";
  int pages=0;while(url!=null){if(++pages>100)throw new IOException("Folder is too large");JSONObject page=CloudHttp.get(url,token,"graph.microsoft.com");JSONArray values=page.getJSONArray("value");for(int i=0;i<values.length();i++){JSONObject j=values.getJSONObject(i);String name=j.getString("name");if(j.has("file")&&PlaylistRules.supported(name)){String id=j.getString("id");result.add(new CloudContracts.Item(id,name,j.optString("eTag"),j.optLong("size")));staged.put(id,j.optString("@microsoft.graph.downloadUrl"));}}url=page.optString("@odata.nextLink",null);}
  links.clear();links.putAll(staged);return result;
 }
 public InputStream download(CloudContracts.Item item)throws Exception{
  // Refresh metadata to avoid an expired preauthenticated URL; never send the Graph bearer to a CDN.
  JSONObject metadata=CloudHttp.get("https://graph.microsoft.com/v1.0/drives/"+CloudHttp.part(drive)+"/items/"+CloudHttp.part(item.id),token,"graph.microsoft.com");
  return CloudHttp.media(metadata.getString("@microsoft.graph.downloadUrl"),null,null);
 }
}

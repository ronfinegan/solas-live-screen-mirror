package ie.solaslive.display;
import org.json.*;
import java.io.*;
import java.util.*;
/** Adapter foundation; requires separately authorised Drive read access. Not wired to preview UI. */
public final class GoogleFolderSource implements CloudContracts.FolderSource {
 private final String token;
 public GoogleFolderSource(String token){this.token=token;}
 public List<CloudContracts.Item> list(String folder)throws Exception{
  if(!folder.matches("[A-Za-z0-9_-]+"))throw new IllegalArgumentException("Invalid folder ID");
  ArrayList<CloudContracts.Item> result=new ArrayList<>();String pageToken=null;int pages=0;
  do{if(++pages>100)throw new IOException("Folder is too large");String url="https://www.googleapis.com/drive/v3/files?q="+CloudHttp.part("'"+folder+"' in parents and trashed = false")+"&fields=nextPageToken,files(id,name,size,md5Checksum,mimeType)&pageSize=1000&supportsAllDrives=true&includeItemsFromAllDrives=true";
   if(pageToken!=null)url+="&pageToken="+CloudHttp.part(pageToken);
   JSONObject page=CloudHttp.get(url,token,"www.googleapis.com");JSONArray files=page.getJSONArray("files");for(int i=0;i<files.length();i++){JSONObject j=files.getJSONObject(i);String name=j.getString("name");if(PlaylistRules.supported(name)&&!j.optString("mimeType").startsWith("application/vnd.google-apps."))result.add(new CloudContracts.Item(j.getString("id"),name,j.optString("md5Checksum"),j.optLong("size")));}pageToken=page.optString("nextPageToken",null);
  }while(pageToken!=null);return result;
 }
 public InputStream download(CloudContracts.Item item)throws Exception{return CloudHttp.media("https://www.googleapis.com/drive/v3/files/"+CloudHttp.part(item.id)+"?alt=media&supportsAllDrives=true",token,"www.googleapis.com");}
}

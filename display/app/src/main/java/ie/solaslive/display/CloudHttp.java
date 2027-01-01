package ie.solaslive.display;
import org.json.*;
import java.io.*;
import java.net.*;
/** HTTPS-only calls; bearer tokens are sent only to the provider API origin. */
public final class CloudHttp {
 public static JSONObject get(String address,String token,String allowedHost)throws Exception {
  URL url=new URL(address);
  if(!"https".equals(url.getProtocol())||!allowedHost.equals(url.getHost())||url.getUserInfo()!=null||(url.getPort()!=-1&&url.getPort()!=443))throw new SecurityException("Unexpected API origin");
  HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setRequestProperty("Authorization","Bearer "+token);
  try {if(c.getResponseCode()!=200)throw new IOException("Cloud request failed: "+c.getResponseCode());try(InputStream in=c.getInputStream()){return new JSONObject(read(in));}}finally{c.disconnect();}
 }
 public static String read(InputStream in)throws Exception {ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>5*1024*1024)throw new IOException("Response too large");out.write(b,0,n);}return out.toString("UTF-8");}
 public static String part(String id)throws Exception{return URLEncoder.encode(id,"UTF-8").replace("+","%20");}
 /** Return an owned stream; close disconnects its underlying connection. No bearer on preauthenticated Microsoft download URLs. */
 public static InputStream media(String address,String token,String allowedHost)throws Exception {
  URL u=new URL(address);if(!"https".equals(u.getProtocol())||u.getUserInfo()!=null||(u.getPort()!=-1&&u.getPort()!=443))throw new SecurityException("HTTPS required");
  if(token!=null&&!u.getHost().equals(allowedHost))throw new SecurityException("Unexpected token destination");
  HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(30000);if(token!=null)c.setRequestProperty("Authorization","Bearer "+token);
  if(c.getResponseCode()!=200){c.disconnect();throw new IOException("Download failed");}
  return new FilterInputStream(c.getInputStream()){@Override public void close()throws IOException{try{super.close();}finally{c.disconnect();}}};
 }
 private CloudHttp(){}
}

package ie.solaslive.display;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/** First installable Free preview. Cloud purchase/login stays unavailable until configured. */
public class MainActivity extends Activity {
 private static final int NAVY=0xff0b1424, CARD=0xff13223a, GOLD=0xffe0ae2a, WHITE=0xfff4f7fc, MUTED=0xffa6b4c7, IMPORT=81;
 private static final long FILE_LIMIT=200L*1024*1024, CACHE_LIMIT=500L*1024*1024;
 private final Handler ui=new Handler(Looper.getMainLooper());
 private final ExecutorService io=Executors.newSingleThreadExecutor();
 private final ArrayList<Media> playlist=new ArrayList<>();
 private android.content.SharedPreferences prefs;
 private LinearLayout root,body; private TextView status;
 private FrameLayout stage; private ImageView image; private VideoView video;
 private boolean playing=false, busy=false; private int position=0, failed=0, generation=0; private Bitmap bitmap;
 private String notice="Local playback is ready. Cloud sync is in development.";
 private static class Media { String name,path; Media(String n,String p){name=n;path=p;} }
 @Override public void onCreate(Bundle state){super.onCreate(state);prefs=getSharedPreferences("display",MODE_PRIVATE);load();home();}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView text(String value,int sp,int color){TextView v=new TextView(this);v.setText(value);v.setTextSize(sp);v.setTextColor(color);v.setPadding(0,0,0,dp(9));return v;}
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private void section(String heading,String desc){body.addView(text(heading,27,WHITE));body.addView(text(desc,15,MUTED));}
 private Button button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setTextSize(15);b.setAllCaps(false);b.setMinHeight(dp(48));b.setPadding(dp(16),dp(8),dp(16),dp(8));b.setTextColor(new ColorStateList(new int[][]{new int[]{android.R.attr.state_focused},new int[]{}},new int[]{NAVY,WHITE}));
  android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();
  GradientDrawable focus=new GradientDrawable();focus.setColor(GOLD);focus.setCornerRadius(dp(9));bg.addState(new int[]{android.R.attr.state_focused},focus);
  GradientDrawable normal=new GradientDrawable();normal.setColor(CARD);normal.setStroke(dp(1),0xff33445e);normal.setCornerRadius(dp(9));bg.addState(new int[]{},normal);b.setBackground(bg);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);b.setLayoutParams(lp);b.setOnClickListener(v->action.run());return b;
 }
 private void shell(String active){
  root=new LinearLayout(this);root.setOrientation(LinearLayout.HORIZONTAL);root.setBackgroundColor(NAVY);root.setPadding(dp(34),dp(26),dp(34),dp(22));setContentView(root);
  LinearLayout rail=column();rail.setPadding(0,0,dp(28),0);root.addView(rail,new LinearLayout.LayoutParams(dp(210),-1));
  ImageView logo=new ImageView(this);logo.setImageResource(ie.solaslive.display.R.drawable.solas_icon);logo.setContentDescription("Solas Live circuit S logo");rail.addView(logo,new LinearLayout.LayoutParams(dp(54),dp(54)));
  rail.addView(text("SOLAS LIVE",21,GOLD));rail.addView(text("DISPLAY  /  FREE",11,MUTED));
  rail.addView(button("Overview",()->home()));rail.addView(button("My playlist",()->library()));rail.addView(button("Display settings",()->settings()));rail.addView(button("Explore Pro",()->plans()));
  TextView version=text("0.1.0 preview\nsolaslive.ie",11,MUTED);LinearLayout.LayoutParams vl=new LinearLayout.LayoutParams(-1,0,1);rail.addView(new View(this),vl);rail.addView(version);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(0,-1,1));body=column();scroll.addView(body);getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
 }
 private void home(){if(playing)return;shell("home");section("Your content. On your screen.","Simple signage, made for your team.");
  LinearLayout hero=column();hero.setPadding(dp(20),dp(16),dp(20),dp(12));hero.setBackgroundColor(CARD);body.addView(hero);
  hero.addView(text(prefs.getString("screen","My Solas screen"),23,WHITE));hero.addView(text(playlist.size()+" items saved for offline playback",14,MUTED));
  hero.addView(button(playlist.isEmpty()?"Play a sample playlist":"Start display",()->{if(playlist.isEmpty())demo();else startPlayback();}));
  body.addView(text("",8,MUTED));body.addView(button("Add images or videos",()->importMenu()));
  status=text(notice,13,MUTED);body.addView(status);
  body.addView(text("PRO  •  Cloud folder sync",19,GOLD));body.addView(text("Microsoft 365 / OneDrive / SharePoint and Google Drive.\nPaid integration is not active in this preview.",14,MUTED));
  body.addView(button("See Free and Pro",()->plans()));
 }
 private void library(){shell("library");section("My playlist", "Files play in filename order. Use 01, 02, 03 to control the sequence.");body.addView(button("Add media",()->importMenu()));
  if(playlist.isEmpty())body.addView(text("No media yet. Add a file or try the sample playlist.",17,MUTED));
  for(Media m:new ArrayList<>(playlist))body.addView(button((PlaylistRules.video(m.name)?"VIDEO   ":"IMAGE   ")+m.name,()->new AlertDialog.Builder(this).setTitle(m.name).setItems(new String[]{"Remove from this screen","Cancel"},(d,which)->{if(which==0&&!busy){playlist.remove(m);new File(m.path).delete();save();library();}}).show()));
 }
 private void settings(){shell("settings");section("Display settings","Each TV can have its own screen name and playlist.");
  body.addView(button("Screen name: "+prefs.getString("screen","My Solas screen"),()->input("Screen name","Example: Dundalk TV 1",prefs.getString("screen","My Solas screen"),s->{if(!s.trim().isEmpty())prefs.edit().putString("screen",s.trim()).apply();settings();})));
  body.addView(button("Images: "+prefs.getInt("seconds",10)+" seconds each",()->new AlertDialog.Builder(this).setTitle("Image duration").setItems(new String[]{"5 seconds","10 seconds","15 seconds","30 seconds","60 seconds"},(d,n)->{prefs.edit().putInt("seconds",new int[]{5,10,15,30,60}[n]).apply();settings();}).show()));
  body.addView(button("Video audio: "+(prefs.getBoolean("audio",false)?"On":"Muted"),()->{prefs.edit().putBoolean("audio",!prefs.getBoolean("audio",false)).apply();settings();}));
  body.addView(text("Images and videos keep their proportions.\nDuring playback: Menu or Back opens the app; Left / Right changes the item.\nPower the player from its mains adapter. Automatic launch after a reboot is not included in this preview.",14,MUTED));
  body.addView(button("Privacy and app information",()->privacy()));
 }
 private void plans(){shell("plans");section("Choose how you display","Free local playlists now. Pro cloud sync is the next release.");
  body.addView(text("FREE  /  Local display",22,GOLD));body.addView(text("• Import JPG, PNG and MP4 files\n• Keep content on the player for offline use\n• Set image duration and video audio\n• Name each screen and use the Fire TV remote",15,WHITE));
  body.addView(text("PRO  /  Connected display",22,GOLD));body.addView(text("• Planned: Microsoft 365 / OneDrive / SharePoint folder sync\n• Planned: Google Drive folder sync\n• Planned: automatic refresh and offline cloud cache\n• Planned: purchase and restore through Amazon",15,WHITE));
  body.addView(button("Microsoft 365 setup status",()->provider("Microsoft 365")));
  body.addView(button("Google Drive setup status",()->provider("Google Drive")));
  body.addView(text("No payment is taken in this preview. Pro pricing and purchase will appear after Amazon product setup and cloud verification.",13,MUTED));
 }
 private void provider(String name){new AlertDialog.Builder(this).setTitle(name+" • Pro").setMessage("This preview does not connect to your account. Cloud sign-in, verified paid access and folder sync must be configured and tested before Pro is released. Free playback works without a cloud account.").setPositiveButton("Got it",null).show();}
 private void privacy(){new AlertDialog.Builder(this).setTitle("Your content stays on this player").setMessage("Preview 0.1.0 stores imported files and settings on this device. Manual HTTPS downloads contact the address you enter. No analytics, advertising, cloud sign-in or billing is active. Remove a playlist item to delete its local copy. Uninstalling clears app data. Support: info@solaslive.ie. Source and licence: github.com/ronfinegan/solas-live-screen-mirror (display directory). This preview follows the repository GPL-3.0 licence.").setPositiveButton("Close",null).show();}
 private interface Answer {void accept(String s);}
 private void input(String title,String hint,String value,Answer callback){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setText(value);e.setTextColor(WHITE);e.setPadding(dp(20),dp(12),dp(20),dp(12));new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("Save",(d,n)->callback.accept(e.getText().toString())).setNegativeButton("Cancel",null).show();}
 private void importMenu(){if(busy){toast("An import is already running");return;}new AlertDialog.Builder(this).setTitle("Add content").setItems(new String[]{"Choose files on this device / USB","Download one HTTPS media file","Load sample playlist","Cancel"},(d,n)->{if(n==0)chooseFiles();else if(n==1)input("Media download","https://example.com/welcome.png","",this::download);else if(n==2)demo();}).show();}
 private void chooseFiles(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/jpeg","image/png","video/mp4"});i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,IMPORT);}catch(ActivityNotFoundException e){toast("This player has no file picker. Use an HTTPS media link or the sample playlist.");}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=IMPORT||result!=RESULT_OK||data==null)return;ArrayList<Uri> uris=new ArrayList<>();if(data.getClipData()!=null){for(int n=0;n<data.getClipData().getItemCount();n++)uris.add(data.getClipData().getItemAt(n).getUri());}else if(data.getData()!=null)uris.add(data.getData());
  if(uris.size()>50){toast("Import up to 50 files at once");return;}busy=true;notice="Importing files…";home();io.execute(()->{int added=0;String error="";for(Uri u:uris){try{String name="";try(android.database.Cursor c=getContentResolver().query(u,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst())name=c.getString(0);}if(!PlaylistRules.supported(name))continue;
    try(InputStream in=getContentResolver().openInputStream(u)){Media m=copy(in,name);synchronized(playlist){playlist.add(m);}added++;}
   }catch(Exception e){error=" Some files could not be imported (format, space or access).";}}final String message=added+" files imported."+error;ui.post(()->{busy=false;sort();save();notice=message;home();});});}
 private long diskUsage(){long total=0;File[] fs=new File(getFilesDir(),"media").listFiles();if(fs!=null)for(File f:fs)total+=f.length();return total;}
 private Media copy(InputStream in,String name)throws Exception{if(in==null)throw new IOException("No file data");File dir=new File(getFilesDir(),"media");dir.mkdirs();File target=new File(dir,UUID.randomUUID()+ (PlaylistRules.video(name)?".mp4":".img"));File part=new File(target+".part");long available=Math.min(FILE_LIMIT,CACHE_LIMIT-diskUsage());if(available<=0)throw new IOException("Cache is full");
  try{try(OutputStream out=new FileOutputStream(part)){byte[] bytes=new byte[32768];int n;long size=0;while((n=in.read(bytes))!=-1){size+=n;if(size>available)throw new IOException("File exceeds storage allowance");out.write(bytes,0,n);}}if(!part.renameTo(target))throw new IOException("Cannot save file");return new Media(name,target.getAbsolutePath());}finally{part.delete();}}
 private void download(String value){if(busy)return;final URL url;try{url=new URL(value.trim());if(!url.getProtocol().equals("https")||url.getUserInfo()!=null)throw new Exception();String name=Uri.parse(url.toString()).getLastPathSegment();if(name==null||!PlaylistRules.supported(name))throw new Exception();}catch(Exception e){toast("Enter an HTTPS URL ending in .jpg, .png or .mp4");return;}
  busy=true;notice="Downloading media…";home();io.execute(()->{String error=null;Media m=null;try{HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(20000);try{if(c.getResponseCode()!=200)throw new IOException("Direct link required");try(InputStream in=c.getInputStream()){m=copy(in,Uri.parse(url.toString()).getLastPathSegment());}}finally{c.disconnect();}}catch(Exception e){error="Download failed. Use a direct HTTPS file link; check network and available storage.";}final Media done=m;final String fail=error;ui.post(()->{busy=false;if(done!=null){playlist.add(done);sort();save();notice="Media downloaded and saved offline.";}else notice=fail;home();});});}
 private void demo(){if(busy)return;busy=true;notice="Preparing sample content…";home();io.execute(()->{ArrayList<Media> items=new ArrayList<>();try{for(String name:new String[]{"01-welcome.png","02-share-your-message.png","03-ready-to-display.png"})try(InputStream in=getAssets().open(name)){items.add(copy(in,name));}ui.post(()->{playlist.addAll(items);sort();save();busy=false;notice="Sample playlist ready.";startPlayback();});}catch(Exception e){for(Media m:items)new File(m.path).delete();ui.post(()->{busy=false;notice="Not enough space to load samples.";home();});}});}
 private void sort(){synchronized(playlist){playlist.sort((a,b)->String.CASE_INSENSITIVE_ORDER.compare(a.name,b.name));}}
 private void save(){try{JSONArray a=new JSONArray();synchronized(playlist){for(Media m:playlist){JSONObject j=new JSONObject();j.put("name",m.name);j.put("path",new File(m.path).getName());a.put(j);}}prefs.edit().putString("playlist",a.toString()).apply();}catch(JSONException ignored){toast("Could not save playlist");}}
 private void load(){try{JSONArray a=new JSONArray(prefs.getString("playlist","[]"));File dir=new File(getFilesDir(),"media");for(int i=0;i<a.length();i++){JSONObject j=a.getJSONObject(i);File f=new File(dir,j.getString("path"));if(f.getCanonicalPath().startsWith(dir.getCanonicalPath()+File.separator)&&f.isFile())playlist.add(new Media(j.getString("name"),f.getAbsolutePath()));}}catch(Exception ignored){notice="Saved playlist could not be loaded.";}}
 private void startPlayback(){if(playlist.isEmpty())return;playing=true;failed=0;stage=new FrameLayout(this);stage.setBackgroundColor(0xff000000);image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);video=new VideoView(this);stage.addView(image,new FrameLayout.LayoutParams(-1,-1));stage.addView(video,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));setContentView(stage);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);showItem();}
 private void showItem(){if(!playing)return;ui.removeCallbacks(advance);video.stopPlayback();if(bitmap!=null){image.setImageDrawable(null);bitmap.recycle();bitmap=null;}position=(position+playlist.size())%playlist.size();Media m=playlist.get(position);final int current=++generation;
  if(PlaylistRules.video(m.name)){image.setVisibility(View.GONE);video.setVisibility(View.VISIBLE);video.setOnPreparedListener(mp->{if(current!=generation||!playing)return;failed=0;mp.setVolume(prefs.getBoolean("audio",false)?1:0,prefs.getBoolean("audio",false)?1:0);video.start();});video.setOnCompletionListener(mp->{if(playing&&generation==current)next(1);});video.setOnErrorListener((mp,a,b)->{if(playing&&generation==current)skipFailed();return true;});video.setVideoURI(Uri.fromFile(new File(m.path)));}
  else{video.setVisibility(View.GONE);image.setVisibility(View.VISIBLE);io.execute(()->{BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeFile(m.path,options);options.inSampleSize=1;while(options.outWidth/options.inSampleSize>1920||options.outHeight/options.inSampleSize>1080)options.inSampleSize*=2;options.inJustDecodeBounds=false;Bitmap loaded=null;try{loaded=BitmapFactory.decodeFile(m.path,options);}catch(OutOfMemoryError ignored){}final Bitmap result=loaded;ui.post(()->{if(!playing||generation!=current){if(result!=null)result.recycle();return;}if(result==null){skipFailed();return;}bitmap=result;image.setImageBitmap(result);failed=0;ui.postDelayed(advance,PlaylistRules.seconds(prefs.getInt("seconds",10))*1000L);});});}}
 private final Runnable advance=()->next(1);
 private void skipFailed(){failed++;if(failed>=playlist.size()){stopPlayback();notice="No playable files. Check image format and MP4 encoding.";home();return;}ui.postDelayed(advance,1000);}
 private void next(int delta){if(playing){position+=delta;showItem();}}
 private void stopPlayback(){playing=false;generation++;ui.removeCallbacksAndMessages(null);if(video!=null)video.stopPlayback();if(bitmap!=null){image.setImageDrawable(null);bitmap.recycle();bitmap=null;}getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
 @Override public boolean onKeyDown(int key,KeyEvent e){if(playing){if(key==KeyEvent.KEYCODE_BACK||key==KeyEvent.KEYCODE_MENU){stopPlayback();home();return true;}if(key==KeyEvent.KEYCODE_DPAD_RIGHT){next(1);return true;}if(key==KeyEvent.KEYCODE_DPAD_LEFT){next(-1);return true;}}return super.onKeyDown(key,e);}
 @Override public void onBackPressed(){if(playing){stopPlayback();home();}else super.onBackPressed();}
 @Override protected void onPause(){super.onPause();if(playing){stopPlayback();home();}}
 @Override protected void onDestroy(){stopPlayback();io.shutdownNow();super.onDestroy();}
 private void toast(String message){Toast.makeText(this,message,Toast.LENGTH_LONG).show();}
}

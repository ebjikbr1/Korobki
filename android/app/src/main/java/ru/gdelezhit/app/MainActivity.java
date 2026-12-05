package ru.gdelezhit.app;
import android.app.*;import android.os.*;import android.content.*;import android.net.Uri;import android.webkit.*;import android.util.Base64;import androidx.webkit.WebViewAssetLoader;import androidx.core.content.FileProvider;import java.io.*;import java.util.*;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> chooser; ArrayList<Uri> photos=new ArrayList<>(); String prompt="";
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);setContentView(web);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(true);
 WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
 web.setWebViewClient(new WebViewClient(){public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(r.getUrl().getHost()!=null&&r.getUrl().getHost().equals("appassets.androidplatform.net"))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;}});
 web.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;try{startActivityForResult(p.createIntent(),12);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;}return true;}});
 web.addJavascriptInterface(new Bridge(),"Android");web.loadUrl("https://appassets.androidplatform.net/assets/index.html");}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==12&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));chooser=null;}}
 class Bridge {
 @JavascriptInterface public void copy(String s){runOnUiThread(()->((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Промпт",s)));}
 @JavascriptInterface public void beginShare(String s){prompt=s;photos.clear();}
 @JavascriptInterface public void addPhoto(String name,String data){try{File dir=new File(getCacheDir(),"share");dir.mkdirs();String ext=data.startsWith("data:image/png")?".png":data.startsWith("data:image/webp")?".webp":".jpg";File f=File.createTempFile("photo",ext,dir);try(FileOutputStream out=new FileOutputStream(f)){out.write(Base64.decode(data.substring(data.indexOf(',')+1),Base64.DEFAULT));}photos.add(FileProvider.getUriForFile(MainActivity.this,"ru.gdelezhit.app.files",f));}catch(Exception e){throw new RuntimeException(e);}}
 @JavascriptInterface public void sendPhotos(){runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND_MULTIPLE);i.setType("image/*");i.putParcelableArrayListExtra(Intent.EXTRA_STREAM,new ArrayList<>(photos));i.putExtra(Intent.EXTRA_TEXT,prompt);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Отправить в ChatGPT"));});}
 @JavascriptInterface public void updates(){runOnUiThread(()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/ebjikbr1/Korobki/releases"))));}
 }
}
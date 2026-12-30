package id.studio.cerita;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import java.io.*;

public class MainActivity extends Activity {
  private ValueCallback<Uri[]> pick;
  private OutputStream out;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    WebView w = new WebView(this);
    w.setFitsSystemWindows(true);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.getSettings().setMediaPlaybackRequiresUserGesture(false);
    w.addJavascriptInterface(this, "Android");
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (pick != null) pick.onReceiveValue(null);
        pick = cb;
        startActivityForResult(p.createIntent(), 1);
        return true;
      }
    });
    try (InputStream in = getAssets().open("index.html")) {
      ByteArrayOutputStream o = new ByteArrayOutputStream();
      byte[] buf = new byte[8192];
      for (int n; (n = in.read(buf)) > 0; ) o.write(buf, 0, n);
      w.loadDataWithBaseURL("https://app.local/", o.toString("UTF-8"), "text/html", "UTF-8", null);
    } catch (IOException e) { throw new RuntimeException(e); }
    setContentView(w);
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req == 1 && pick != null) {
      pick.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
      pick = null;
    }
  }

  @JavascriptInterface public void start(String name, String mime) throws IOException {
    ContentValues v = new ContentValues();
    v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
    v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
    Uri u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
    out = getContentResolver().openOutputStream(u);
  }
  @JavascriptInterface public void chunk(String b64) throws IOException { out.write(Base64.decode(b64, Base64.DEFAULT)); }
  @JavascriptInterface public void done() throws IOException { out.close(); }
}

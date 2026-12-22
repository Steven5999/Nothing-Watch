package fr.studio.cadrans;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
  private ValueCallback<Uri[]> pending;

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    WebView web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.addJavascriptInterface(this, "Android");
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (pending != null) pending.onReceiveValue(null);
        pending = cb;
        startActivityForResult(p.createIntent(), 1);
        return true;
      }
    });
    setContentView(web);
    web.loadUrl("file:///android_asset/index.html");
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req == 1 && pending != null) {
      pending.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
      pending = null;
    }
  }

  @JavascriptInterface public void openNothingX() {
    Intent i = getPackageManager().getLaunchIntentForPackage("com.nothing.smartcenter");
    if (i != null) startActivity(i);
    else runOnUiThread(() -> Toast.makeText(this, "Nothing X introuvable", Toast.LENGTH_LONG).show());
  }

  @JavascriptInterface public void save(String base64) {
    String msg = "Image enregistrée dans Images/Cadrans";
    try {
      ContentValues v = new ContentValues();
      v.put(MediaStore.Images.Media.DISPLAY_NAME, "cadran_" + System.currentTimeMillis() + ".png");
      v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
      v.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Cadrans");
      Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
      try (OutputStream out = getContentResolver().openOutputStream(uri)) {
        out.write(Base64.decode(base64, Base64.DEFAULT));
      }
    } catch (Exception e) {
      msg = "Échec de l’enregistrement";
    }
    final String text = msg;
    runOnUiThread(() -> Toast.makeText(this, text, Toast.LENGTH_LONG).show());
  }
}

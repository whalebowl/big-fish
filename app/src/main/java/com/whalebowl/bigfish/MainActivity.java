package com.whalebowl.bigfish;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
private WebView web;
private ValueCallback<Uri[]> picker;
private static final int REQ_FILE = 1001;

@Override
protected void onCreate(Bundle savedInstanceState) {
super.onCreate(savedInstanceState);
web = new WebView(this);
WebSettings s = web.getSettings();
s.setJavaScriptEnabled(true);
s.setDomStorageEnabled(true);
s.setCacheMode(WebSettings.LOAD_NO_CACHE);
s.setAllowFileAccess(true);
web.setWebViewClient(new WebViewClient());
web.setWebChromeClient(new WebChromeClient() {
@Override
public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
if (picker != null) picker.onReceiveValue(null);
picker = cb;
try {
startActivityForResult(params.createIntent(), REQ_FILE);
} catch (Exception e) {
picker = null;
return false;
}
return true;
}
});
web.loadUrl("http://127.0.0.1:6185/fish/index.html?v=9");
setContentView(web);
}

@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
if (requestCode == REQ_FILE) {
if (picker != null) {
Uri[] uris = null;
if (resultCode == RESULT_OK && data != null) {
if (data.getClipData() != null) {
int n = data.getClipData().getItemCount();
uris = new Uri[n];
for (int i = 0; i < n; i++) {
uris[i] = data.getClipData().getItemAt(i).getUri();
}
} else if (data.getData() != null) {
uris = new Uri[]{ data.getData() };
}
}
picker.onReceiveValue(uris);
picker = null;
}
return;
}
super.onActivityResult(requestCode, resultCode, data);
}

@Override
public boolean onKeyDown(int keyCode, KeyEvent event) {
if (keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
web.goBack();
return true;
}
return super.onKeyDown(keyCode, event);
}
}

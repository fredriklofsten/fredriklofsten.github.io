package se.gitarrskolan.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.IOException;
import java.io.InputStream;

/* Visar filerna i assets/www på https://appassets.androidplatform.net/ och öppnar andra länkar i webbläsaren. */
class AssetClient extends WebViewClient {
    private final Activity a;
    AssetClient(Activity a) { this.a = a; }

    @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if (!MainActivity.HOST.equals(u.getHost())) return null;
        String p = u.getPath();
        if (p == null || p.isEmpty() || p.equals("/")) p = "/index.html";
        String m = MainActivity.mime(p);
        String enc = (m.startsWith("text") || m.endsWith("javascript") || m.endsWith("json") || m.endsWith("xml")) ? "utf-8" : null;
        try {
            InputStream in = a.getAssets().open("www" + p);
            return new WebResourceResponse(m, enc, in);
        } catch (IOException e) {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, null);
        }
    }

    @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if (MainActivity.HOST.equals(u.getHost())) return false;
        try { a.startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
        return true;
    }
}

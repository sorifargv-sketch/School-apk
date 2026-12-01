package com.school.software;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView web;
    private ProgressBar bar;
    private ValueCallback<Uri[]> chooser;
    private static final int PICK = 77;
    private boolean askedOnce = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        web = findViewById(R.id.web);
        bar = findViewById(R.id.bar);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(false);
        s.setLoadWithOverviewMode(true);
        CookieManager.getInstance().setAcceptCookie(true);

        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void print() {
                runOnUiThread(() -> {
                    PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                    pm.print("School Software", web.createPrintDocumentAdapter("School Software"),
                            new PrintAttributes.Builder().build());
                });
            }
        }, "AndroidPrint");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView v, String url, Bitmap icon) {
                bar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                bar.setVisibility(View.GONE);
                // WebView has no print dialog of its own: route window.print() to Android's print service
                v.evaluateJavascript("window.print=function(){AndroidPrint.print()}", null);
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    v.loadData("<html><body style='font-family:sans-serif;padding:24px'>"
                            + "<h3>Server এর সাথে সংযোগ হয়নি</h3>"
                            + "<p>১) কম্পিউটারে start-network.bat চালু আছে কিনা দেখুন।<br>"
                            + "২) ফোন ও কম্পিউটার একই Wi-Fi এ আছে কিনা দেখুন।<br>"
                            + "৩) উপরের মেনু থেকে Server address ঠিক করুন।</p></body></html>",
                            "text/html; charset=utf-8", "UTF-8");
                    if (!askedOnce) {
                        askedOnce = true;
                        askAddress();
                    }
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String host = Uri.parse(address()).getHost();
                if (host != null && host.equals(r.getUrl().getHost())) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                return true;
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView v, int p) {
                bar.setProgress(p);
            }

            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (chooser != null) chooser.onReceiveValue(null);
                chooser = cb;
                try {
                    startActivityForResult(p.createIntent(), PICK);
                } catch (Exception e) {
                    chooser = null;
                    return false;
                }
                return true;
            }
        });

        // backup download etc.: needs the login cookie, so go through DownloadManager with it
        web.setDownloadListener((url, ua, cd, mime, len) -> {
            try {
                DownloadManager.Request rq = new DownloadManager.Request(Uri.parse(url));
                rq.addRequestHeader("Cookie", CookieManager.getInstance().getCookie(url));
                String name = URLUtil.guessFileName(url, cd, mime);
                rq.setTitle(name);
                rq.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                rq.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
                ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(rq);
                Toast.makeText(this, "Downloading: " + name, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Download failed", Toast.LENGTH_LONG).show();
            }
        });

        if (prefs().getString("addr", "").isEmpty()) askAddress();
        else web.loadUrl(address());
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("school", MODE_PRIVATE);
    }

    private String address() {
        String a = prefs().getString("addr", "http://192.168.0.100:8000");
        return a;
    }

    private void askAddress() {
        final EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        et.setText(address());
        et.setSelection(et.getText().length());
        new AlertDialog.Builder(this)
                .setTitle("Server address")
                .setMessage("কম্পিউটারের IP ও port লিখুন। যেমন: http://192.168.0.100:8000")
                .setView(et)
                .setPositiveButton("Connect", (d, w) -> {
                    String a = et.getText().toString().trim();
                    if (a.isEmpty()) return;
                    if (!a.startsWith("http://") && !a.startsWith("https://")) a = "http://" + a;
                    prefs().edit().putString("addr", a).apply();
                    web.loadUrl(a);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu m) {
        m.add(0, 1, 0, "Reload");
        m.add(0, 2, 1, "Server address");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem i) {
        if (i.getItemId() == 1) web.loadUrl(address());
        else if (i.getItemId() == 2) askAddress();
        return true;
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == PICK && chooser != null) {
            chooser.onReceiveValue(res == RESULT_OK && data != null
                    ? android.webkit.WebChromeClient.FileChooserParams.parseResult(res, data) : null);
            chooser = null;
        } else super.onActivityResult(req, res, data);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}

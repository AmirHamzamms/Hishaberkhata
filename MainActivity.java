package com.amir.hisaberkhata;

import android.content.Context;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

  private WebView printView;

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getBridge().getWebView().addJavascriptInterface(new PrintBridge(), "AndroidPrint");
  }

  public class PrintBridge {
    @JavascriptInterface
    public void print(final String html, final String title) {
      runOnUiThread(new Runnable() {
        @Override
        public void run() {
          printView = new WebView(MainActivity.this);
          printView.setWebViewClient(new WebViewClient() {
            private boolean done = false;

            @Override
            public void onPageFinished(WebView view, String url) {
              if (done) {
                return;
              }
              done = true;
              PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
              PrintDocumentAdapter adapter = view.createPrintDocumentAdapter(title);
              pm.print(title, adapter, new PrintAttributes.Builder().build());
            }
          });
          printView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        }
      });
    }
  }
}

package com.example.travelplanner;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WebViewActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);

        // Keep the title bar below the clock and battery
        View title = findViewById(R.id.tvGuideTitle);
        int basePaddingTop = title.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            title.setPadding(title.getPaddingLeft(), basePaddingTop + bars.top,
                    title.getPaddingRight(), title.getPaddingBottom());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        webView = findViewById(R.id.webView);
        ProgressBar progressBar = findViewById(R.id.progressBar);

        // 1. Receive the address from the screen that opened us
        String url = getIntent().getStringExtra("url");
        String name = getIntent().getStringExtra("name");
        if (name != null) {
            ((TextView) title).setText(name);
        }

        // 2. Turn on JavaScript (most modern websites need it)
        webView.getSettings().setJavaScriptEnabled(true);

        // 3. Keep links inside the app instead of opening Chrome
        webView.setWebViewClient(new WebViewClient());

        // 4. Report loading progress so we can fill the bar
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress == 100 ? View.GONE : View.VISIBLE);
            }
        });

        // 5. Load the page
        if (url != null) {
            webView.loadUrl(url);
        }

        // 6. Back button: go back through web pages first, then close the screen
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}
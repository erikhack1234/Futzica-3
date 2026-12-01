
package br.com.futzica;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {

    private WebView webView;
    private LinearLayout root;
    private boolean viewingChannel = false;

    private final String[] channelNames = {
        "ESPN 1", "ESPN 2", "ESPN 3",
        "ESPN 4", "ESPN 5", "ESPN 6"
    };

    private final String[] channelUrls = {
        "https://nphd.blog/tv/espn",
        "https://nphd.blog/tv/espn2",
        "https://nphd.blog/tv/espn3",
        "https://nphd.blog/tv/espn4",
        "https://nphd.blog/tv/espn5",
        "https://nphd.blog/tv/espn6"
    };

    // Domínios conhecidos de anúncios e rastreadores
    private final Set<String> blockedDomains = new HashSet<>(Arrays.asList(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adnxs.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "taboola.com",
        "outbrain.com",
        "exoclick.com",
        "trafficjunky.com",
        "adsterra.com",
        "richads.com",
        "juicyads.com",
        "onclicka.com",
        " hilltopads.com".trim()
    ));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(12, 12, 18));
        getWindow().setNavigationBarColor(Color.rgb(12, 12, 18));
        showHome();
    }

    private boolean isBlocked(String url) {
        try {
            String host = Uri.parse(url).getHost();
            if (host == null) return false;

            host = host.toLowerCase();

            for (String domain : blockedDomains) {
                if (host.equals(domain) || host.endsWith("." + domain)) {
                    return true;
                }
            }
        } catch (Exception ignored) {}

        return false;
    }

    private WebResourceResponse emptyResponse() {
        return new WebResourceResponse(
            "text/plain",
            "UTF-8",
            204,
            "No Content",
            Collections.emptyMap(),
            new ByteArrayInputStream(new byte[0])
        );
    }

    private void setupWebView() {
        webView = new WebView(this);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setAllowFileAccess(false);
        settings.setSupportMultipleWindows(false);

        webView.setBackgroundColor(Color.BLACK);
        webView.setWebChromeClient(new WebChromeClient());

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public WebResourceResponse shouldInterceptRequest(
                WebView view, WebResourceRequest request) {

                String url = request.getUrl().toString();

                if (isBlocked(url)) {
                    return emptyResponse();
                }

                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(
                WebView view, String url) {

                if (isBlocked(url)) {
                    return emptyResponse();
                }

                return super.shouldInterceptRequest(view, url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view, WebResourceRequest request) {

                String scheme = request.getUrl().getScheme();

                if (scheme == null) return true;

                if (scheme.equalsIgnoreCase("http") ||
                    scheme.equalsIgnoreCase("https")) {
                    return false;
                }

                // Bloqueia links de aplicativos e redirecionamentos externos
                return true;
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view, String url) {

                Uri uri = Uri.parse(url);
                String scheme = uri.getScheme();

                if (scheme == null) return true;

                return !scheme.equalsIgnoreCase("http") &&
                       !scheme.equalsIgnoreCase("https");
            }
        });
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private TextView makeText(String text, int size, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private void showHome() {
        viewingChannel = false;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(12, 12, 18));

        TextView title = makeText("FUTZICA", 30, Color.WHITE);
        title.setPadding(0, 35, 0, 5);
        root.addView(title);

        TextView subtitle = makeText(
            "SELECIONE SEU CANAL",
            12,
            Color.rgb(160, 160, 175)
        );
        subtitle.setPadding(0, 0, 0, 25);
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        LinearLayout channels = new LinearLayout(this);
        channels.setOrientation(LinearLayout.VERTICAL);
        channels.setPadding(22, 10, 22, 20);

        for (int i = 0; i < channelNames.length; i++) {
            final int index = i;

            TextView button = makeText(
                channelNames[i] + "     ▶",
                19,
                Color.WHITE
            );

            button.setBackground(background(
                Color.rgb(32, 32, 45), 22
            ));

            button.setPadding(20, 25, 20, 25);

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                );

            params.setMargins(0, 0, 0, 14);
            channels.addView(button, params);

            button.setOnClickListener(v -> openChannel(index));
        }

        scroll.addView(channels);
        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        TextView footer = makeText(
            "FUTZICA • BLOQUEIO DE ANÚNCIOS ATIVO",
            10,
            Color.rgb(120, 120, 140)
        );
        footer.setPadding(0, 15, 0, 20);
        root.addView(footer);

        setContentView(root);
    }

    private void openChannel(int index) {
        viewingChannel = true;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(12, 10, 12, 10);
        top.setBackgroundColor(Color.rgb(18, 18, 27));

        TextView back = makeText("‹ VOLTAR", 15, Color.WHITE);
        back.setPadding(12, 12, 20, 12);
        back.setOnClickListener(v -> showHome());

        TextView name = makeText(
            channelNames[index], 17, Color.WHITE
        );

        top.addView(back);
        top.addView(name, new LinearLayout.LayoutParams(0, -2, 1));

        root.addView(top);

        setupWebView();

        root.addView(webView, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        setContentView(root);
        webView.loadUrl(channelUrls[index]);
    }

    @Override
    public void onBackPressed() {
        if (viewingChannel) {
            if (webView != null && webView.canGoBack()) {
                webView.goBack();
            } else {
                showHome();
            }
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}

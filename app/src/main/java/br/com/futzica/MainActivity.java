package br.com.futzica;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.FrameLayout;

public class MainActivity extends Activity {

    private final String[] channelNames = {
        "ESPN", "ESPN 2", "ESPN 3",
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

    private FrameLayout root;
    private WebView webView;
    private boolean watching = false;

    private final int background = Color.rgb(10, 11, 17);
    private final int red = Color.rgb(239, 48, 62);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(Color.BLACK);

        showHome();
    }

    private int dp(float value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(
        int color, int radius, int strokeColor, int strokeWidth
    ) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));

        if (strokeWidth > 0) {
            d.setStroke(dp(strokeWidth), strokeColor);
        }

        return d;
    }

    private TextView text(
        String value, int size, int color, boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return t;
    }

    private void showHome() {
        watching = false;

        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }

        root = new FrameLayout(this);
        root.setBackgroundColor(background);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
            dp(20), dp(22), dp(20), dp(28)
        );

        TextView brand = text(
            "FUTZICA", 36, Color.WHITE, true
        );
        brand.setGravity(Gravity.CENTER);
        brand.setLetterSpacing(0.10f);

        content.addView(
            brand,
            new LinearLayout.LayoutParams(-1, dp(52))
        );

        TextView subtitle = text(
            "SUA CENTRAL DE CANAIS ESPORTIVOS",
            12, Color.rgb(166, 170, 184), true
        );

        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLetterSpacing(0.08f);

        LinearLayout.LayoutParams subParams =
            new LinearLayout.LayoutParams(-1, dp(30));

        subParams.bottomMargin = dp(20);
        content.addView(subtitle, subParams);

        LinearLayout liveRow = new LinearLayout(this);
        liveRow.setGravity(Gravity.CENTER);
        liveRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView liveDot = text(
            "●", 12, red, true
        );

        liveRow.addView(liveDot);

        TextView liveLabel = text(
            "  SELECIONE UM CANAL",
            11, Color.rgb(202, 205, 216), true
        );

        liveRow.addView(liveLabel);

        LinearLayout.LayoutParams liveParams =
            new LinearLayout.LayoutParams(-1, dp(34));

        liveParams.bottomMargin = dp(12);
        content.addView(liveRow, liveParams);

        for (int i = 0; i < channelNames.length; i++) {

            final int index = i;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);

            card.setPadding(
                dp(16), dp(12), dp(16), dp(12)
            );

            card.setBackground(shape(
                Color.rgb(25, 27, 39),
                14,
                Color.rgb(48, 51, 67),
                1
            ));

            card.setElevation(dp(3));

            TextView badge = text(
                "ESPN", 13, Color.WHITE, true
            );

            badge.setGravity(Gravity.CENTER);

            badge.setBackground(shape(
                red, 8, red, 1
            ));

            card.addView(
                badge,
                new LinearLayout.LayoutParams(
                    dp(62), dp(42)
                )
            );

            LinearLayout labels = new LinearLayout(this);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.setPadding(dp(13), 0, 0, 0);

            TextView name = text(
                channelNames[i], 18, Color.WHITE, true
            );

            TextView detail = text(
                "CANAL ESPORTIVO  •  TOQUE PARA ABRIR",
                9,
                Color.rgb(151, 156, 174),
                false
            );

            detail.setPadding(0, dp(3), 0, 0);

            labels.addView(name);
            labels.addView(detail);

            card.addView(
                labels,
                new LinearLayout.LayoutParams(0, -2, 1)
            );

            TextView arrow = text(
                "›", 30, red, true
            );

            arrow.setGravity(Gravity.CENTER);

            card.addView(
                arrow,
                new LinearLayout.LayoutParams(
                    dp(28), dp(42)
                )
            );

            card.setOnClickListener(
                v -> openChannel(index)
            );

            LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, dp(76));

            cardParams.bottomMargin = dp(12);

            content.addView(card, cardParams);
        }

        TextView footer = text(
            "FUTZICA  •  ESPORTE NA TELA",
            10,
            Color.rgb(105, 110, 127),
            true
        );

        footer.setGravity(Gravity.CENTER);

        content.addView(
            footer,
            new LinearLayout.LayoutParams(-1, dp(45))
        );

        scroll.addView(content);
        root.addView(scroll);

        setContentView(root);
    }

    private void openChannel(int index) {

        watching = true;

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(14), 0, dp(14), 0);
        top.setBackgroundColor(Color.rgb(17, 18, 27));

        TextView back = text(
            "‹", 32, Color.WHITE, true
        );

        back.setGravity(Gravity.CENTER);

        top.addView(
            back,
            new LinearLayout.LayoutParams(dp(42), dp(52))
        );

        back.setOnClickListener(v -> showHome());

        TextView title = text(
            channelNames[index], 17, Color.WHITE, true
        );

        title.setPadding(dp(8), 0, 0, 0);

        top.addView(
            title,
            new LinearLayout.LayoutParams(0, -1, 1)
        );

        TextView home = text(
            "INÍCIO", 10, red, true
        );

        top.addView(home);
        home.setOnClickListener(v -> showHome());

        page.addView(
            top,
            new LinearLayout.LayoutParams(-1, dp(52))
        );

        webView = new WebView(this);

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadsImagesAutomatically(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        page.addView(
            webView,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        root.addView(page);
        setContentView(root);

        webView.loadUrl(channelUrls[index]);
    }

    @Override
    public void onBackPressed() {

        if (watching) {

            if (webView != null && webView.canGoBack()) {
                webView.goBack();
            } else {
                showHome();
            }

        } else {
            super.onBackPressed();
        }
    }
}

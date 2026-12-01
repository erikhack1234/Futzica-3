
package br.com.futzica;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {

    private LinearLayout root;
    private WebView webView;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;

    private final String[] canais = {
        "https://nphd.blog/tv/espn",
        "https://nphd.blog/tv/espn2",
        "https://nphd.blog/tv/espn3",
        "https://nphd.blog/tv/espn4",
        "https://nphd.blog/tv/espn5",
        "https://nphd.blog/tv/espn6"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(12, 12, 18));
        getWindow().setNavigationBarColor(Color.BLACK);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(12, 12, 18));
        root.setPadding(18, 20, 18, 10);

        TextView titulo = new TextView(this);
        titulo.setText("FUTZICA");
        titulo.setTextColor(Color.WHITE);
        titulo.setTextSize(30);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setGravity(Gravity.CENTER);
        root.addView(titulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Sua central de canais esportivos");
        subtitulo.setTextColor(Color.LTGRAY);
        subtitulo.setTextSize(14);
        subtitulo.setGravity(Gravity.CENTER);
        root.addView(subtitulo);

        LinearLayout grade = new LinearLayout(this);
        grade.setOrientation(LinearLayout.VERTICAL);
        grade.setPadding(0, 18, 0, 12);

        for (int i = 0; i < canais.length; i++) {
            final int numero = i;

            Button botao = new Button(this);
            botao.setText("ESPN " + (i + 1));
            botao.setTextColor(Color.WHITE);
            botao.setTextSize(16);
            botao.setAllCaps(false);
            botao.setBackgroundColor(Color.rgb(35, 35, 48));

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 55
                );
            params.setMargins(0, 5, 0, 5);

            grade.addView(botao, params);

            botao.setOnClickListener(v -> abrirCanal(numero));
        }

        root.addView(grade);

        webView = new WebView(this);
        webView.setVisibility(View.GONE);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.setWebViewClient(new WebViewClient());

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view,
                    CustomViewCallback callback) {
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }

                customView = view;
                customViewCallback = callback;

                root.setVisibility(View.GONE);

                addContentView(view, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ));

                getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
                );
            }

            @Override
            public void onHideCustomView() {
                esconderTelaCheia();
            }
        });

        root.addView(webView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        setContentView(root);
    }

    private void abrirCanal(int numero) {
        root.getChildAt(2).setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
        webView.loadUrl(canais[numero]);
    }

    private void esconderTelaCheia() {
        if (customView == null) return;

        ((ViewGroup) customView.getParent()).removeView(customView);
        customView = null;

        root.setVisibility(View.VISIBLE);

        getWindow().clearFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        if (customViewCallback != null) {
            customViewCallback.onCustomViewHidden();
            customViewCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (customView != null) {
            esconderTelaCheia();
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else if (webView != null &&
                webView.getVisibility() == View.VISIBLE) {
            webView.setVisibility(View.GONE);
            root.getChildAt(2).setVisibility(View.VISIBLE);
        } else {
            super.onBackPressed();
        }
    }
}

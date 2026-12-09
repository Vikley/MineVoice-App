package com.vikley.minevoice;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    public static WebView sharedWebView;
    public static String listaJogadoresJson = "[]";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 101);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0d1317"));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(16, 16, 16, 16);
        topBar.setGravity(Gravity.CENTER);
        topBar.setBackgroundColor(Color.parseColor("#151f26"));

        Button btnBolha = new Button(this);
        btnBolha.setText("🟢 Ativar Bolha Flutuante");
        btnBolha.setBackgroundColor(Color.parseColor("#48cae4"));
        btnBolha.setTextColor(Color.parseColor("#081c24"));
        btnBolha.setOnClickListener(v -> ativarBolha());

        Button btnMod = new Button(this);
        btnMod.setText("📥 Instalar Mod");
        btnMod.setBackgroundColor(Color.parseColor("#2a9d8f"));
        btnMod.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(16, 0, 0, 0);
        btnMod.setLayoutParams(lp);
        btnMod.setOnClickListener(v -> baixarEInstalarMod());

        topBar.addView(btnBolha);
        topBar.addView(btnMod);

        WebView webView = new WebView(this);
        sharedWebView = webView;
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void onMembersUpdated(String json) { listaJogadoresJson = json; }
            @JavascriptInterface
            public void onMuteChanged(boolean m) {}
            @JavascriptInterface
            public void onProxChanged(boolean p) {}
        }, "AndroidBridge");

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                request.grant(request.getResources());
            }
        });

        webView.loadUrl("https://minevoice.onrender.com");

        root.addView(topBar);
        root.addView(webView, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        setContentView(root);
    }

    private void ativarBolha() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Ative 'Sobrepor a outros apps' para o MineVoice!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 202);
        } else {
            Intent svc = new Intent(this, FloatingService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc);
            else startService(svc);
            Toast.makeText(this, "Bolha ativada! Já pode abrir o Minecraft.", Toast.LENGTH_SHORT).show();
        }
    }

    private void baixarEInstalarMod() {
        Toast.makeText(this, "Baixando MineVoiceAddon.mcaddon...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                URL url = new URL("https://minevoice.onrender.com/MineVoiceAddon.mcaddon");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.connect();
                File file = new File(getCacheDir(), "MineVoiceAddon.mcaddon");
                InputStream is = conn.getInputStream();
                FileOutputStream fos = new FileOutputStream(file);
                byte[] buf = new byte[4096];
                int len;
                while ((len = is.read(buf)) > 0) fos.write(buf, 0, len);
                fos.close();
                is.close();

                runOnUiThread(() -> {
                    Uri uri = FileProvider.getUriForFile(this, "com.vikley.minevoice.fileprovider", file);
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(uri, "application/octet-stream");
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(intent, "Abrir Mod com Minecraft"));
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
          }

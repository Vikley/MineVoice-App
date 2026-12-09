package com.vikley.minevoice;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import org.json.JSONArray;

public class FloatingService extends Service {
    private WindowManager windowManager;
    private LinearLayout rootLayout;
    private WindowManager.LayoutParams params;
    private boolean expandido = false;
    private boolean configAberto = false;
    private boolean falando = false;

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel("mv_channel", "MineVoice Bolha", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
            Notification notif = new Notification.Builder(this, "mv_channel")
                .setContentTitle("MineVoice Ativo")
                .setContentText("Toque na bolha flutuante para controlar a voz")
                .setSmallIcon(R.drawable.icon_mv)
                .build();
            startForeground(1, notif);
        }

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 30;
        params.y = 200;

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        desenharUI();
        windowManager.addView(rootLayout, params);
    }

    private void desenharUI() {
        rootLayout.removeAllViews();

        if (!expandido) {
            ImageView bolha = new ImageView(this);
            bolha.setImageResource(R.drawable.icon_mv);
            bolha.setLayoutParams(new LinearLayout.LayoutParams(135, 135));
            configurarArraste(bolha, () -> { expandido = true; desenharUI(); });
            rootLayout.addView(bolha);
            return;
        }

        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setPadding(18, 12, 18, 12);

        GradientDrawable fundoPill = new GradientDrawable();
        fundoPill.setColor(Color.parseColor("#E615222B"));
        fundoPill.setCornerRadius(45f);
        fundoPill.setStroke(4, Color.parseColor("#48CAE4"));
        barra.setBackground(fundoPill);

        ImageView btnFalar = criarIcone(R.drawable.icon_falar);
        btnFalar.setOnClickListener(v -> {
            falando = !falando;
            btnFalar.setAlpha(falando ? 1.0f : 0.65f);
            executarJS(falando ? "window.appIniciarFala && window.appIniciarFala()" : "window.appPararFala && window.appPararFala()");
        });

        ImageView btnMutar = criarIcone(R.drawable.icon_mutar);
        btnMutar.setOnClickListener(v -> executarJS("window.appToggleMute && window.appToggleMute()"));

        ImageView btnProx = criarIcone(R.drawable.icon_prox);
        btnProx.setOnClickListener(v -> executarJS("window.appToggleProximidade && window.appToggleProximidade()"));

        ImageView btnConfig = criarIcone(R.drawable.icon_config);
        btnConfig.setOnClickListener(v -> { configAberto = !configAberto; desenharUI(); });

        TextView btnRecolher = new TextView(this);
        btnRecolher.setText(" > ");
        btnRecolher.setTextColor(Color.parseColor("#48CAE4"));
        btnRecolher.setTextSize(22f);
        btnRecolher.setPadding(12, 0, 6, 0);
        btnRecolher.setOnClickListener(v -> { expandido = false; configAberto = false; desenharUI(); });

        configurarArraste(barra, null);

        barra.addView(btnFalar);
        barra.addView(btnMutar);
        barra.addView(btnProx);
        barra.addView(btnConfig);
        barra.addView(btnRecolher);
        rootLayout.addView(barra);

        if (configAberto) {
            LinearLayout painelCfg = new LinearLayout(this);
            painelCfg.setOrientation(LinearLayout.VERTICAL);
            painelCfg.setPadding(24, 20, 24, 20);
            GradientDrawable fundoCfg = new GradientDrawable();
            fundoCfg.setColor(Color.parseColor("#F00D1317"));
            fundoCfg.setCornerRadius(28f);
            fundoCfg.setStroke(3, Color.parseColor("#2A9D8F"));
            painelCfg.setBackground(fundoCfg);

            LinearLayout.LayoutParams lpCfg = new LinearLayout.LayoutParams(540, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpCfg.setMargins(0, 10, 0, 0);
            painelCfg.setLayoutParams(lpCfg);

            TextView lblVol = new TextView(this);
            lblVol.setText("🔊 Volume da Sala");
            lblVol.setTextColor(Color.WHITE);
            painelCfg.addView(lblVol);

            SeekBar seekVol = new SeekBar(this);
            seekVol.setMax(100);
            seekVol.setProgress(100);
            seekVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean u) {
                    executarJS("window.appMudarVolume && window.appMudarVolume(" + (p / 100.0) + ")");
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            painelCfg.addView(seekVol);

            TextView lblJog = new TextView(this);
            lblJog.setText("🎮 Jogadores na Sala:");
            lblJog.setTextColor(Color.parseColor("#48CAE4"));
            lblJog.setPadding(0, 14, 0, 6);
            painelCfg.addView(lblJog);

            ScrollView scroll = new ScrollView(this);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 180));
            LinearLayout listaLayout = new LinearLayout(this);
            listaLayout.setOrientation(LinearLayout.VERTICAL);

            try {
                JSONArray arr = new JSONArray(MainActivity.listaJogadoresJson);
                if (arr.length() == 0) {
                    TextView vazio = new TextView(this);
                    vazio.setText("Nenhum jogador conectado");
                    vazio.setTextColor(Color.GRAY);
                    listaLayout.addView(vazio);
                }
                for (int i = 0; i < arr.length(); i++) {
                    TextView tv = new TextView(this);
                    tv.setText("• " + arr.getString(i));
                    tv.setTextColor(Color.WHITE);
                    tv.setPadding(4, 4, 4, 4);
                    listaLayout.addView(tv);
                }
            } catch (Exception ignored) {}

            scroll.addView(listaLayout);
            painelCfg.addView(scroll);

            Button btnFechar = new Button(this);
            btnFechar.setText("❌ Sair e Fechar Bolha");
            btnFechar.setBackgroundColor(Color.parseColor("#D62828"));
            btnFechar.setTextColor(Color.WHITE);
            btnFechar.setOnClickListener(v -> {
                executarJS("window.appSairSala && window.appSairSala()");
                stopSelf();
            });
            painelCfg.addView(btnFechar);
            rootLayout.addView(painelCfg);
        }
    }

    private ImageView criarIcone(int resId) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(resId);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(95, 95);
        lp.setMargins(10, 0, 10, 0);
        iv.setLayoutParams(lp);
        return iv;
    }

    private void executarJS(String js) {
        if (MainActivity.sharedWebView != null) {
            MainActivity.sharedWebView.post(() -> MainActivity.sharedWebView.evaluateJavascript(js, null));
        }
    }

    private void configurarArraste(View view, Runnable onClick) {
        view.setOnTouchListener(new View.OnTouchListener() {
            private int initX, initY;
            private float touchX, touchY;
            private boolean moveu;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initX = params.x; initY = params.y;
                        touchX = event.getRawX(); touchY = event.getRawY();
                        moveu = false; return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - touchX);
                        int dy = (int) (event.getRawY() - touchY);
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) moveu = true;
                        params.x = initX + dx; params.y = initY + dy;
                        windowManager.updateViewLayout(rootLayout, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moveu && onClick != null) onClick.run();
                        return true;
                         

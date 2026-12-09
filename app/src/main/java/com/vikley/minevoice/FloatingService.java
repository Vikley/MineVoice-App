package com.vikley.minevoice;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingService extends Service {

    private WindowManager windowManager;
    private View floatingView;
    private LinearLayout barraExpandida, painelConfig;
    private ImageView bolhaPrincipal;
    private boolean expandido = false;
    private boolean mutado = false;
    private boolean proximidade10Blocos = true;
    private AudioManager audioManager;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        criarNotificacao();
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout containerGeral = new LinearLayout(this);
        containerGeral.setOrientation(LinearLayout.VERTICAL);

        // Linha principal: Bolha + Barra Azul Clara
        LinearLayout linhaBotoes = new LinearLayout(this);
        linhaBotoes.setOrientation(LinearLayout.HORIZONTAL);
        linhaBotoes.setGravity(Gravity.CENTER_VERTICAL);

        // Bolha M (sempre visível e móvel)
        bolhaPrincipal = new ImageView(this);
        bolhaPrincipal.setImageResource(R.drawable.icon_mv);
        LinearLayout.LayoutParams bolhaParams = new LinearLayout.LayoutParams(130, 130);
        linhaBotoes.addView(bolhaPrincipal, bolhaParams);

        // Barra Azul-Clara Expandida
        barraExpandida = new LinearLayout(this);
        barraExpandida.setOrientation(LinearLayout.HORIZONTAL);
        barraExpandida.setPadding(25, 15, 25, 15);
        barraExpandida.setGravity(Gravity.CENTER_VERTICAL);
        barraExpandida.setVisibility(View.GONE);

        GradientDrawable fundoBarra = new GradientDrawable();
        fundoBarra.setColor(Color.parseColor("#B8ECEB"));
        fundoBarra.setCornerRadius(45);
        fundoBarra.setStroke(4, Color.parseColor("#5BB5B3"));
        barraExpandida.setBackground(fundoBarra);

        // Botão 1: Falar
        ImageView btnFalar = criarIconeBotao(R.drawable.icon_falar);
        btnFalar.setOnClickListener(v -> {
            mutado = false;
            audioManager.setMicrophoneMute(false);
            Toast.makeText(this, "Microfone ATIVADO", Toast.LENGTH_SHORT).show();
        });

        // Botão 2: Mutar
        ImageView btnMutar = criarIconeBotao(R.drawable.icon_mutar);
        btnMutar.setOnClickListener(v -> {
            mutado = true;
            audioManager.setMicrophoneMute(true);
            Toast.makeText(this, "Microfone SILENCIADO", Toast.LENGTH_SHORT).show();
        });

        // Botão 3: Proximidade (Raio de 10 blocos)
        ImageView btnProx = criarIconeBotao(R.drawable.icon_prox);
        btnProx.setOnClickListener(v -> {
            proximidade10Blocos = !proximidade10Blocos;
            String modo = proximidade10Blocos ? "Modo Proximidade: ATIVO (Raio de 10 blocos)" : "Modo Proximidade: GLOBAL (Todos na sala)";
            Toast.makeText(this, modo, Toast.LENGTH_SHORT).show();
        });

        // Botão 4: Configurações (Volume + Fechar Pop-up)
        ImageView btnConfig = criarIconeBotao(R.drawable.icon_config);
        btnConfig.setOnClickListener(v -> {
            if (painelConfig.getVisibility() == View.VISIBLE) {
                painelConfig.setVisibility(View.GONE);
            } else {
                painelConfig.setVisibility(View.VISIBLE);
            }
        });

        barraExpandida.addView(btnFalar);
        barraExpandida.addView(btnMutar);
        barraExpandida.addView(btnProx);
        barraExpandida.addView(btnConfig);

        LinearLayout.LayoutParams barraParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        barraParams.leftMargin = 15;
        linhaBotoes.addView(barraExpandida, barraParams);

        containerGeral.addView(linhaBotoes);

        // Painel de Configurações (Volume + Fechar Pop-up)
        painelConfig = new LinearLayout(this);
        painelConfig.setOrientation(LinearLayout.VERTICAL);
        painelConfig.setPadding(30, 25, 30, 25);
        painelConfig.setVisibility(View.GONE);

        GradientDrawable fundoConfig = new GradientDrawable();
        fundoConfig.setColor(Color.parseColor("#1E293B"));
        fundoConfig.setCornerRadius(30);
        fundoConfig.setStroke(3, Color.parseColor("#6EE7DF"));
        painelConfig.setBackground(fundoConfig);

        TextView txtVol = new TextView(this);
        txtVol.setText("Volume da Voz:");
        txtVol.setTextColor(Color.WHITE);
        painelConfig.addView(txtVol);

        SeekBar seekVolume = new SeekBar(this);
        int maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL);
        int curVol = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);
        seekVolume.setMax(maxVol);
        seekVolume.setProgress(curVol);
        seekVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, progress, 0);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        painelConfig.addView(seekVolume);

        Button btnFechar = new Button(this);
        btnFechar.setText("FECHAR POP-UP");
        btnFechar.setTextColor(Color.WHITE);
        btnFechar.setBackgroundColor(Color.parseColor("#EF4444"));
        btnFechar.setOnClickListener(v -> stopSelf());
        painelConfig.addView(btnFechar);

        LinearLayout.LayoutParams configParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        configParams.topMargin = 15;
        containerGeral.addView(painelConfig, configParams);

        floatingView = containerGeral;

        int layoutFlag = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 50;
        params.y = 200;

        // Arrastar a bolha e expandir ao clicar
        bolhaPrincipal.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private boolean moveu = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        moveu = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - initialTouchX);
                        int dy = (int) (event.getRawY() - initialTouchY);
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
                            moveu = true;
                            params.x = initialX + dx;
                            params.y = initialY + dy;
                            windowManager.updateViewLayout(floatingView, params);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moveu) {
                            expandido = !expandido;
                            barraExpandida.setVisibility(expandido ? View.VISIBLE : View.GONE);
                            if (!expandido) painelConfig.setVisibility(View.GONE);
                        }
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(floatingView, params);
    }

    private ImageView criarIconeBotao(int resId) {
        ImageView img = new ImageView(this);
        img.setImageResource(resId);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(105, 105);
        p.setMargins(12, 0, 12, 0);
        img.setLayoutParams(p);
        return img;
    }

    private void criarNotificacao() {
        String channelId = "minevoice_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "MineVoice Ativo", NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
          

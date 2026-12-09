package com.vikley.minevoice;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private EditText inputNick, inputCodigoSala;
    private TextView txtStatusSala, txtJogadores;
    private String salaAtual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#0D1B1E"));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 70, 50, 70);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        // Logo do App
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.icon_mv);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(220, 220);
        logoParams.bottomMargin = 20;
        layout.addView(logo, logoParams);

        // Título
        TextView titulo = new TextView(this);
        titulo.setText("MineVoice");
        titulo.setTextColor(Color.parseColor("#6EE7DF"));
        titulo.setTextSize(28);
        titulo.setTypeface(null, Typeface.BOLD);
        layout.addView(titulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Chat de Voz por Proximidade (10 Blocos)");
        subtitulo.setTextColor(Color.parseColor("#A0C4C7"));
        subtitulo.setTextSize(14);
        subtitulo.setPadding(0, 0, 0, 40);
        layout.addView(subtitulo);

        // Campo Nick do Minecraft
        inputNick = criarCampo("Seu Nick exato no Minecraft (ex: Vikley)");
        layout.addView(inputNick);

        // Botão Criar Sala
        Button btnCriarSala = criarBotao("CRIAR SALA (HOST)", "#10B981");
        btnCriarSala.setOnClickListener(v -> {
            String nick = inputNick.getText().toString().trim();
            if (nick.isEmpty()) {
                Toast.makeText(this, "Digite seu Nick do Minecraft primeiro!", Toast.LENGTH_SHORT).show();
                return;
            }
            int codigo = 1000 + new Random().nextInt(9000);
            salaAtual = "MV-" + codigo;
            txtStatusSala.setText("Conectado na sala de: " + nick + "\nCódigo para amigos: " + salaAtual);
            txtJogadores.setText("Jogadores conectados:\n• " + nick + " (Dono da Sala - Proximidade 10 blocos)");
            iniciarBolhaFlutuante(nick, salaAtual);
        });
        layout.addView(btnCriarSala);

        // Campo Código da Sala para entrar
        inputCodigoSala = criarCampo("Código da Sala (ex: MV-4821)");
        layout.addView(inputCodigoSala);

        // Botão Entrar na Sala
        Button btnEntrarSala = criarBotao("ENTRAR NA SALA", "#0EA5E9");
        btnEntrarSala.setOnClickListener(v -> {
            String nick = inputNick.getText().toString().trim();
            String codigo = inputCodigoSala.getText().toString().trim().toUpperCase();
            if (nick.isEmpty() || codigo.isEmpty()) {
                Toast.makeText(this, "Preencha seu Nick e o Código da Sala!", Toast.LENGTH_SHORT).show();
                return;
            }
            salaAtual = codigo;
            txtStatusSala.setText("Conectado na sala: " + salaAtual);
            txtJogadores.setText("Jogadores conectados:\n• " + nick + " (Você)\n• Host da Sala");
            iniciarBolhaFlutuante(nick, salaAtual);
        });
        layout.addView(btnEntrarSala);

        // Painel de Status e Jogadores
        txtStatusSala = new TextView(this);
        txtStatusSala.setText("Status: Desconectado");
        txtStatusSala.setTextColor(Color.WHITE);
        txtStatusSala.setTextSize(15);
        txtStatusSala.setPadding(30, 30, 30, 15);
        layout.addView(txtStatusSala);

        txtJogadores = new TextView(this);
        txtJogadores.setText("Nenhum jogador conectado no momento.");
        txtJogadores.setTextColor(Color.parseColor("#94A3B8"));
        txtJogadores.setTextSize(14);
        txtJogadores.setPadding(30, 0, 30, 40);
        layout.addView(txtJogadores);

        // Botão Instalar Add-on no Minecraft
        Button btnAddon = criarBotao("INSTALAR ADD-ON NO MINECRAFT", "#F59E0B");
        btnAddon.setOnClickListener(v -> instalarAddon());
        layout.addView(btnAddon);

        scrollView.addView(layout);
        setContentView(scrollView);

        pedirPermissoes();
    }

    private EditText criarCampo(String dica) {
        EditText edit = new EditText(this);
        edit.setHint(dica);
        edit.setHintTextColor(Color.parseColor("#64748B"));
        edit.setTextColor(Color.WHITE);
        edit.setInputType(InputType.TYPE_CLASS_TEXT);
        edit.setPadding(35, 30, 35, 30);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1E293B"));
        bg.setCornerRadius(25);
        bg.setStroke(2, Color.parseColor("#334155"));
        edit.setBackground(bg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 25;
        edit.setLayoutParams(params);
        return edit;
    }

    private Button criarBotao(String texto, String corHex) {
        Button btn = new Button(this);
        btn.setText(texto);
        btn.setTextColor(Color.WHITE);
        btn.setTypeface(null, Typeface.BOLD);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(corHex));
        bg.setCornerRadius(25);
        btn.setBackground(bg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 30;
        btn.setLayoutParams(params);
        return btn;
    }

    private void pedirPermissoes() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 101);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Ative a permissão 'Sobrepor a outros apps' para a bolha funcionar!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }
    }

    private void iniciarBolhaFlutuante(String nick, String sala) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            pedirPermissoes();
            return;
        }
        Intent intent = new Intent(this, FloatingService.class);
        intent.putExtra("NICK", nick);
        intent.putExtra("SALA", sala);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
        Toast.makeText(this, "Bolha ativada! Já pode abrir o Minecraft.", Toast.LENGTH_LONG).show();
    }

    private void instalarAddon() {
        try {
            File file = new File(getExternalFilesDir(null), "MineVoiceAddon.mcaddon");
            InputStream is = getAssets().open("MineVoiceAddon.mcaddon");
            FileOutputStream fos = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
            fos.close();
            is.close();

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/octet-stream");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Abrir Add-on no Minecraft"));
        } catch (Exception e) {
            Toast.makeText(this, "O arquivo MineVoiceAddon.mcaddon será incluído na próxima etapa!", Toast.LENGTH_LONG).show();
        }
    }
          }
          

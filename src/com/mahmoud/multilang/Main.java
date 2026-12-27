package com.mahmoud.multilang;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.Locale;

public class Main extends Activity {

    private EditText editor;
    private TextView status;
    private TextView stats;
    private Uri currentUri;
    private String currentLang = "Python";

    private static final int OPEN = 1;
    private static final int SAVE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 16);
        root.setBackgroundColor(0xFF121212);

        // Top buttons row
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        Button btnNew = makeButton("جديد", 0xFF3700B3);
        Button btnOpen = makeButton("فتح", 0xFF3700B3);
        Button btnSave = makeButton("حفظ", 0xFF3700B3);
        Button btnRun = makeButton("تشغيل", 0xFF03DAC6);

        top.addView(btnNew);
        top.addView(btnOpen);
        top.addView(btnSave);
        top.addView(btnRun);
        root.addView(top);

        // Language buttons row
        LinearLayout langRow = new LinearLayout(this);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langRow.setGravity(Gravity.CENTER_VERTICAL);

        String[] langNames = {"Python", "JS", "HTML", "CSS", "C++", "Java", "PHP"};
        int[] langColors = {0xFF3700B3, 0xFF03DAC6, 0xFFCF6679, 0xFF03DAC6, 0xFF3700B3, 0xFF03DAC6, 0xFFCF6679};

        for (int i = 0; i < langNames.length; i++) {
            final String lang = langNames[i];
            Button b = makeButton(lang, langColors[i]);
            b.setOnClickListener(v -> {
                currentLang = lang;
                status.setText("اللغة المختارة: " + currentLang);
            });
            langRow.addView(b);
        }
        root.addView(langRow);

        // Editor
        editor = new EditText(this);
        editor.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        editor.setMinLines(15);
        editor.setHorizontallyScrolling(true);
        editor.setText("أهلاً بك في محرر الأكواد\nاكتب كودك هنا...");
        editor.setTextColor(0xFFFFFFFF);
        editor.setBackgroundColor(0xFF1E1E1E);
        editor.setPadding(12, 12, 12, 12);
        root.addView(editor);

        // Stats
        stats = new TextView(this);
        stats.setText("أسطر: 1 | كلمات: 0 | أحرف: 0");
        stats.setTextColor(0xFF03DAC6);
        stats.setGravity(Gravity.END);
        root.addView(stats);

        // Status
        status = new TextView(this);
        status.setText("محرر أكواد متعدد اللغات — جاهز");
        status.setTextColor(0xFFBB86FC);
        status.setGravity(Gravity.END);
        root.addView(status);

        setContentView(root);

        editor.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { updateStats(); }
            public void afterTextChanged(Editable s) {}
        });

        btnNew.setOnClickListener(v -> {
            editor.setText("");
            currentUri = null;
            updateStats();
            status.setText("ملف جديد");
        });

        btnOpen.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, OPEN);
        });

        btnSave.setOnClickListener(v -> {
            if (currentUri != null) {
                saveToUri(currentUri);
            } else {
                saveAs();
            }
        });

        btnRun.setOnClickListener(v -> {
            String code = editor.getText().toString().trim();
            if (code.isEmpty()) {
                Toast.makeText(Main.this, "اكتب كود أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(Main.this, "كود " + currentLang + " جاهز للتحرير — شغّله على الكمبيوتر", Toast.LENGTH_LONG).show();
        });

        updateStats();
        status.setText("محرر أكواد متعدد اللغات — جاهز");
    }

    private Button makeButton(String text, int color) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundColor(color);
        b.setPadding(12, 8, 12, 8);
        return b;
    }

    private void saveAs() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        String ext = ".txt";
        switch (currentLang) {
            case "Python": ext = ".py"; break;
            case "JS": ext = ".js"; break;
            case "HTML": ext = ".html"; break;
            case "CSS": ext = ".css"; break;
            case "C++": ext = ".cpp"; break;
            case "Java": ext = ".java"; break;
            case "PHP": ext = ".php"; break;
        }
        i.putExtra(Intent.EXTRA_TITLE, "كودي" + ext);
        startActivityForResult(i, SAVE);
    }

    private void saveToUri(Uri uri) {
        try {
            OutputStream os = getContentResolver().openOutputStream(uri);
            if (os != null) {
                BufferedWriter w = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                w.write(editor.getText().toString());
                w.close();
                os.close();
                currentUri = uri;
                status.setText("تم الحفظ: " + uri.toString());
                Toast.makeText(this, "تم الحفظ", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في الحفظ: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openFromUri(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            if (is != null) {
                BufferedReader r = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append("\n");
                r.close();
                is.close();
                editor.setText(sb.toString());
                currentUri = uri;
                updateStats();
                status.setText("تم الفتح: " + uri.toString());
            }
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في الفتح: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void updateStats() {
        String t = editor.getText().toString();
        int lines = t.split("\n").length;
        int words = t.trim().isEmpty() ? 0 : t.trim().split("\\s+").length;
        int chars = t.length();
        stats.setText(String.format(Locale.getDefault(), "أسطر: %d | كلمات: %d | أحرف: %d", lines, words, chars));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;
            if (requestCode == OPEN) openFromUri(uri);
            if (requestCode == SAVE) saveToUri(uri);
        }
    }
}
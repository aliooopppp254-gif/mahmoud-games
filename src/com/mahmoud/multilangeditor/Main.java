package com.mahmoud.multilangeditor;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Main extends Activity {

    private EditText codeEditor;
    private TextView statusBar;
    private TextView statsView;
    private Spinner languageSpinner;
    private Button saveButton;
    private Button runButton;
    private Button newButton;
    private Button openButton;

    private File currentFile = null;
    private boolean isChanged = false;

    private static final int REQUEST_OPEN_FILE = 1001;
    private static final int REQUEST_SAVE_FILE = 1002;

    private String[] languages = {"بايثون (Python)", "جافا سكريبت (JavaScript)", "إتش تي إم إل (HTML)", "سي إس إس (CSS)", "سي بلاس بلاس (C++)", "جافا (Java)", "بي إتش بي (PHP)"};
    private String[] languageExtensions = {".py", ".js", ".html", ".css", ".cpp", ".java", ".php"};
    private String[] languageNamesEn = {"python", "javascript", "html", "css", "cpp", "java", "php"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

        codeEditor = findViewById(R.id.codeEditor);
        statusBar = findViewById(R.id.statusBar);
        statsView = findViewById(R.id.statsView);
        languageSpinner = findViewById(R.id.languageSpinner);
        saveButton = findViewById(R.id.saveButton);
        runButton = findViewById(R.id.runButton);
        newButton = findViewById(R.id.newButton);
        openButton = findViewById(R.id.openButton);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languages);
        languageSpinner.setAdapter(adapter);

        codeEditor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                isChanged = true;
                updateStats();
                updateStatus("تم تعديل النص");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        newButton.setOnClickListener(v -> newFile());
        openButton.setOnClickListener(v -> openFile());
        saveButton.setOnClickListener(v -> saveFile());
        runButton.setOnClickListener(v -> runCode());

        updateStats();
        updateStatus("جاهز — محرر أكواد متعدد اللغات للمبتدئين");
    }

    private void newFile() {
        if (isChanged && !confirmDiscard()) return;
        codeEditor.setText("");
        currentFile = null;
        isChanged = false;
        updateStats();
        updateStatus("ملف جديد");
    }

    private boolean confirmDiscard() {
        return true; // يمكن إضافة مربع حوار هنا إذا لزم الأمر
    }

    private void openFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_OPEN_FILE);
    }

    private void saveFile() {
        if (currentFile != null) {
            writeToFile(currentFile);
        } else {
            saveAsFile();
        }
    }

    private void saveAsFile() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        String ext = languageExtensions[languageSpinner.getSelectedItemPosition()];
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_TITLE, "كودي" + ext);
        startActivityForResult(intent, REQUEST_SAVE_FILE);
    }

    private void writeToFile(File file) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write(codeEditor.getText().toString());
            writer.close();
            currentFile = file;
            isChanged = false;
            updateStatus("تم الحفظ في: " + file.getName());
            Toast.makeText(this, "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "فشل الحفظ: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void runCode() {
        String code = codeEditor.getText().toString().trim();
        if (code.isEmpty()) {
            Toast.makeText(this, "اكتب كود أولاً", Toast.LENGTH_SHORT).show();
            return;
        }

        String lang = languageNamesEn[languageSpinner.getSelectedItemPosition()];

        if (lang.equals("python")) {
            // محاكاة تشغيل بايثون (للعرض فقط، لا يمكن تشغيل بايثون حقيقي داخل APK بدون أدوات إضافية)
            Toast.makeText(this, "كود بايثون جاهز — انسخه وشغله على جهاز الكمبيوتر", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "اللغة " + lang + " مدعومة للتحرير — شغّلها على جهاز الكمبيوتر", Toast.LENGTH_LONG).show();
        }
    }

    private void updateStats() {
        String text = codeEditor.getText().toString();
        int lines = text.split("\n").length;
        int words = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
        int chars = text.length();
        statsView.setText(String.format(Locale.getDefault(), "أسطر: %d | كلمات: %d | أحرف: %d", lines, words, chars));
    }

    private void updateStatus(String msg) {
        statusBar.setText(msg);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;

            if (requestCode == REQUEST_OPEN_FILE) {
                try {
                    BufferedReader reader = new BufferedReader(new FileReader(new File(uri.getPath())));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    reader.close();
                    codeEditor.setText(sb.toString());
                    currentFile = new File(uri.getPath());
                    isChanged = false;
                    updateStats();
                    updateStatus("تم فتح: " + currentFile.getName());
                } catch (Exception e) {
                    // محاولة قراءة عبر content resolver
                    try {
                        BufferedReader reader = new BufferedReader(new java.io.InputStreamReader(getContentResolver().openInputStream(uri)));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sb.append(line).append("\n");
                        }
                        reader.close();
                        codeEditor.setText(sb.toString());
                        currentFile = new File(uri.getPath());
                        isChanged = false;
                        updateStats();
                        updateStatus("تم فتح: " + currentFile.getName());
                    } catch (Exception ex) {
                        Toast.makeText(this, "فشل فتح الملف: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            } else if (requestCode == REQUEST_SAVE_FILE) {
                try {
                    BufferedWriter writer = new BufferedWriter(new FileWriter(new File(uri.getPath())));
                    writer.write(codeEditor.getText().toString());
                    writer.close();
                    currentFile = new File(uri.getPath());
                    isChanged = false;
                    updateStatus("تم الحفظ في: " + currentFile.getName());
                    Toast.makeText(this, "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show();
                } catch (IOException e) {
                    Toast.makeText(this, "فشل الحفظ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            Toast.makeText(this, "MultiLang Code Editor — للمبتدئين\nبإعداد محمود — باني آلات تتنفس كود", Toast.LENGTH_LONG).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
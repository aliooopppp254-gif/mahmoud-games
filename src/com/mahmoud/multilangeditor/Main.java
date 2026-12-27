package com.mahmoud.multilangeditor;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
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

    private Uri currentUri = null;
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

        // بناء واجهة المستخدم برمجياً بدون XML
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 16);

        // شريط الأدوات العلوي
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        newButton = new Button(this);
        newButton.setText("جديد");
        openButton = new Button(this);
        openButton.setText("فتح");
        saveButton = new Button(this);
        saveButton.setText("حفظ");
        runButton = new Button(this);
        runButton.setText("تشغيل");

        topBar.addView(newButton);
        topBar.addView(openButton);
        topBar.addView(saveButton);
        topBar.addView(runButton);

        root.addView(topBar);

        // اختيار اللغة
        languageSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languages);
        languageSpinner.setAdapter(adapter);
        root.addView(languageSpinner);

        // محرر الكود
        codeEditor = new EditText(this);
        codeEditor.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f));
        codeEditor.setMinLines(20);
        codeEditor.setHorizontallyScrolling(true);
        codeEditor.setText("أهلاً بك في محرر الأكواد متعدد اللغات\nاكتب كودك هنا...");
        root.addView(codeEditor);

        // إحصائيات وحالة
        statsView = new TextView(this);
        statsView.setText("أسطر: 1 | كلمات: 0 | أحرف: 0");
        root.addView(statsView);

        statusBar = new TextView(this);
        statusBar.setText("جاهز — محرر أكواد متعدد اللغات للمبتدئين");
        root.addView(statusBar);

        setContentView(root);

        // الأحداث
        codeEditor.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                isChanged = true;
                updateStats();
                updateStatus("تم تعديل النص");
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        newButton.setOnClickListener(v -> newFile());
        openButton.setOnClickListener(v -> openFile());
        saveButton.setOnClickListener(v -> saveFile());
        runButton.setOnClickListener(v -> runCode());

        updateStats();
        updateStatus("جاهز — محرر أكواد متعدد اللغات للمبتدئين");
    }

    private void newFile() {
        codeEditor.setText("");
        currentUri = null;
        isChanged = false;
        updateStats();
        updateStatus("ملف جديد");
    }

    private void openFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_OPEN_FILE);
    }

    private void saveFile() {
        if (currentUri != null) {
            writeToUri(currentUri);
        } else {
            saveAsFile();
        }
    }

    private void saveAsFile() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        String ext = languageExtensions[languageSpinner.getSelectedItemPosition()];
        intent.putExtra(Intent.EXTRA_TITLE, "كودي" + ext);
        startActivityForResult(intent, REQUEST_SAVE_FILE);
    }

    private void writeToUri(Uri uri) {
        try {
            OutputStream outputStream = getContentResolver().openOutputStream(uri);
            if (outputStream != null) {
                BufferedWriter writer = new BufferedWriter(new java.io.OutputStreamWriter(outputStream, "UTF-8"));
                writer.write(codeEditor.getText().toString());
                writer.close();
                outputStream.close();
                currentUri = uri;
                isChanged = false;
                updateStatus("تم الحفظ في: " + uri.toString());
                Toast.makeText(this, "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "فشل الحفظ: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void readFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();
                inputStream.close();
                codeEditor.setText(sb.toString());
                currentUri = uri;
                isChanged = false;
                updateStats();
                updateStatus("تم فتح: " + uri.toString());
            }
        } catch (IOException e) {
            Toast.makeText(this, "فشل فتح الملف: " + e.getMessage(), Toast.LENGTH_LONG).show();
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
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;

            if (requestCode == REQUEST_OPEN_FILE) {
                readFromUri(uri);
            } else if (requestCode == REQUEST_SAVE_FILE) {
                writeToUri(uri);
            }
        }
    }
}
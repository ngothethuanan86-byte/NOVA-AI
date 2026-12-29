
package vn.nova.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONArray;

public class MainActivity extends Activity {

    private LinearLayout messages;
    private EditText input;
    private ScrollView scroll;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private SharedPreferences prefs;

    private static final int MIC_PERMISSION = 100;
    private final int blue = Color.rgb(40, 130, 255);
    private final int white = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("NOVA_MEMORY", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 12, 12, 10);
        root.setBackgroundColor(Color.rgb(10, 15, 30));

        TextView title = new TextView(this);
        title.setText("✦ NOVA AI");
        title.setTextSize(28);
        title.setTextColor(white);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, 18, 10, 5);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR INTELLIGENT ASSISTANT");
        subtitle.setTextColor(blue);
        subtitle.setTextSize(11);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(5, 0, 5, 15);
        root.addView(subtitle);

        scroll = new ScrollView(this);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(5, 10, 5, 10);

        scroll.addView(messages);

        root.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(4, 10, 4, 5);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(white);
        input.setHintTextColor(Color.LTGRAY);
        input.setHint("Nhập câu hỏi cho NOVA...");
        input.setTextSize(15);
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        input.setPadding(15, 5, 15, 5);
        input.setBackground(makeBackground(
                Color.rgb(30, 40, 60), 25));

        bottom.addView(input,
                new LinearLayout.LayoutParams(0, 52, 1));

        Button mic = new Button(this);
        mic.setText("🎙");
        mic.setTextSize(17);
        bottom.addView(mic);

        Button send = new Button(this);
        send.setText("GỬI");
        send.setTextColor(white);
        send.setBackground(makeBackground(blue, 22));
        bottom.addView(send);

        mic.setOnClickListener(v -> startVoice());
        send.setOnClickListener(v -> sendMessage());

        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        root.addView(bottom);
        setContentView(root);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("vi", "VN"));
            }
        });

        loadHistory();

        if (messages.getChildCount() == 0) {
            addMessage(
                    "Xin chào! Tôi là NOVA AI.\n\n" +
                    "Tôi sẵn sàng hỗ trợ bạn. " +
                    "Hãy nhập câu hỏi hoặc nhấn micro!",
                    true);
        }

        setupVoice();
    }

    private GradientDrawable makeBackground(
            int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        return bg;
    }

    private void addMessage(String text, boolean isAI) {
        TextView message = new TextView(this);
        message.setText(text);
        message.setTextSize(16);
        message.setTextColor(white);
        message.setPadding(15, 12, 15, 12);

        int color = isAI
                ? Color.rgb(25, 45, 75)
                : Color.rgb(35, 100, 200);

        message.setBackground(makeBackground(color, 20));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-2, -2);

        params.setMargins(5, 7, 5, 7);
        params.gravity = isAI ? Gravity.LEFT : Gravity.RIGHT;

        message.setMaxWidth((int) (
                getResources().getDisplayMetrics().widthPixels * 0.8));

        messages.addView(message, params);

        scroll.post(() ->
                scroll.fullScroll(View.FOCUS_DOWN));

        saveHistory();
    }

    private void sendMessage() {
        String text = input.getText().toString().trim();

        if (text.isEmpty()) return;

        addMessage("Bạn: " + text, false);
        input.setText("");

        String reply =
                "NOVA AI đã nhận được câu hỏi của bạn. " +
                "Đây là phiên bản thử nghiệm. " +
                "AI thực sự sẽ được kết nối ở bước tiếp theo.";

        addMessage("NOVA: " + reply, true);
        speak(reply);
    }

    private void setupVoice() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            return;
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(this);

        recognizer.setRecognitionListener(
                new RecognitionListener() {

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> data =
                        results.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION);

                if (data != null && !data.isEmpty()) {
                    input.setText(data.get(0));
                    input.setSelection(input.length());
                }
            }

            @Override
            public void onReadyForSpeech(Bundle b) {}

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float r) {}

            @Override
            public void onBufferReceived(byte[] b) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int e) {
                Toast.makeText(MainActivity.this,
                        "Không nhận diện được giọng nói",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onPartialResults(Bundle b) {}

            @Override
            public void onEvent(int a, Bundle b) {}
        });
    }

    private void startVoice() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    MIC_PERMISSION);
            return;
        }

        if (recognizer == null) {
            Toast.makeText(this,
                    "Thiết bị chưa hỗ trợ nhận diện giọng nói",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "vi-VN");

        recognizer.startListening(intent);
    }

    private void speak(String text) {
        if (tts != null) {
            tts.speak(text,
                    TextToSpeech.QUEUE_FLUSH,
                    null, "NOVA_SPEECH");
        }
    }

    private void saveHistory() {
        JSONArray history = new JSONArray();

        for (int i = 0; i < messages.getChildCount(); i++) {
            TextView view = (TextView) messages.getChildAt(i);
            history.put(view.getText().toString());
        }

        prefs.edit()
                .putString("history", history.toString())
                .apply();
    }

    private void loadHistory() {
        String saved = prefs.getString("history", "");

        if (saved.isEmpty()) return;

        try {
            JSONArray history = new JSONArray(saved);

            for (int i = 0; i < history.length(); i++) {
                String text = history.getString(i);

                addMessage(text, text.startsWith("NOVA:"));
            }
        } catch (Exception e) {
            prefs.edit().remove("history").apply();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == MIC_PERMISSION
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoice();
        }
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) {
            recognizer.destroy();
        }

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
}

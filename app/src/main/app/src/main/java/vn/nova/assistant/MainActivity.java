package vn.nova.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private LinearLayout root;
    private LinearLayout messages;
    private EditText input;
    private ScrollView scroll;
    private SharedPreferences prefs;

    private SpeechRecognizer recognizer;
    private TextToSpeech tts;

    private boolean ttsReady = false;
    private boolean loadingHistory = false;

    private static final int MIC_PERMISSION = 100;
    private static final int WHITE = Color.WHITE;
    private static final int BLUE = Color.rgb(40, 130, 255);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
                "NOVA_MEMORY", MODE_PRIVATE);

        createInterface();

        loadingHistory = true;
        loadHistory();
        loadingHistory = false;

        if (messages.getChildCount() == 0) {
            addMessage(
                "NOVA: Xin chào! Tôi là NOVA AI.\n\n"
                + "Hãy nhập câu hỏi hoặc nhấn micro.",
                true
            );
        }

        try {
            setupVoice();
            setupTTS();
        } catch (Exception ignored) {
            Toast.makeText(this,
                    "Một số tính năng giọng nói chưa sẵn sàng",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void createInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 12, 12, 10);
        root.setBackgroundColor(Color.rgb(10, 15, 30));

        TextView title = new TextView(this);
        title.setText("✦ NOVA AI");
        title.setTextSize(28);
        title.setTextColor(WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, 18, 10, 5);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR INTELLIGENT ASSISTANT");
        subtitle.setTextColor(BLUE);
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
        input.setTextColor(WHITE);
        input.setHintTextColor(Color.LTGRAY);
        input.setHint("Nhập câu hỏi cho NOVA...");
        input.setTextSize(15);
        input.setPadding(15, 5, 15, 5);
        input.setBackground(makeBackground(
                Color.rgb(30, 40, 60), 25));

        bottom.addView(input,
                new LinearLayout.LayoutParams(0, 52, 1));

        Button mic = new Button(this);
        mic.setText("🎙");
        mic.setTextSize(17);
        mic.setOnClickListener(v -> startVoice());
        bottom.addView(mic);

        Button send = new Button(this);
        send.setText("GỬI");
        send.setTextColor(WHITE);
        send.setBackground(makeBackground(BLUE, 22));
        send.setOnClickListener(v -> sendMessage());
        bottom.addView(send);

        root.addView(bottom);

        setContentView(root);
    }

    private GradientDrawable makeBackground(
            int color, int radius) {

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        return bg;
    }

    private void addMessage(
            String text, boolean isAI) {

        TextView message = new TextView(this);
        message.setText(text);
        message.setTextSize(16);
        message.setTextColor(WHITE);
        message.setPadding(15, 12, 15, 12);

        message.setBackground(makeBackground(
                isAI
                ? Color.rgb(25, 45, 75)
                : Color.rgb(35, 100, 200),
                20));

        message.setMaxWidth(
                (int) (getResources()
                .getDisplayMetrics().widthPixels * 0.8));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-2, -2);

        params.setMargins(5, 7, 5, 7);
        params.gravity = isAI
                ? Gravity.LEFT
                : Gravity.RIGHT;

        messages.addView(message, params);

        scroll.post(() ->
                scroll.fullScroll(View.FOCUS_DOWN));

        if (!loadingHistory) {
            saveHistory();
        }
    }

    private void sendMessage() {

        String text = input.getText()
                .toString().trim();

        if (text.isEmpty()) return;

        addMessage("Bạn: " + text, false);
        input.setText("");

        String reply =
                "NOVA đã nhận được câu hỏi của bạn. "
                + "Hiện tôi đang hoạt động ở chế độ thử nghiệm.";

        addMessage("NOVA: " + reply, true);
        speak(reply);
    }

    private void setupVoice() {

        if (!SpeechRecognizer
                .isRecognitionAvailable(this)) {
            return;
        }

        recognizer =
                SpeechRecognizer.createSpeechRecognizer(this);

        recognizer.setRecognitionListener(
                new RecognitionListener() {

            @Override
            public void onResults(Bundle results) {

                ArrayList<String> data =
                        results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);

                if (data != null && !data.isEmpty()) {
                    input.setText(data.get(0));
                    input.setSelection(
                            input.getText().length());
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
            public void onPartialResults(Bundle b) {}

            @Override
            public void onEvent(int a, Bundle b) {}

            @Override
            public void onError(int error) {
                Toast.makeText(
                    MainActivity.this,
                    "Không nhận diện được giọng nói",
                    Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void setupTTS() {

        tts = new TextToSpeech(this, status -> {

            if (status == TextToSpeech.SUCCESS
                    && tts != null) {

                int result = tts.setLanguage(
                        new Locale("vi", "VN"));

                ttsReady =
                        result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    private void startVoice() {

        if (checkSelfPermission(
                Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{
                    Manifest.permission.RECORD_AUDIO
                },
                MIC_PERMISSION
            );

            return;
        }

        if (recognizer == null) {
            Toast.makeText(this,
                "Thiết bị chưa hỗ trợ nhận diện giọng nói",
                Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Intent intent = new Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

            intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

            intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "vi-VN");

            recognizer.startListening(intent);

            Toast.makeText(this,
                    "Đang nghe...",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this,
                    "Không thể mở micro",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void speak(String text) {

        if (tts != null && ttsReady) {
            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "NOVA_SPEECH"
            );
        }
    }

    private void saveHistory() {

        JSONArray history = new JSONArray();

        for (int i = 0;
             i < messages.getChildCount(); i++) {

            View view = messages.getChildAt(i);

            if (view instanceof TextView) {
                history.put(
                    ((TextView) view).getText().toString()
                );
            }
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

                boolean isAI =
                        !text.startsWith("Bạn:");

                addMessage(text, isAI);
            }

        } catch (Exception e) {
            messages.removeAllViews();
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
                && grantResults[0]
                == PackageManager.PERMISSION_GRANTED) {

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

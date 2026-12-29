
package vn.nova.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    LinearLayout messages;
    EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(15, 18, 32));

        TextView title = new TextView(this);
        title.setText("✦ NOVA AI");
        title.setTextSize(27);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(15, 25, 15, 25);

        root.addView(title);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(15, 15, 15, 15);

        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        TextView welcome = new TextView(this);
        welcome.setText("Xin chào! Tôi là NOVA AI.\nBạn cần tôi giúp gì hôm nay?");
        welcome.setTextColor(Color.WHITE);
        welcome.setTextSize(18);
        welcome.setPadding(15, 20, 15, 20);
        messages.addView(welcome);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setPadding(10, 10, 10, 15);

        input = new EditText(this);
        input.setHint("Nhập tin nhắn...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setSingleLine(true);

        bottom.addView(input, new LinearLayout.LayoutParams(
            0, -2, 1
        ));

        Button send = new Button(this);
        send.setText("Gửi");
        bottom.addView(send);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();

            if (!message.isEmpty()) {
                addMessage("Bạn: " + message);
                addMessage("NOVA AI: Tôi đã nhận được tin nhắn của bạn!");
                input.setText("");
            }
        });

        root.addView(bottom);
        setContentView(root);
    }

    void addMessage(String text) {
        TextView message = new TextView(this);
        message.setText(text);
        message.setTextColor(Color.WHITE);
        message.setTextSize(16);
        message.setPadding(12, 15, 12, 15);
        messages.addView(message);
    }
}

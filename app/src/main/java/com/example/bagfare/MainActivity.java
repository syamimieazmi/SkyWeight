package com.example.bagfare;

import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.math.*;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    LinearLayout root, body;
    EditText weight, rate;
    RadioButton business;
    TextView result;
    boolean info;

    static final String URL = "https://github.com/syamimieazmi/SkyWeight";
    final int teal = 0xff183B56;

    int dp(int n) {
        return Math.round(getResources().getDisplayMetrics().density*n);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);

        if (getSupportActionBar()!=null)
            getSupportActionBar().hide();

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        setContentView(root);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root,(v,i)->{
            androidx.core.graphics.Insets b=i.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left,b.top,b.right,b.bottom);
            return i;
        });

        Toolbar bar = new Toolbar(this);
        bar.setBackgroundColor(teal);
        bar.setTitleTextColor(-1);
        bar.setTitle("SkyWeight");
        root.addView(bar);

        bar.getMenu().add("Share")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        bar.getMenu().add("About");

        bar.setOnMenuItemClickListener(m -> {
            if ("Share".contentEquals(m.getTitle()))
                share();
            else
                about();

            return true;
        });

        ScrollView scroll = new ScrollView(this);
        root.addView(scroll);

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20),dp(16),dp(20),dp(20));
        scroll.addView(body);

        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (info) {
                            form();
                        } else {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                });

        form();
    }

    void form() {
        info = false;
        body.removeAllViews();
        getLayoutInflater().inflate(R.layout.form_visit, body, true);

        weight = body.findViewById(R.id.weight);
        rate = body.findViewById(R.id.rate);
        business = body.findViewById(R.id.business);
        result = body.findViewById(R.id.result);

        Button calculateButton = body.findViewById(R.id.calculateFee);
        calculateButton.setOnClickListener(view -> calculate());
    }

    TextView label(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(18);
        body.addView(v);
        return v;
    }

    Button button(String title, Runnable task) {
        Button b = new Button(this);
        b.setText(title);
        body.addView(b);
        b.setOnClickListener(v -> task.run());
        return b;
    }

    BigDecimal read(EditText field) {
        try {
            BigDecimal n = new BigDecimal(field.getText().toString().trim());
            if (n.signum() >= 0) return n;
        } catch (NumberFormatException ignored) {
            // A blank field or an incomplete decimal needs correction.
        }
        field.setError("Enter zero or a positive number, e.g. 12.5");
        field.requestFocus();
        return null;
    }

    String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    void calculate() {
        result.setText("");
        BigDecimal kg = read(weight);
        if (kg == null) return;

        BigDecimal price = read(rate);
        if (price == null) return;

        BigDecimal limit = BigDecimal.valueOf(business.isChecked() ? 40 : 20);
        BigDecimal excess = kg.subtract(limit).max(BigDecimal.ZERO);
        BigDecimal fee = excess.multiply(price);
        BigDecimal total = fee.multiply(new BigDecimal("1.08"));

        result.setText("Excess weight: " + excess.stripTrailingZeros().toPlainString()
                + " kg\nExcess charge: RM " + money(fee)
                + "\nTotal payable: RM " + money(total));
    }

    void about() {
        info = true;
        body.removeAllViews();

        label("About SkyWeight");
        label("An excess baggage fee estimator for ICT602.");
        label("Developer: NOR SYAMIMIE BINTI AZMI");
        label("Group: D1CDCS2405B");
        label("Student number: 2024801006");
        label("Programme code: CDCS240");
        label("Copyright 2026 NOR SYAMIMIE BINTI AZMI");

        TextView link = label(URL);

        android.text.util.Linkify.addLinks(link,
                android.text.util.Linkify.WEB_URLS);

        link.setMovementMethod(
                android.text.method.LinkMovementMethod.getInstance());

        button("Back to calculator", this::form);
    }


    void share() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, URL);

        startActivity(Intent.createChooser(send, "Share SkyWeight"));
    }
}
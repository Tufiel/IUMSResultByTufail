package com.iumsresultbytufail;

import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.*;

public class ResultActivity extends AppCompatActivity {

    WebView webView;
    FloatingActionButton btnFetch;
    TextView closeBtn;
    View resultPopup;
    LinearLayout resultContainer;

    OkHttpClient client = new OkHttpClient();

    String BASE = "https://iums.kuk.ac.in";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        webView = findViewById(R.id.webView);
        btnFetch = findViewById(R.id.btnFetch);
        closeBtn = findViewById(R.id.closeBtn);
        resultPopup = findViewById(R.id.resultPopup);
        resultContainer = findViewById(R.id.resultContainer);

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (url.contains("aflsStudentResultReport.htm")) {
                    btnFetch.setVisibility(View.VISIBLE);
                } else {
                    btnFetch.setVisibility(View.GONE);
                }
            }
        });

        webView.loadUrl(BASE + "/anon_affiliatedInstituteUserSignup.htm?studType=aflStud");

        btnFetch.setOnClickListener(v -> fetchResult());
        closeBtn.setOnClickListener(v -> resultPopup.setVisibility(View.GONE));
    }

    private void fetchResult() {

        resultPopup.setVisibility(View.VISIBLE);
        resultContainer.removeAllViews();

        String cookies = CookieManager.getInstance().getCookie(BASE);

        if (cookies == null) {
            showMessage("⚠️ Please login first");
            return;
        }

        Request request = new Request.Builder()
                .url(BASE + "/getDeclaredResult.json?withCourseSelection=false")
                .addHeader("Cookie", cookies)
                .addHeader("User-Agent", "Mozilla/5.0")
                .addHeader("Referer", BASE + "/aflsStudentResultReport.htm")
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> showMessage("❌ Network error"));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body().string();
                runOnUiThread(() -> parse(body));
            }
        });
    }

    private void showMessage(String msg) {
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFFFFFFFF);
        resultContainer.addView(tv);
    }

    private void parse(String json) {
        try {
            JSONArray arr = new JSONArray(json);

            for (int i = 0; i < arr.length(); i++) {

                JSONObject r = arr.getJSONObject(i);

                String sem = r.optString("semName");
                String exam = r.optString("examName");
                String res = r.optString("semesterResult");

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(30, 30, 30, 30);
                card.setBackground(getDrawable(R.drawable.result_card));

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 0, 20);
                card.setLayoutParams(params);

                TextView title = new TextView(this);
                title.setText("Semester " + sem);
                title.setTextColor(0xFFFFFFFF);
                title.setTextSize(16);

                TextView details = new TextView(this);
                details.setText("Exam: " + exam);
                details.setTextColor(0xFFCBD5E1);

                TextView result = new TextView(this);

                if (res.equalsIgnoreCase("Re-appear")) {
                    result.setText("❌ " + res);
                    result.setTextColor(0xFFFF6B6B);
                } else {
                    result.setText("✅ " + res);
                    result.setTextColor(0xFF4ADE80);
                }

                card.addView(title);
                card.addView(details);
                card.addView(result);

                resultContainer.addView(card);
            }

        } catch (Exception e) {
            showMessage("Parsing error");
        }
    }
}
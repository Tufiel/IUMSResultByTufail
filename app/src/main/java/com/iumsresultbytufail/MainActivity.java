package com.iumsresultbytufail;

import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    WebView webView;
    FloatingActionButton btnFetch;
    TextView resultText, closeBtn;
    View resultPopup;

    OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        btnFetch = findViewById(R.id.btnFetch);
        resultText = findViewById(R.id.resultText);
        closeBtn = findViewById(R.id.closeBtn);
        resultPopup = findViewById(R.id.resultPopup);

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // show button only on result page
                if (url.contains("aflsStudentResultReport.htm")) {
                    btnFetch.setVisibility(View.VISIBLE);
                } else {
                    btnFetch.setVisibility(View.GONE);
                }
            }
        });

        webView.loadUrl("https://iums.kuk.ac.in/anon_affiliatedInstituteUserSignup.htm?studType=aflStud");

        btnFetch.setOnClickListener(v -> fetchWithCookies());

        closeBtn.setOnClickListener(v -> resultPopup.setVisibility(View.GONE));
    }

    private void fetchWithCookies() {

        resultPopup.setVisibility(View.VISIBLE);
        resultText.setText("Fetching...");

        // 🔥 Get cookies from WebView session
        CookieManager cookieManager = CookieManager.getInstance();
        String cookies = cookieManager.getCookie("https://iums.kuk.ac.in");

        if (cookies == null) {
            resultText.setText("❌ Not logged in properly.");
            return;
        }

        Request request = new Request.Builder()
                .url("https://iums.kuk.ac.in/getDeclaredResult.json")
                .addHeader("Cookie", cookies)
                .addHeader("User-Agent", "Mozilla/5.0")
                .addHeader("Accept", "application/json, text/plain, */*")
                .addHeader("Referer", "https://iums.kuk.ac.in/aflsStudentResultReport.htm")
                .addHeader("Origin", "https://iums.kuk.ac.in")
                .addHeader("X-Requested-With", "XMLHttpRequest")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        resultText.setText("❌ Network error: " + e.getMessage())
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (!response.isSuccessful()) {
                    runOnUiThread(() ->
                            resultText.setText("❌ Failed: " + response.code())
                    );
                    return;
                }

                String body = response.body().string();

                runOnUiThread(() -> parseAndShow(body));
            }
        });
    }

    private void parseAndShow(String json) {
        try {

            JSONArray arr;

            // handle both object & array
            if (json.trim().startsWith("[")) {
                arr = new JSONArray(json);
            } else {
                arr = new JSONArray();
                arr.put(new JSONObject(json));
            }

            StringBuilder output = new StringBuilder();

            for (int i = 0; i < arr.length(); i++) {

                JSONObject r = arr.getJSONObject(i);

                if (r.optString("resultStatus").contains("PAYMENT")) continue;

                String result = r.optString("semesterResult", "Not Declared");

                output.append("Semester: ").append(r.optString("semName")).append("\n");
                output.append("Exam Type: ").append(r.optString("examTypeKey")).append("\n");
                output.append("Code: ").append(r.optString("esId")).append("\n");
                output.append("Exam Date: ").append(r.optString("examName")).append("\n");

                if ("Re-appear".equalsIgnoreCase(result)) {
                    output.append("Result: ❌ ").append(result).append("\n");
                } else {
                    output.append("Result: ✅ ").append(result).append("\n");
                }

                output.append("\n----------------------\n\n");
            }

            if (output.length() == 0) {
                resultText.setText("No result found.");
            } else {
                resultText.setText(output.toString());
            }

        } catch (Exception e) {
            resultText.setText("⚠️ Parsing error:\n" + e.toString());
        }
    }
}
package com.cybernetethiopia.internet_connectivity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private static final String LOG_TAG = "InternetConnectivity";

    private EditText etNameInput;
    private EditText etEmailInput;
    private TextView tvDisplayResult;
    private Button btnSubmitRegistration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeComponents();
        configureListeners();
    }

    private void initializeComponents() {
        etNameInput = findViewById(R.id.input_user_fullname);
        etEmailInput = findViewById(R.id.input_user_email_addr);
        tvDisplayResult = findViewById(R.id.tv_submission_result);
        btnSubmitRegistration = findViewById(R.id.btn_send_registration);
    }

    private void configureListeners() {
        btnSubmitRegistration.setOnClickListener(v -> performFormSubmission());
    }

    private void performFormSubmission() {
        String userName = etNameInput.getText().toString().trim();
        String userEmail = etEmailInput.getText().toString().trim();

        if (userName.isEmpty() || userEmail.isEmpty()) {
            Toast.makeText(MainActivity.this, "Please enter both name and email", Toast.LENGTH_SHORT).show();
            return;
        }

        new PerformRegisterRequestTask(this).execute("register", userName, userEmail);
    }

    private static class PerformRegisterRequestTask extends AsyncTask<String, Void, String> {

        private final WeakReference<MainActivity> activityRef;

        PerformRegisterRequestTask(MainActivity activity) {
            this.activityRef = new WeakReference<>(activity);
        }

        @Override
        protected String doInBackground(String... params) {
            String actionType = params[0];
            String nameVal = params[1];
            String emailVal = params[2];

            if ("register".equals(actionType)) {
                String[] targetUrls = {
                        "https://abajifartech.com/mad/insert_data.php",
                        "http://abajifartech.com/mad/insert_data.php"
                };

                String lastErrorMessage = "Unable to connect to server.";

                for (String endpointUrl : targetUrls) {
                    try {
                        URL targetUrl = new URL(endpointUrl);

                        HttpURLConnection urlConnection = (HttpURLConnection) targetUrl.openConnection();
                        urlConnection.setRequestMethod("POST");
                        urlConnection.setDoOutput(true);
                        urlConnection.setDoInput(true);
                        urlConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                        urlConnection.setConnectTimeout(10000);
                        urlConnection.setReadTimeout(10000);

                        String payload = "name=" + URLEncoder.encode(nameVal, "UTF-8") +
                                "&email=" + URLEncoder.encode(emailVal, "UTF-8");

                        OutputStream outStream = urlConnection.getOutputStream();
                        outStream.write(payload.getBytes(StandardCharsets.UTF_8));
                        outStream.flush();
                        outStream.close();

                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                        StringBuilder responseBuffer = new StringBuilder();
                        String lineString;

                        while ((lineString = bufferedReader.readLine()) != null) {
                            responseBuffer.append(lineString);
                        }

                        bufferedReader.close();
                        urlConnection.disconnect();

                        return responseBuffer.toString();

                    } catch (Exception e) {
                        Log.e(LOG_TAG, "Error connecting to " + endpointUrl, e);
                        lastErrorMessage = "Error: " + e.getMessage();
                    }
                }

                return lastErrorMessage;
            }

            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            MainActivity activity = activityRef.get();
            if (activity == null || activity.isFinishing()) {
                return;
            }
            if (result != null) {
                activity.tvDisplayResult.setText(result);
            } else {
                activity.tvDisplayResult.setText("Error posting data");
            }
        }
    }
}
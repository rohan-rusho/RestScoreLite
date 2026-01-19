package com.twobyteonw.rockbelt;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextRest, editTextWork;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextRest = findViewById(R.id.editTextRest);
        editTextWork = findViewById(R.id.editTextWork);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRestBalanceScore();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRestBalanceScore() {
        String restStr = editTextRest.getText().toString().trim();
        String workStr = editTextWork.getText().toString().trim();

        if (restStr.isEmpty() || workStr.isEmpty()) {
            Toast.makeText(this, "Enter both rest and work minutes.", Toast.LENGTH_SHORT).show();
            return;
        }

        int rest, work;
        try {
            rest = Integer.parseInt(restStr);
            work = Integer.parseInt(workStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers for both fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rest < 0 || work < 0) {
            resultText = "Minutes can't be negative.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }
        if (rest == 0 && work == 0) {
            resultText = "No rest or work entered.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // Score model: 100 for ideal (1:5 ratio, e.g. 10/50), penalty to 0 if 0 rest or ratio >1:2 or <1:10
        double ideal = work > 0 ? rest / (double) work : 0;
        double score;
        if(rest == 0) {
            score = 0;
        } else if (ideal >= 0.08 && ideal <= 0.2) { // approx 1:12 to 1:5
            score = 100 - Math.abs(0.14 - ideal) * 600; // perfect at 0.14 (1:7)
        } else {
            score = 30 - Math.abs(0.14 - ideal) * 1300; // bad ratio: 1:2 or more, or less than 1:12
        }
        score = Math.max(0, Math.min(score, 100));
        String balance;
        if(score >= 90) {
            balance = "Perfect!";
        } else if(score >= 75) {
            balance = "Good";
        } else if(score >= 60) {
            balance = "Fair";
        } else if(score > 0) {
            balance = "Low";
        } else {
            balance = "Very Low";
        }
        DecimalFormat df = new DecimalFormat("#");
        resultText = "Rest Balance Score: " + df.format(score) + " (" + balance + ")";
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RestScoreLite Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextRest.setText("");
        editTextWork.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
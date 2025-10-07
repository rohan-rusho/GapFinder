package com.emirhany.besiktaswp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import androidx.cardview.widget.CardView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private Button btnStartDate, btnEndDate, btnCalculate, btnCopy, btnShare, btnDelete;
    private CardView deleteCard, copyCard, shareCard;
    private TextView textResultDays, textResultWeeks, textResultMonths;
    private Calendar startDate, endDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnStartDate = findViewById(R.id.btnStartDate);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnDelete = findViewById(R.id.btnDelete);

        deleteCard = findViewById(R.id.deleteCard);
        copyCard = findViewById(R.id.copyCard);
        shareCard = findViewById(R.id.shareCard);

        textResultDays = findViewById(R.id.textResultDays);
        textResultWeeks = findViewById(R.id.textResultWeeks);
        textResultMonths = findViewById(R.id.textResultMonths);

        // Hide delete/copy/share buttons on start
        setActionButtonsVisible(false);

        btnStartDate.setOnClickListener(v -> showDatePicker(true));
        btnEndDate.setOnClickListener(v -> showDatePicker(false));
        btnCalculate.setOnClickListener(v -> calculateGap());

        btnCopy.setOnClickListener(v -> {
            String result = getResultText();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("GapFinder Result", result);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
        });

        btnShare.setOnClickListener(v -> {
            String result = getResultText();
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, result);
            startActivity(Intent.createChooser(intent, "Share via"));
        });

        btnDelete.setOnClickListener(v -> deleteResults());
    }

    private void setActionButtonsVisible(boolean visible) {
        int v = visible ? View.VISIBLE : View.GONE;
        deleteCard.setVisibility(v);
        btnDelete.setVisibility(v);
        copyCard.setVisibility(v);
        btnCopy.setVisibility(v);
        shareCard.setVisibility(v);
        btnShare.setVisibility(v);
    }

    private void showDatePicker(boolean isStart) {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(y, m, d, 0, 0, 0);
            if (isStart) {
                startDate = picked;
                btnStartDate.setText(String.format("%02d/%02d/%04d", d, m+1, y));
            } else {
                endDate = picked;
                btnEndDate.setText(String.format("%02d/%02d/%04d", d, m+1, y));
            }
        }, year, month, day);

        dpd.show();
    }

    private void calculateGap() {
        if (startDate == null || endDate == null) {
            Toast.makeText(this, "Please select both dates.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (endDate.before(startDate)) {
            Toast.makeText(this, "End Date must be after Start Date.", Toast.LENGTH_SHORT).show();
            return;
        }

        long millisDiff = endDate.getTimeInMillis() - startDate.getTimeInMillis();
        long days = millisDiff / (1000 * 60 * 60 * 24);
        double weeks = days / 7.0;
        double months = days / 30.4375; // Average days in a month

        textResultDays.setText("Days: " + days);
        textResultWeeks.setText("Weeks: " + String.format("%.2f", weeks));
        textResultMonths.setText("Months: " + String.format("%.2f", months));

        setActionButtonsVisible(true); // Show buttons after calculation
    }

    private String getResultText() {
        return textResultDays.getText().toString() + "\n"
                + textResultWeeks.getText().toString() + "\n"
                + textResultMonths.getText().toString();
    }

    private void deleteResults() {
        textResultDays.setText("Days: -");
        textResultWeeks.setText("Weeks: -");
        textResultMonths.setText("Months: -");
        btnStartDate.setText("Select Start Date");
        btnEndDate.setText("Select End Date");
        startDate = null;
        endDate = null;
        setActionButtonsVisible(false);
        Toast.makeText(this, "Results deleted.", Toast.LENGTH_SHORT).show();
    }
}
package com.ejigboyenewsongjesuloluwa.scicalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult, tvMode, tvDegToggle;
    private StringBuilder expression = new StringBuilder();
    private boolean isDegree = false; // false = RAD, true = DEG

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        tvMode = findViewById(R.id.tvMode);
        tvDegToggle = findViewById(R.id.tvDegToggle);

        setupNumberAndOpButtons();
        setupScientificButtons();
        setupControlButtons();
        updateModeLabels();
    }

    // ---------- BUTTON WIRING ----------

    private void setupNumberAndOpButtons() {
        int[] numIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        for (int id : numIds) {
            Button b = findViewById(id);
            b.setOnClickListener(v -> appendToExpression(((Button) v).getText().toString()));
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> appendToExpression("."));
        findViewById(R.id.btnOpenParen).setOnClickListener(v -> appendToExpression("("));
        findViewById(R.id.btnCloseParen).setOnClickListener(v -> appendToExpression(")"));
        findViewById(R.id.btnPlus).setOnClickListener(v -> appendToExpression("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> appendToExpression("-"));
        findViewById(R.id.btnMul).setOnClickListener(v -> appendToExpression("*"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> appendToExpression("/"));
        findViewById(R.id.btnExp).setOnClickListener(v -> appendToExpression("E"));
    }

    private void setupScientificButtons() {
        findViewById(R.id.btnSin).setOnClickListener(v -> appendToExpression("sin("));
        findViewById(R.id.btnCos).setOnClickListener(v -> appendToExpression("cos("));
        findViewById(R.id.btnTan).setOnClickListener(v -> appendToExpression("tan("));
        findViewById(R.id.btnLog).setOnClickListener(v -> appendToExpression("log("));
        findViewById(R.id.btnLn).setOnClickListener(v -> appendToExpression("ln("));

        findViewById(R.id.btnAsin).setOnClickListener(v -> appendToExpression("asin("));
        findViewById(R.id.btnAcos).setOnClickListener(v -> appendToExpression("acos("));
        findViewById(R.id.btnAtan).setOnClickListener(v -> appendToExpression("atan("));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> appendToExpression("sqrt("));
        findViewById(R.id.btnSq).setOnClickListener(v -> appendToExpression("^2"));

        findViewById(R.id.btnSinh).setOnClickListener(v -> appendToExpression("sinh("));
        findViewById(R.id.btnCosh).setOnClickListener(v -> appendToExpression("cosh("));
        findViewById(R.id.btnTanh).setOnClickListener(v -> appendToExpression("tanh("));
        findViewById(R.id.btnCube).setOnClickListener(v -> appendToExpression("^3"));
        findViewById(R.id.btnInv).setOnClickListener(v -> appendToExpression("^-1"));

        findViewById(R.id.btnFact).setOnClickListener(v -> appendToExpression("!"));
        findViewById(R.id.btnNpr).setOnClickListener(v -> appendToExpression(" nPr "));
        findViewById(R.id.btnNcr).setOnClickListener(v -> appendToExpression(" nCr "));
        findViewById(R.id.btnPi).setOnClickListener(v -> appendToExpression("pi"));
        findViewById(R.id.btnE).setOnClickListener(v -> appendToExpression("e"));

        findViewById(R.id.btnPercent).setOnClickListener(v -> appendToExpression("%"));
        findViewById(R.id.btnAbs).setOnClickListener(v -> appendToExpression("abs("));
        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> toggleSign());
    }

    private void setupControlButtons() {
        findViewById(R.id.btnAC).setOnClickListener(v -> clearAll());
        findViewById(R.id.btnBackspace).setOnClickListener(v -> backspace());
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculateResult());

        View.OnClickListener toggle = v -> {
            isDegree = !isDegree;
            updateModeLabels();
        };
        tvMode.setOnClickListener(toggle);
        tvDegToggle.setOnClickListener(toggle);
    }

    private void updateModeLabels() {
        if (isDegree) {
            tvMode.setText("DEG");
            tvDegToggle.setText("→ RAD");
        } else {
            tvMode.setText("RAD");
            tvDegToggle.setText("→ DEG");
        }
    }

    // ---------- EXPRESSION HANDLING ----------

    private void appendToExpression(String s) {
        expression.append(s);
        tvExpression.setText(expression.toString());
    }

    private void toggleSign() {
        if (tvResult.getText().toString().equals("0") && expression.length() == 0) return;
        if (expression.length() > 0) {
            String cur = expression.toString();
            if (cur.startsWith("-(") && cur.endsWith(")")) {
                expression = new StringBuilder(cur.substring(2, cur.length() - 1));
            } else {
                expression = new StringBuilder("-(" + cur + ")");
            }
            tvExpression.setText(expression.toString());
        }
    }

    private void clearAll() {
        expression.setLength(0);
        tvExpression.setText("");
        tvResult.setText("0");
    }

    private void backspace() {
        if (expression.length() > 0) {
            expression.deleteCharAt(expression.length() - 1);
            tvExpression.setText(expression.toString());
        }
    }

    private void calculateResult() {
        String expr = expression.toString();
        if (expr.trim().isEmpty()) return;
        try {
            double result = new ExpressionEvaluator(expr, isDegree).evaluate();
            String formatted = formatResult(result);
            tvResult.setText(formatted);
        } catch (Exception e) {
            tvResult.setText("Error");
        }
    }

    private String formatResult(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "Error";
        if (value == Math.floor(value) && !Double.isInfinite(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.valueOf(roundTo(value, 10));
    }

    private double roundTo(double value, int places) {
        double factor = Math.pow(10, places);
        return Math.round(value * factor) / factor;
    }
}
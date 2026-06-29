package com.ejigboyenewsongjesuloluwa.scicalculator;

public class ExpressionEvaluator {

    private final String expr;
    private int pos = -1;
    private int ch;
    private final boolean degreeMode;

    public ExpressionEvaluator(String expression, boolean degreeMode) {
        this.expr = expression.replace(" ", "");
        this.degreeMode = degreeMode;
    }

    public double evaluate() {
        nextChar();
        double result = parseExpression();
        if (pos < expr.length()) {
            throw new RuntimeException("Unexpected character: " + (char) ch);
        }
        return result;
    }

    private void nextChar() {
        pos++;
        ch = (pos < expr.length()) ? expr.charAt(pos) : -1;
    }

    private boolean eat(int charToEat) {
        while (ch == ' ') nextChar();
        if (ch == charToEat) {
            nextChar();
            return true;
        }
        return false;
    }

    private double parseExpression() {
        double x = parseTerm();
        for (; ; ) {
            if (eat('+')) x += parseTerm();
            else if (eat('-')) x -= parseTerm();
            else return x;
        }
    }

    private double parseTerm() {
        double x = parseFactor();
        for (; ; ) {
            if (eat('*')) x *= parseFactor();
            else if (eat('/')) x /= parseFactor();
            else if (matchKeyword("nPr")) {
                double r = parseFactor();
                x = nPr(x, r);
            } else if (matchKeyword("nCr")) {
                double r = parseFactor();
                x = nCr(x, r);
            } else return x;
        }
    }

    private boolean matchKeyword(String kw) {
        int savedPos = pos;
        int savedCh = ch;
        if (pos >= 0 && pos + kw.length() <= expr.length()
                && expr.substring(pos, pos + kw.length()).equals(kw)) {
            for (int i = 0; i < kw.length(); i++) nextChar();
            return true;
        }
        pos = savedPos;
        ch = savedCh;
        return false;
    }

    private double parseFactor() {
        if (eat('+')) return parseFactor();
        if (eat('-')) return -parseFactor();

        double x = parseBase();

        for (; ; ) {
            if (eat('^')) {
                double exp = parseFactor();
                x = Math.pow(x, exp);
            } else if (eat('!')) {
                x = factorial(x);
            } else if (eat('%')) {
                x = x / 100.0;
            } else {
                break;
            }
        }
        return x;
    }

    private double parseBase() {
        int startPos = this.pos;

        if (eat('(')) {
            double x = parseExpression();
            if (!eat(')')) throw new RuntimeException("Missing closing parenthesis");
            return x;
        }

        if (ch == '.' || (ch >= '0' && ch <= '9')) {
            while (ch == '.' || (ch >= '0' && ch <= '9')) nextChar();
            if (ch == 'E') {
                nextChar();
                if (ch == '-') nextChar();
                while (ch >= '0' && ch <= '9') nextChar();
            }
            return Double.parseDouble(expr.substring(startPos, this.pos));
        }

        if (ch >= 'a' && ch <= 'z') {
            while (ch >= 'a' && ch <= 'z') nextChar();
            String func = expr.substring(startPos, this.pos);

            switch (func) {
                case "pi":
                    return Math.PI;
                case "e":
                    return Math.E;
                case "sqrt":
                    return Math.sqrt(parseFactorArg());
                case "abs":
                    return Math.abs(parseFactorArg());
                case "log":
                    return Math.log10(parseFactorArg());
                case "ln":
                    return Math.log(parseFactorArg());
                case "sin":
                    return Math.sin(toRadians(parseFactorArg()));
                case "cos":
                    return Math.cos(toRadians(parseFactorArg()));
                case "tan":
                    return Math.tan(toRadians(parseFactorArg()));
                case "asin":
                    return fromRadians(Math.asin(parseFactorArg()));
                case "acos":
                    return fromRadians(Math.acos(parseFactorArg()));
                case "atan":
                    return fromRadians(Math.atan(parseFactorArg()));
                case "sinh":
                    return Math.sinh(parseFactorArg());
                case "cosh":
                    return Math.cosh(parseFactorArg());
                case "tanh":
                    return Math.tanh(parseFactorArg());
                default:
                    throw new RuntimeException("Unknown function: " + func);
            }
        }

        throw new RuntimeException("Unexpected character: " + (char) ch);
    }

    private double parseFactorArg() {
        if (eat('(')) {
            double x = parseExpression();
            if (!eat(')')) throw new RuntimeException("Missing closing parenthesis");
            return x;
        }
        return parseFactor();
    }

    private double toRadians(double value) {
        return degreeMode ? Math.toRadians(value) : value;
    }

    private double fromRadians(double value) {
        return degreeMode ? Math.toDegrees(value) : value;
    }

    private double factorial(double n) {
        if (n < 0 || n != Math.floor(n)) throw new RuntimeException("Invalid factorial");
        double result = 1;
        for (int i = 2; i <= (int) n; i++) result *= i;
        return result;
    }

    private double nPr(double n, double r) {
        return factorial(n) / factorial(n - r);
    }

    private double nCr(double n, double r) {
        return factorial(n) / (factorial(r) * factorial(n - r));
    }
}
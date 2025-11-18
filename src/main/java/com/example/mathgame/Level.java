package com.example.mathgame;

public class Level {
    public enum Operation { SUM, SUB, MUL, DIV }

    private final String name;
    private final Operation op;
    private final int terms;
    private final int min;
    private final int max;
    private final double baseSpeed;

    public Level(String name, Operation op, int terms, int min, int max, double baseSpeed) {
        this.name = name;
        this.op = op;
        this.terms = terms;
        this.min = min;
        this.max = max;
        this.baseSpeed = baseSpeed;
    }

    public String getName() { return name; }
    public Operation getOp() { return op; }
    public int getTerms() { return terms; }
    public int getMin() { return min; }
    public int getMax() { return max; }
    public double getBaseSpeed() { return baseSpeed; }
}

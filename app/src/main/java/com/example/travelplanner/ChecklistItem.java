package com.example.travelplanner;

public class ChecklistItem {
    private final int id;
    private final String text;
    private final boolean done;

    public ChecklistItem(int id, String text, boolean done) {
        this.id = id;
        this.text = text;
        this.done = done;
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public boolean isDone() { return done; }
}
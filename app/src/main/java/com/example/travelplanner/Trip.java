package com.example.travelplanner;

public class Trip {
    private int id;
    private String destination;
    private String startDate;
    private String endDate;
    private int budget;

    public Trip(int id, String destination, String startDate, String endDate, int budget) {
        this.id = id;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
    }

    public int getId() { return id; }
    public String getDestination() { return destination; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public int getBudget() { return budget; }
}
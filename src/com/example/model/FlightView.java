package com.example.model;

public class FlightView {
    private int flightId;
    private String flightNo;
    private String startPlace;
    private String endPlace;
    private String startTime;
    private String modelName;
    private String airlineName;
    private double basePrice;
    private int remainingSeats;

    // 构造函数
    public FlightView(int flightId, String flightNo, String startPlace, String endPlace, String startTime, String modelName, String airlineName, double basePrice, int remainingSeats) {
        this.flightId = flightId;
        this.flightNo = flightNo;
        this.startPlace = startPlace;
        this.endPlace = endPlace;
        this.startTime = startTime;
        this.modelName = modelName;
        this.airlineName = airlineName;
        this.basePrice = basePrice;
        this.remainingSeats = remainingSeats;
    }

    // Getter 和 Setter 方法
    public int getFlightId() { return flightId; }
    public String getFlightNo() { return flightNo; }
    public String getStartPlace() { return startPlace; }
    public String getEndPlace() { return endPlace; }
    public String getStartTime() { return startTime; }
    public String getModelName() { return modelName; }
    public String getAirlineName() { return airlineName; }
    public double getBasePrice() { return basePrice; }
    public int getRemainingSeats() { return remainingSeats; }
}
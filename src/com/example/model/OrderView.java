package com.example.model;

public class OrderView {
    private String orderId;
    private String flightNo;
    private String orderTime;
    private double totalMoney;
    private String status;

    public OrderView(String orderId, String flightNo, String orderTime, double totalMoney, String status) {
        this.orderId = orderId;
        this.flightNo = flightNo;
        this.orderTime = orderTime;
        this.totalMoney = totalMoney;
        this.status = status;
    }

    public String getOrderId() { return orderId; }
    public String getFlightNo() { return flightNo; }
    public String getOrderTime() { return orderTime; }
    public double getTotalMoney() { return totalMoney; }
    public String getStatus() { return status; }
}
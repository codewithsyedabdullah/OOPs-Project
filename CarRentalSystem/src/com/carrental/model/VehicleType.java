package com.carrental.model;

public class VehicleType {
    private int typeId;
    private String typeName;
    private double dailyRate;

    public VehicleType() {}

    public int getTypeId() { return typeId; }
    public void setTypeId(int typeId) { this.typeId = typeId; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    
    @Override
    public String toString() {
        return typeName + " ($" + dailyRate + "/day)";
    }
}

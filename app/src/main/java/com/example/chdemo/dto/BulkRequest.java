package com.example.chdemo.dto;

public class BulkRequest {
    private int count = 1000;
    private String deviceIdPrefix = "CAM-";
    private int deviceRange = 100;

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    public String getDeviceIdPrefix() { return deviceIdPrefix; }
    public void setDeviceIdPrefix(String deviceIdPrefix) { this.deviceIdPrefix = deviceIdPrefix; }
    public int getDeviceRange() { return deviceRange; }
    public void setDeviceRange(int deviceRange) { this.deviceRange = deviceRange; }
}

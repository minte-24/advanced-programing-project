package edu.hu.cafeteria.model;

public class Cafeteria {
    private int cafeteriaId;
    private String name;
    private int capacity;
    private String location;
    private boolean isActive;

    public Cafeteria() {
    }

    public Cafeteria(int cafeteriaId, String name, int capacity, String location, boolean isActive) {
        this.cafeteriaId = cafeteriaId;
        this.name = name;
        this.capacity = capacity;
        this.location = location;
        this.isActive = isActive;
    }

    // Getters and Setters
    public int getCafeteriaId() {
        return cafeteriaId;
    }

    public void setCafeteriaId(int cafeteriaId) {
        this.cafeteriaId = cafeteriaId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
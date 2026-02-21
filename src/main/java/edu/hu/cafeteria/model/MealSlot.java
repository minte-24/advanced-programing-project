package edu.hu.cafeteria.model;

public class MealSlot {
    private int slotId;
    private String slotName;
    private String startTime;
    private String endTime;
    private int maxCapacity;
    private int currentCount;

    public MealSlot() {
    }

    public MealSlot(int slotId, String startTime, String endTime, int maxCapacity, int currentCount) {
        this.slotId = slotId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
        this.currentCount = currentCount;
    }

    // Getters and Setters
    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public String getSlotName() {
        return slotName;
    }

    public void setSlotName(String slotName) {
        this.slotName = slotName;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public int getCurrentCount() {
        return currentCount;
    }

    public void setCurrentCount(int currentCount) {
        this.currentCount = currentCount;
    }

    @Override
    public String toString() {
        return slotName + " (" + startTime + " - " + endTime + ")";
    }
}

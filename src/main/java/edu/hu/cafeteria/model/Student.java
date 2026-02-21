package edu.hu.cafeteria.model;

public class Student {
    private int studentId;
    private String name;
    private String department;
    private int year;
    private int assignedMealSlot;
    private String studentIdNumber;

    public Student() {
    }

    public Student(int studentId, String name, String department, int year, int assignedMealSlot,
            String studentIdNumber) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.year = year;
        this.assignedMealSlot = assignedMealSlot;
        this.studentIdNumber = studentIdNumber;
    }

    // Getters and Setters
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getAssignedMealSlot() {
        return assignedMealSlot;
    }

    public void setAssignedMealSlot(int assignedMealSlot) {
        this.assignedMealSlot = assignedMealSlot;
    }

    public String getStudentIdNumber() {
        return studentIdNumber;
    }

    public void setStudentIdNumber(String studentIdNumber) {
        this.studentIdNumber = studentIdNumber;
    }

    @Override
    public String toString() {
        return name + " (" + studentIdNumber + ")";
    }
}

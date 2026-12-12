package edu.swtesting.registration.model;

/** A course in the catalog. Seats taken changes as students register and drop. */
public class Course {

    private final String code;
    private final String title;
    private final int creditHours;
    private final int capacity;
    private int seatsTaken;

    public Course(String code, String title, int creditHours, int capacity) {
        this.code = code;
        this.title = title;
        this.creditHours = creditHours;
        this.capacity = capacity;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCreditHours() { return creditHours; }
    public int getCapacity() { return capacity; }
    public int getSeatsTaken() { return seatsTaken; }
    public int getSeatsAvailable() { return capacity - seatsTaken; }

    public boolean isFull() { return seatsTaken >= capacity; }
    public void takeSeat() { seatsTaken++; }
    public void freeSeat() { if (seatsTaken > 0) seatsTaken--; }
    public void resetSeats() { seatsTaken = 0; }
}

package task3;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// A booking links one user to one facility for a date and a time slot.
public class Booking {

    private User user;
    private Facility facility;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    // Creates a new booking with all its details
    public Booking(User user, Facility facility, LocalDate date,
            LocalTime startTime, LocalTime endTime) {
        this.user = user;
        this.facility = facility;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters - let other classes read the fields, which are private
    public User getUser() {
        return user;
    }

    public Facility getFacility() {
        return facility;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    // Works out how long the booking is, in hours (between 1 and 3 hours)
    public long getLengthInHours() {
        return Duration.between(startTime, endTime).toHours();
    }

    // Checks if this booking clashes with another booking.
    // A clash means: same facility, same day, and the times overlap.
    // Two time slots overlap if each one starts before the other one ends.
    // e.g. 10:00-12:00 and 11:00-13:00 overlap, but 10:00-11:00 and 11:00-12:00 do not.
    public boolean clashesWith(Booking other) {
        if (facility != other.getFacility()) {
            return false;
        }
        if (!date.equals(other.getDate())) {
            return false;
        }
        return startTime.isBefore(other.getEndTime())
                && other.getStartTime().isBefore(endTime);
    }

    @Override
    public String toString() {
        // Format the date
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy");
        return facility.getName() + " (" + facility.getLocation() + ")" + " - " + date.format(dateFormat)
                + " " + startTime + " to " + endTime
                + " - booked by " + user.getName();
    }
}

package task3;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * A free one-hour time slot on a given day, used to show the user which start
 * times they can book.
 */
public class TimeSlot {

    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    // Creates a slot for one date, from startTime to endTime
    public TimeSlot(LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters - the fields are private, so other classes read them through these
    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    // Gives the slot as text, e.g. "Mon 14/12/2026 10:00 to 11:00"
    @Override
    public String toString() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy");
        return date.format(dateFormat) + " " + startTime + " to " + endTime;
    }
}

package task3;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.time.DayOfWeek;
import java.time.Duration;

/**
 * The MODEL part of MVC. Holds all the facilities, users and bookings, and the
 * booking rules. There is no System.out or Scanner in this class - printing is
 * the View's job.
 */
public class BookingSystem {

    // The three lists that hold all the data while the program runs
    private ArrayList<Facility> facilities = new ArrayList<>();
    private ArrayList<User> users = new ArrayList<>();
    private ArrayList<Booking> bookings = new ArrayList<>();

// Opening hours - every facility is open 9:00 to 21:00
    private final LocalTime OPENING_TIME = LocalTime.of(9, 0);
    private final LocalTime CLOSING_TIME = LocalTime.of(21, 0);

    // Creates the system and fills it with the pre-loaded data
    public BookingSystem() {
        loadDummyData();
    }

    // Pre-loads the data written into the code 
    private void loadDummyData() {
        // 3 outdoor pitches - two have floodlights, one does not
        facilities.add(new Pitch("P1", "Pitch 1", "North Field", 30, true));
        facilities.add(new Pitch("P2", "Pitch 2", "North Field", 30, true));
        facilities.add(new Pitch("P3", "Pitch 3", "South Field", 30, false));

        // 4 indoor courts
        facilities.add(new Court("IC1", "Indoor Court 1", "Sports Hall", 4, true));
        facilities.add(new Court("IC2", "Indoor Court 2", "Sports Hall", 4, true));
        facilities.add(new Court("IC3", "Indoor Court 3", "Sports Hall", 4, true));
        facilities.add(new Court("IC4", "Indoor Court 4", "Sports Hall", 4, true));

        // 2 outdoor courts
        facilities.add(new Court("OC1", "Outdoor Court 1", "East Courts", 10, false));
        facilities.add(new Court("OC2", "Outdoor Court 2", "East Courts", 10, false));

        // Users - some students and some staff
        users.add(new Student("S1", "Amy Jones"));
        users.add(new Student("S2", "Omar Khan"));
        users.add(new Student("S3", "Chloe Brown"));
        users.add(new Staff("T1", "Dr Ben Smith"));
        users.add(new Staff("T2", "Prof Lisa Patel"));

        // Some bookings. I use LocalDate.now().plusDays(...) instead of fixed dates
        // so the dummy bookings are always in the future, whatever day the program runs.
        LocalDate today = LocalDate.now();
        bookings.add(new Booking(users.get(0), facilities.get(0),
                today.plusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0)));
        bookings.add(new Booking(users.get(0), facilities.get(3),
                today.plusDays(2), LocalTime.of(14, 0), LocalTime.of(15, 0)));
        bookings.add(new Booking(users.get(1), facilities.get(3),
                today.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        bookings.add(new Booking(users.get(3), facilities.get(7),
                today.plusDays(3), LocalTime.of(16, 0), LocalTime.of(18, 0)));
    }

    // Returns a copy of the list, so other classes can read it but not change the original 
    public ArrayList<Facility> getFacilities() {
        return new ArrayList<>(facilities);
    }

    // Finds all bookings for one facility by looping through every booking
    public ArrayList<Booking> getBookingsForFacility(Facility facility) {
        ArrayList<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getFacility() == facility) {
                result.add(b);
            }
        }
        sortByDateAndTime(result);
        return result;
    }

    // Finds all bookings made by one user
    public ArrayList<Booking> getBookingsForUser(User user) {
        ArrayList<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUser() == user) {
                result.add(b);
            }
        }
        sortByDateAndTime(result);
        return result;
    }

    // Sort bookings - earliest date first, and if two bookings are
    // on the same date, the earlier start time first.
    private void sortByDateAndTime(ArrayList<Booking> list) {
        list.sort((a, b) -> {
            int result = a.getDate().compareTo(b.getDate());
            if (result == 0) {
                result = a.getStartTime().compareTo(b.getStartTime());
            }
            return result;
        });
    }

    // Returns only the students, or only the staff, in alphabetical order.
    // wantStudents = true gives students, false gives staff.
    public ArrayList<User> getUsersOfType(boolean wantStudents) {
        ArrayList<User> result = new ArrayList<>();
        for (User u : users) {
            // instanceof checks what kind of object u really is
            if (wantStudents && u instanceof Student) {
                result.add(u);
            } else if (!wantStudents && u instanceof Staff) {
                result.add(u);
            }
        }
        // Sort by name, ignoring upper/lower case
        result.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return result;
    }

    // Counts a user's bookings in the same week (Monday to Sunday) as the given date.
    // Only bookings from today onwards count as "active".
    public int countBookingsInWeek(User user, LocalDate dateInWeek) {
        // Find the Monday and Sunday of that week
        LocalDate monday = dateInWeek.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        LocalDate today = LocalDate.now();

        int count = 0;
        for (Booking b : bookings) {
            LocalDate d = b.getDate();
            boolean sameUser = b.getUser() == user;
            boolean inWeek = !d.isBefore(monday) && !d.isAfter(sunday);
            boolean active = !d.isBefore(today);
            if (sameUser && inWeek && active) {
                count++;
            }
        }
        return count;
    }

    // True if the user cannot make any more bookings in that week
    public boolean hasReachedLimit(User user, LocalDate dateInWeek) {
        return countBookingsInWeek(user, dateInWeek) >= user.getMaxBookingsPerWeek();
    }

    // True if nobody has booked this facility for any part of that time.
    // Makes a temporary booking and checks it against every real one.
    public boolean isFacilityFree(Facility facility, LocalDate date,
            LocalTime start, LocalTime end) {
        Booking test = new Booking(null, facility, date, start, end);
        for (Booking b : bookings) {
            if (test.clashesWith(b)) {
                return false;
            }
        }
        return true;
    }

    // Builds a list of every free one-hour slot for a facility on ONE day.
    public ArrayList<TimeSlot> getAvailableSlotsOnDay(Facility facility, LocalDate date) {
        ArrayList<TimeSlot> result = new ArrayList<>();
        LocalTime start = OPENING_TIME;
        while (start.isBefore(CLOSING_TIME)) {
            LocalTime end = start.plusHours(1);
            // Skip slots in the past and slots that are already booked
            if (!isInThePast(date, start) && isFacilityFree(facility, date, start, end)) {
                result.add(new TimeSlot(date, start, end));
            }
            start = end; // move on to the next hour
        }
        return result;
    }

// Same as above for several days in a row - just calls the one-day version each day
    public ArrayList<TimeSlot> getAvailableSlots(Facility facility, int numberOfDays) {
        ArrayList<TimeSlot> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int day = 0; day < numberOfDays; day++) {
            result.addAll(getAvailableSlotsOnDay(facility, today.plusDays(day)));
        }
        return result;
    }

// True if a date and start time have already passed
    public boolean isInThePast(LocalDate date, LocalTime start) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            return true;
        }
        return date.equals(today) && start.isBefore(LocalTime.now());
    }

    // A person can't be on two courts at once. Same overlap test as clashesWith().
    public boolean isUserFree(User user, LocalDate date, LocalTime start, LocalTime end) {
        for (Booking b : bookings) {
            boolean sameUserSameDay = b.getUser() == user && b.getDate().equals(date);
            boolean overlaps = start.isBefore(b.getEndTime()) && b.getStartTime().isBefore(end);
            if (sameUserSameDay && overlaps) {
                return false;
            }
        }
        return true;
    }

// Checks every booking rule. Returns "" if allowed, or a message saying which rule failed.
    public String checkBookingRules(User user, Facility facility, LocalDate date,
            LocalTime start, LocalTime end) {
        long hours = Duration.between(start, end).toHours();
        if (hours < 1 || hours > 3) {
            return "A booking must be between 1 and 3 hours.";
        }
        if (isInThePast(date, start)) {
            return "You cannot make a booking in the past.";
        }
        if (start.isBefore(OPENING_TIME) || end.isAfter(CLOSING_TIME)) {
            return "The facility is only open from " + OPENING_TIME + " to " + CLOSING_TIME + ".";
        }
        if (!isFacilityFree(facility, date, start, end)) {
            return "The facility is already booked for part of that time.";
        }
        if (!isUserFree(user, date, start, end)) {
            return user.getName() + " already has another booking at that time.";
        }
        if (hasReachedLimit(user, date)) {
            return user.getName() + " already has " + user.getMaxBookingsPerWeek()
                    + " bookings that week (the " + user.getUserType() + " limit).";
        }
        return ""; // no rules broken
    }

    // A user's bookings that have not started yet (past bookings can't be changed)
    public ArrayList<Booking> getUpcomingBookingsForUser(User user) {
        ArrayList<Booking> result = new ArrayList<>();
        for (Booking b : getBookingsForUser(user)) {
            if (!isInThePast(b.getDate(), b.getStartTime())) {
                result.add(b);
            }
        }
        return result;
    }

// Moves an existing booking to a new facility, date and time.
// The old booking is taken out FIRST, so it does not count against the
// rules (e.g. it would otherwise clash with itself or use up the weekly limit).
// If the new time breaks a rule, the old booking is put back unchanged.
    public String changeBooking(Booking oldBooking, Facility facility, LocalDate date,
            LocalTime start, LocalTime end) {
        bookings.remove(oldBooking);

        String problem = checkBookingRules(oldBooking.getUser(), facility, date, start, end);
        if (problem.isEmpty()) {
            bookings.add(new Booking(oldBooking.getUser(), facility, date, start, end));
        } else {
            bookings.add(oldBooking); // undo - keep the original booking
        }
        return problem;
    }

// Only adds the booking if every rule passes
    public String makeBooking(User user, Facility facility, LocalDate date,
            LocalTime start, LocalTime end) {
        String problem = checkBookingRules(user, facility, date, start, end);
        if (problem.isEmpty()) {
            bookings.add(new Booking(user, facility, date, start, end));
        }
        return problem;
    }
}

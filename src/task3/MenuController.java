package task3;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * The CONTROLLER part of MVC. Runs the main menu: reads the user's choice using
 * the View, asks the Model (BookingSystem) for data, and tells the View what to
 * show.
 */
public class MenuController {

    // The Model (data and rules) and the View (screen) this controller works with
    private BookingSystem system;
    private ConsoleView view;

    // Receives the Model and View, so all three MVC parts are linked
    public MenuController(BookingSystem system, ConsoleView view) {
        this.system = system;
        this.view = view;
    }

    // The main loop - keeps showing the menu until the user picks 0
    public void run() {
        view.showWelcome();
        boolean running = true;

        while (running) {
            view.showMainMenu();
            int choice = view.readInt("Enter your choice: ", 0, 5);

            // Each menu number runs its own method, to keep run() short
            switch (choice) {
                case 1:
                    displayFacilityInfo();
                    break;
                case 2:
                    displayAvailability();
                    break;
                case 3:
                    displayUserInfo();
                    break;
                case 4:
                    bookFacility();
                    break;
                case 5:
                    changeBooking();
                    break;
                case 0:
                    running = false;
                    break;
            }
        }
        view.showMessage("Goodbye!");
    }

    // Use case 1: pick a facility, then show its details and all its bookings
    private void displayFacilityInfo() {
        view.showHeading("FACILITY INFORMATION");
        Facility f = chooseFacility();
        if (f == null) {
            return; // user picked 0 - back to the main menu
        }

        view.showHeading("Details for " + f.getName());
        view.showFacilityDetails(f);
        view.showMessage("");
        view.showMessage("  Bookings:");
        view.showBookings(system.getBookingsForFacility(f));
    }

    // Returns the facility picked, or null if the user picks 0 (Back)
    private Facility chooseFacility() {
        ArrayList<Facility> facilities = system.getFacilities();
        view.showFacilityList(facilities);
        view.showBackOption();
        int choice = view.readInt("Choose a facility (0-" + facilities.size() + "): ",
                0, facilities.size());
        if (choice == 0) {
            return null;
        }
        // The list on screen starts at 1 but ArrayList starts at 0, so subtract 1
        return facilities.get(choice - 1);
    }

    // Use case 2: pick a facility and how many days, then show the free times.
    private void displayAvailability() {
        view.showHeading("FACILITY AVAILABILITY");
        Facility f = chooseFacility();
        if (f == null) {
            return;
        }
        int days = view.readInt("How many days ahead to show (1-14, 0 = back): ", 0, 14);
        if (days == 0) {
            return;
        }
        view.showHeading("Free times for " + f.getName());
        view.showSlotsByDay(system.getAvailableSlots(f, days));
    }

    // Use case 3: pick staff or student, pick a person (A-Z),
    // then show their bookings and whether they have hit the weekly limit
    private void displayUserInfo() {
        view.showHeading("USER INFORMATION");
        User u = chooseUser();
        if (u == null) {
            return; // user picked 0 - back to the main menu
        }

        view.showHeading("Bookings for " + u.getName());
        view.showBookings(system.getBookingsForUser(u));

        // Check this week's limit
        LocalDate today = LocalDate.now();
        int used = system.countBookingsInWeek(u, today);
        view.showMessage("");
        view.showMessage("  Bookings this week: " + used + " of " + u.getMaxBookingsPerWeek());
        if (system.hasReachedLimit(u, today)) {
            view.showMessage("  This user HAS reached the weekly limit.");
        } else {
            view.showMessage("  This user has NOT reached the weekly limit.");
        }
    }

    // Use case 4: who -> facility -> day -> start time -> hours -> confirm. The Model checks the rules.
    private void bookFacility() {
        view.showHeading("BOOK A FACILITY");
        User user = chooseUser();
        if (user == null) {
            return;
        }

        view.showHeading("Choose a facility");
        Facility f = chooseFacility();
        if (f == null) {
            return; // user picked 0 - back to the main menu
        }

        // Pick a day from the next 7 days
        view.showHeading("Choose a day");
        LocalDate today = LocalDate.now();
        view.showDayList(today, 7);
        view.showBackOption();
        int dayChoice = view.readInt("Choose a day (0-7): ", 0, 7);
        if (dayChoice == 0) {
            return;
        }
        LocalDate date = today.plusDays(dayChoice - 1);

        // Show the free start times on that day
        ArrayList<TimeSlot> slots = system.getAvailableSlotsOnDay(f, date);
        if (slots.isEmpty()) {
            view.showMessage("Sorry, there are no free times on that day.");
            return; // go back to the main menu
        }
        view.showHeading("Free times for " + f.getName());
        view.showSlotList(slots);
        view.showBackOption();
        int slotChoice = view.readInt("Choose a start time (0-" + slots.size() + "): ", 0, slots.size());
        if (slotChoice == 0) {
            return;
        }
        LocalTime start = slots.get(slotChoice - 1).getStartTime();

        int hours = view.readInt("How many hours (1-3, 0 = back): ", 0, 3);
        if (hours == 0) {
            return;
        }
        LocalTime end = start.plusHours(hours);

        // Confirm or cancel
        view.showMessage("");
        view.showMessage("  " + user.getName() + " - " + f.getName() + " - " + new TimeSlot(date, start, end));
        view.showMessage("  1. Make booking");
        view.showMessage("  2. Cancel");
        if (view.readInt("Choose (1-2): ", 1, 2) == 2) {
            view.showMessage("Booking cancelled.");
            return;
        }

        // Ask the Model to make the booking. "" means it worked.
        String problem = system.makeBooking(user, f, date, start, end);
        if (problem.isEmpty()) {
            view.showMessage("Booking confirmed!");
        } else {
            view.showMessage("Booking NOT made: " + problem);
        }
    }

    // Use case 5: pick a facility -> show all its free times -> pick the new day
    // and start time -> pick the user and which of their bookings to move.
    // The booking keeps the same number of hours.
    private void changeBooking() {
        view.showHeading("CHANGE A BOOKING");
        Facility f = chooseFacility();
        if (f == null) {
            return; // user picked 0 - back to the main menu
        }

        // Show every free day and time for the next 7 days
        ArrayList<TimeSlot> allFree = system.getAvailableSlots(f, 7);
        if (allFree.isEmpty()) {
            view.showMessage("Sorry, " + f.getName() + " has no free times this week.");
            return; // back to the main menu
        }
        view.showHeading("Free times for " + f.getName());
        view.showSlotsByDay(allFree);

        view.showHeading("Which day do you want to move to?");
        LocalDate today = LocalDate.now();
        view.showDayList(today, 7);
        view.showBackOption();
        int dayChoice = view.readInt("Choose a day (0-7): ", 0, 7);
        if (dayChoice == 0) {
            return;
        }
        LocalDate date = today.plusDays(dayChoice - 1);

        // If the facility is full that day, there is nothing to change to
        ArrayList<TimeSlot> slots = system.getAvailableSlotsOnDay(f, date);
        if (slots.isEmpty()) {
            view.showMessage("Sorry, " + f.getName() + " has no free times on that day.");
            return;
        }

        // Pick the new start time on that day
        view.showHeading("Free times for " + f.getName());
        view.showSlotList(slots);
        view.showBackOption();
        int slotChoice = view.readInt("Choose a new start time (0-" + slots.size() + "): ",
                0, slots.size());
        if (slotChoice == 0) {
            return;
        }
        LocalTime start = slots.get(slotChoice - 1).getStartTime();

        // Whose booking is being changed?
        view.showHeading("Whose booking do you want to change?");
        User user = chooseUser();
        if (user == null) {
            return;
        }

        ArrayList<Booking> userBookings = system.getUpcomingBookingsForUser(user);
        if (userBookings.isEmpty()) {
            view.showMessage(user.getName() + " has no upcoming bookings to change.");
            return;
        }

        view.showHeading("Bookings for " + user.getName());
        view.showNumberedBookings(userBookings);
        view.showMessage("");
        view.showMessage("  1. Continue and change a booking");
        view.showMessage("  2. Cancel");
        if (view.readInt("Choose (1-2): ", 1, 2) == 2) {
            view.showMessage("No changes made.");
            return;
        }

        int bookingChoice = view.readInt("Which booking to change (1-" + userBookings.size() + ", 0 = back): ",
                0, userBookings.size());
        if (bookingChoice == 0) {
            return;
        }
        Booking oldBooking = userBookings.get(bookingChoice - 1);
        // The new booking keeps the same number of hours as the old one
        LocalTime end = start.plusHours(oldBooking.getLengthInHours());

        // Ask the Model to make the change. "" means it worked.
        String problem = system.changeBooking(oldBooking, f, date, start, end);
        if (problem.isEmpty()) {
            view.showMessage("Booking changed to " + f.getName() + " - "
                    + new TimeSlot(date, start, end));
        } else {
            view.showMessage("Booking NOT changed: " + problem);
        }
    }

    // Asks student or staff, then shows those users and returns the one picked.
    // Returns null if the user picks 0 at Student/Staff (back to the main menu).
    // Picking 0 on the list of names goes back one step to Student/Staff.
    private User chooseUser() {
        while (true) {
            view.showMessage("  1.  Student");
            view.showMessage("  2.  Staff");
            view.showBackOption();
            int type = view.readInt("Choose a type of user (0-2): ", 0, 2);
            if (type == 0) {
                return null; // back out of the whole use case
            }

            // type == 1 is true for students, false for staff
            ArrayList<User> users = system.getUsersOfType(type == 1);
            view.showHeading("Choose a user");
            view.showUserList(users);
            view.showBackOption();
            int choice = view.readInt("Choose a user (0-" + users.size() + "): ",
                    0, users.size());
            if (choice != 0) {
                return users.get(choice - 1);
            }
            // choice was 0: loop round and show Student/Staff again
            view.showMessage("");
        }
    }
}

package task3;

import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * The VIEW part of MVC. All printing to the console and reading from the
 * keyboard happens here. It does not know any booking rules - it only shows
 * things and reads input.
 */
public class ConsoleView {

    // One Scanner for the whole program, reads what the user types
    private Scanner scanner = new Scanner(System.in);

    // Prints the title banner when the program starts
    public void showWelcome() {
        System.out.println("==============================================");
        System.out.println("   University Sports Facility Booking System");
        System.out.println("==============================================");
    }

    // Prints the main menu options
    public void showMainMenu() {
        System.out.println();
        System.out.println("---------------- MAIN MENU -------------------");
        System.out.println("  1. Display facility information");
        System.out.println("  2. Display facility availability");
        System.out.println("  3. Display user information");
        System.out.println("  4. Book a facility");
        System.out.println("  5. Change a booking");
        System.out.println("  0. Exit");
        System.out.println("----------------------------------------------");
    }

    // Prints any single line of text
    public void showMessage(String message) {
        System.out.println(message);
    }

    // Prints a heading with a line underneath, used at the top of each use case
    public void showHeading(String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("----------------------------------------------");
    }

    // Prints facilities with a number in front, starting at 1,
    // so the user can type the number to choose one
    public void showFacilityList(ArrayList<Facility> facilities) {
        for (int i = 0; i < facilities.size(); i++) {
            Facility f = facilities.get(i);
            // %-3s and %-18s pad the text so the columns line up
            System.out.printf("  %-3s %-18s %s%n", (i + 1) + ".", f.getName(), f.getId());
        }
    }

    // Prints users with a number in front, starting at 1
    public void showUserList(ArrayList<User> users) {
        for (int i = 0; i < users.size(); i++) {
            System.out.printf("  %-3s %s%n", (i + 1) + ".", users.get(i).getName());
        }
    }

    // Prints the full details of one facility
    public void showFacilityDetails(Facility f) {
        System.out.println("  ID:       " + f.getId());
        System.out.println("  Name:     " + f.getName());
        System.out.println("  Location: " + f.getLocation());
        System.out.println("  Capacity: " + f.getCapacity() + " players");
        System.out.println("  Features: " + f.getFeatures());
    }

    // Prints a list of bookings, or a message if there are none
    public void showBookings(ArrayList<Booking> bookings) {
        if (bookings.isEmpty()) {
            System.out.println("  No bookings.");
            return;
        }
        for (Booking b : bookings) {
            System.out.println("  " + b);
        }
    }

    // Asks for a whole number between min and max and keeps asking until it gets one.
    // It reads the whole line as text and converts it, because
    // scanner.nextInt() crashes on letters and leaves the Enter key in the buffer.
    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(input);
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                // Integer.parseInt throws this if the text is not a number, e.g. "abc"
                System.out.println("That is not a number. Please try again.");
            }
        }
    }

    // Prints free start times grouped by day, one line per day.
    // currentDay remembers the last day printed, so a new line starts when the day changes.
    public void showSlotsByDay(ArrayList<TimeSlot> slots) {
        if (slots.isEmpty()) {
            System.out.println("  No free times in this range.");
            return;
        }
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy");
        LocalDate currentDay = null;
        for (TimeSlot slot : slots) {
            if (!slot.getDate().equals(currentDay)) {   // new day, so start a new line
                currentDay = slot.getDate();
                System.out.println();
                System.out.print("  " + currentDay.format(dateFormat) + ": ");
            }
            System.out.print(" " + slot.getStartTime());
        }
        System.out.println();
    }

    // Prints the next few days with a number in front, e.g. "1. Sat 12/12/2026"
    public void showDayList(LocalDate firstDay, int numberOfDays) {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy");
        for (int i = 0; i < numberOfDays; i++) {
            System.out.printf("  %-3s %s%n", (i + 1) + ".", firstDay.plusDays(i).format(dateFormat));
        }
    }

    // Prints bookings with a number in front, so the user can pick one
    public void showNumberedBookings(ArrayList<Booking> bookings) {
        for (int i = 0; i < bookings.size(); i++) {
            System.out.printf("  %-4s %s%n", (i + 1) + ".", bookings.get(i));
        }
    }

    // Prints free slots with a number in front, so the user can pick one
    public void showSlotList(ArrayList<TimeSlot> slots) {
        for (int i = 0; i < slots.size(); i++) {
            System.out.printf("  %-4s %s%n", (i + 1) + ".", slots.get(i));
        }
    }

    // Prints the "0. Back" line under a list, so every list can be left with 0
    public void showBackOption() {
        System.out.println("  0.  Back");
    }
}

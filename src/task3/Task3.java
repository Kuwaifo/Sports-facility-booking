package task3;

/**
 * Task 3 - Sports Facility Booking System
 *
 * Author: Kiru Uwaifo
 * Module: CST2110
 *
 * Starts the program by creating the Model, View and Controller (MVC)
 * and then running the main menu.
 */
public class Task3 {
    // The program starts here
    public static void main(String[] args) {
        BookingSystem system = new BookingSystem();  // Model
        ConsoleView view = new ConsoleView();        // View
        MenuController controller = new MenuController(system, view); // Controller

        controller.run();
    }
}

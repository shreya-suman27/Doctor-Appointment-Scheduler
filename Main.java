import java.sql.SQLException;
import java.util.Scanner;

// The menu. This is the file you run.
public class Main {

    public static void main(String[] args) {
        AppointmentService service = new AppointmentService();
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        System.out.println("=== Doctor Appointment Scheduler (JDBC) ===");

        while (running) {
            System.out.println();
            System.out.println("1. Show doctors");
            System.out.println("2. Show free slots");
            System.out.println("3. Book appointment");
            System.out.println("4. Cancel appointment");
            System.out.println("5. Show all appointments");
            System.out.println("6. Show my appointments");
            System.out.println("7. Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    service.showDoctors();

                } else if (choice.equals("2")) {
                    System.out.print("Doctor id: ");
                    int doctorId = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Date (dd-mm-yyyy): ");
                    String date = sc.nextLine().trim();
                    service.showFreeSlots(doctorId, date);

                } else if (choice.equals("3")) {
                    System.out.print("Your name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Doctor id: ");
                    int doctorId = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Date (dd-mm-yyyy): ");
                    String date = sc.nextLine().trim();
                    System.out.print("Time (example 10:00): ");
                    String time = sc.nextLine().trim();

                    int id = service.bookAppointment(name, doctorId, date, time);
                    System.out.println("Booked! Your appointment id is " + id);

                } else if (choice.equals("4")) {
                    System.out.print("Appointment id: ");
                    int id = Integer.parseInt(sc.nextLine().trim());
                    service.cancelAppointment(id);
                    System.out.println("Appointment " + id + " cancelled.");

                } else if (choice.equals("5")) {
                    service.showAllAppointments();

                } else if (choice.equals("6")) {
                    System.out.print("Your name: ");
                    String name = sc.nextLine().trim();
                    service.showPatientAppointments(name);

                } else if (choice.equals("7")) {
                    running = false;
                    System.out.println("Bye!");

                } else {
                    System.out.println("Invalid choice. Enter 1 to 7.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a number.");
            } catch (DoctorNotFoundException | SlotAlreadyBookedException
                     | AppointmentNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }

        sc.close();
    }
}

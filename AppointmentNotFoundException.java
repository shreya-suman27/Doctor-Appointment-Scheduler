// Thrown when we cannot find an appointment with the given ID.
public class AppointmentNotFoundException extends Exception {
    public AppointmentNotFoundException(String message) {
        super(message);
    }
}

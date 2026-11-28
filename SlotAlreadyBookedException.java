// Thrown when someone tries to book a slot that is already taken.
public class SlotAlreadyBookedException extends Exception {
    public SlotAlreadyBookedException(String message) {
        super(message);
    }
}

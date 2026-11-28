import java.util.ArrayList;

// A Doctor has an id, name, speciality and a list of time slots he/she works in.
public class Doctor {
    private int id;
    private String name;
    private String speciality;
    private ArrayList<String> slots;

    public Doctor(int id, String name, String speciality, ArrayList<String> slots) {
        this.id = id;
        this.name = name;
        this.speciality = speciality;
        this.slots = slots;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpeciality() {
        return speciality;
    }

    public ArrayList<String> getSlots() {
        return slots;
    }

    public boolean hasSlot(String time) {
        return slots.contains(time);
    }
}

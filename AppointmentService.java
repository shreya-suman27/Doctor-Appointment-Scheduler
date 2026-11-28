import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;

// Same logic as before, but data is now saved in MySQL using JDBC.
public class AppointmentService {

    // Find a doctor from the database
    private Doctor findDoctor(int doctorId) throws SQLException, DoctorNotFoundException {
        String sql = "SELECT * FROM doctors WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                throw new DoctorNotFoundException("No doctor found with id " + doctorId);
            }
            // slots are saved like "10:00,11:00,12:00", so we split by comma
            ArrayList<String> slots = new ArrayList<>(Arrays.asList(rs.getString("slots").split(",")));
            return new Doctor(rs.getInt("id"), rs.getString("name"),
                    rs.getString("speciality"), slots);
        }
    }

    public void showDoctors() throws SQLException {
        String sql = "SELECT * FROM doctors";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("---- Doctors ----");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + ". " + rs.getString("name")
                        + " (" + rs.getString("speciality") + ") Slots: " + rs.getString("slots"));
            }
        }
    }

    // Check in the database if this slot is already taken
    private boolean isSlotBooked(int doctorId, String date, String time) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments "
                + "WHERE doctor_id = ? AND appt_date = ? AND appt_time = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setString(2, date);
            ps.setString(3, time);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public void showFreeSlots(int doctorId, String date)
            throws SQLException, DoctorNotFoundException {
        Doctor doctor = findDoctor(doctorId);
        System.out.println("Free slots for " + doctor.getName() + " on " + date + ":");
        boolean anyFree = false;
        for (String time : doctor.getSlots()) {
            if (!isSlotBooked(doctorId, date, time)) {
                System.out.println("  " + time);
                anyFree = true;
            }
        }
        if (!anyFree) {
            System.out.println("  No free slots.");
        }
    }

    // Book an appointment. Returns the new appointment id.
    public int bookAppointment(String patientName, int doctorId, String date, String time)
            throws SQLException, DoctorNotFoundException, SlotAlreadyBookedException {

        Doctor doctor = findDoctor(doctorId);

        // 1. Is this a valid slot for this doctor?
        if (!doctor.hasSlot(time)) {
            throw new IllegalArgumentException("Dr. " + doctor.getName()
                    + " does not work at " + time + ". Available: " + doctor.getSlots());
        }

        // 2. Is the slot already taken?
        if (isSlotBooked(doctorId, date, time)) {
            throw new SlotAlreadyBookedException("Slot " + time + " on " + date
                    + " is already booked for Dr. " + doctor.getName());
        }

        // 3. Save the appointment in the database
        String sql = "INSERT INTO appointments (patient_name, doctor_id, appt_date, appt_time) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, patientName);
            ps.setInt(2, doctorId);
            ps.setString(3, date);
            ps.setString(4, time);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);

        } catch (SQLIntegrityConstraintViolationException e) {
            // If two people book at the same moment, the UNIQUE rule in the table stops the second one
            throw new SlotAlreadyBookedException("Slot " + time + " on " + date
                    + " is already booked for Dr. " + doctor.getName());
        }
    }

    // Cancel by appointment id
    public void cancelAppointment(int appointmentId)
            throws SQLException, AppointmentNotFoundException {
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, appointmentId);
            int rowsDeleted = ps.executeUpdate();

            if (rowsDeleted == 0) {
                throw new AppointmentNotFoundException("No appointment found with id " + appointmentId);
            }
        }
    }

    public void showAllAppointments() throws SQLException {
        String sql = "SELECT a.id, a.patient_name, d.name, a.appt_date, a.appt_time "
                + "FROM appointments a JOIN doctors d ON a.doctor_id = d.id";
        printAppointments(sql, null);
    }

    public void showPatientAppointments(String patientName) throws SQLException {
        String sql = "SELECT a.id, a.patient_name, d.name, a.appt_date, a.appt_time "
                + "FROM appointments a JOIN doctors d ON a.doctor_id = d.id "
                + "WHERE a.patient_name = ?";
        printAppointments(sql, patientName);
    }

    // Helper: runs the query and prints each row
    private void printAppointments(String sql, String patientName) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (patientName != null) {
                ps.setString(1, patientName);
            }
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("ID: " + rs.getInt("id")
                        + " | Patient: " + rs.getString("patient_name")
                        + " | Doctor: " + rs.getString("name")
                        + " | Date: " + rs.getString("appt_date")
                        + " | Time: " + rs.getString("appt_time"));
            }
            if (!found) {
                System.out.println("No appointments found.");
            }
        }
    }
}

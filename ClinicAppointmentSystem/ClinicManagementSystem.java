import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// =====================================================
// PATIENT CLASS - OBJECT ORIENTED PROGRAMMING
// =====================================================
class Patient implements Serializable {

    private static final long serialVersionUID = 1L;

    int patientId;
    String name;
    int age;
    String phone;

    Patient(int patientId, String name, int age, String phone) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.phone = phone;
    }

    @Override
    public String toString() {
        return patientId + " - " + name;
    }
}

// =====================================================
// DOCTOR CLASS - OBJECT ORIENTED PROGRAMMING
// =====================================================
class Doctor implements Serializable {

    private static final long serialVersionUID = 1L;

    int doctorId;
    String name;
    String specialization;

    Doctor(int doctorId, String name, String specialization) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
    }

    @Override
    public String toString() {
        return doctorId + " - " + name + " (" + specialization + ")";
    }
}

// =====================================================
// APPOINTMENT CLASS - OBJECT ORIENTED PROGRAMMING
// =====================================================
class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    int appointmentId;
    Patient patient;
    Doctor doctor;
    LocalDate date;
    LocalTime time;
    String status;

    Appointment(int appointmentId, Patient patient,
               Doctor doctor, LocalDate date, LocalTime time) {

        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.status = "Confirmed";
    }
}

// =====================================================
// MAIN APPLICATION
// =====================================================
public class ClinicManagementSystem extends JFrame {

    // DATA COLLECTIONS
    ArrayList<Patient> patients = new ArrayList<>();
    ArrayList<Doctor> doctors = new ArrayList<>();
    ArrayList<Appointment> appointments = new ArrayList<>();

    // ID COUNTERS
    int patientCounter = 101;
    int doctorCounter = 201;
    int appointmentCounter = 301;

    // FILE
    final String DATA_FILE = "clinic_data.dat";

    // GUI COMPONENTS
    JTabbedPane tabs;

    JTextField patientNameField;
    JTextField patientAgeField;
    JTextField patientPhoneField;
    JTextField patientSearchField;

    JTextField doctorNameField;
    JTextField doctorSpecializationField;
    JTextField doctorSearchField;

    JComboBox<Patient> patientBox;
    JComboBox<Doctor> doctorBox;

    JTextField bookingDateField;
    JTextField bookingTimeField;

    JComboBox<String> statusFilterBox;
    JTextField historySearchField;

    DefaultTableModel patientModel;
    DefaultTableModel doctorModel;
    DefaultTableModel appointmentModel;

    JTable patientTable;
    JTable doctorTable;
    JTable appointmentTable;

    JPanel dashboardPanel;

    // =================================================
    // CONSTRUCTOR
    // =================================================
    public ClinicManagementSystem() {

        setTitle("Clinic Appointment and Patient Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadData();

        // Add sample doctors only when no doctors exist
        if (doctors.isEmpty()) {
            doctors.add(new Doctor(201, "Dr. Sharma", "Cardiologist"));
            doctors.add(new Doctor(202, "Dr. Mehta", "Dermatologist"));
            doctors.add(new Doctor(203, "Dr. Rao", "General Physician"));

            doctorCounter = 204;
            saveData();
        }

        tabs = new JTabbedPane();

        tabs.addTab("Dashboard", createDashboardPanel());
        tabs.addTab("Patients", createPatientPanel());
        tabs.addTab("Doctors", createDoctorPanel());
        tabs.addTab("Book Appointment", createBookingPanel());
        tabs.addTab("Appointment History", createHistoryPanel());

        add(tabs);

        refreshAll();
    }

    // =================================================
    // DASHBOARD
    // =================================================
    JPanel createDashboardPanel() {

        dashboardPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        dashboardPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        return dashboardPanel;
    }

    void refreshDashboard() {

        dashboardPanel.removeAll();

        dashboardPanel.add(createCard("Total Patients",
            patients.size()));

        dashboardPanel.add(createCard("Total Doctors",
            doctors.size()));

        dashboardPanel.add(createCard("Total Appointments",
            appointments.size()));

        // FUNCTIONAL PROGRAMMING
        long confirmed = appointments.stream()
            .filter(a -> a.status.equals("Confirmed"))
            .count();

        long cancelled = appointments.stream()
            .filter(a -> a.status.equals("Cancelled"))
            .count();

        long completed = appointments.stream()
            .filter(a -> a.status.equals("Completed"))
            .count();

        dashboardPanel.add(createCard("Confirmed", confirmed));
        dashboardPanel.add(createCard("Cancelled", cancelled));
        dashboardPanel.add(createCard("Completed", completed));

        dashboardPanel.revalidate();
        dashboardPanel.repaint();
    }

    JPanel createCard(String title, long count) {

        JPanel card = new JPanel(new BorderLayout());

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        JLabel countLabel = new JLabel(
            String.valueOf(count), SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        countLabel.setFont(new Font("Arial", Font.BOLD, 30));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(countLabel, BorderLayout.CENTER);

        return card;
    }

    // =================================================
    // PATIENT PANEL
    // =================================================
    JPanel createPatientPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        patientNameField = new JTextField();
        patientAgeField = new JTextField();
        patientPhoneField = new JTextField();

        form.add(new JLabel("Patient Name:"));
        form.add(patientNameField);

        form.add(new JLabel("Age:"));
        form.add(patientAgeField);

        form.add(new JLabel("Phone (10 digits):"));
        form.add(patientPhoneField);

        JButton registerButton = new JButton("Register Patient");

        form.add(new JLabel(""));
        form.add(registerButton);

        patientModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Age", "Phone"}, 0
        );

        patientTable = new JTable(patientModel);

        patientSearchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        JPanel searchPanel = new JPanel();

        searchPanel.add(new JLabel("Search Patient:"));
        searchPanel.add(patientSearchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel top = new JPanel(new BorderLayout(10, 10));

        top.add(form, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> registerPatient());

        searchButton.addActionListener(e -> searchPatients());

        showAllButton.addActionListener(e -> refreshPatientTable());

        patientSearchField.addActionListener(e -> searchPatients());

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(patientTable), BorderLayout.CENTER);

        return panel;
    }

    // =================================================
    // REGISTER PATIENT
    // =================================================
    void registerPatient() {

        String name = patientNameField.getText().trim();
        String ageText = patientAgeField.getText().trim();
        String phone = patientPhoneField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all patient details.");
            return;
        }

        if (!name.matches("[\\p{L} .'-]+")) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid patient name.");
            return;
        }

        if (!phone.matches("[0-9]{10}")) {
            JOptionPane.showMessageDialog(this,
                "Phone number must contain 10 digits.");
            return;
        }

        try {

            int age = Integer.parseInt(ageText);

            if (age <= 0 || age > 120) {
                JOptionPane.showMessageDialog(this,
                    "Age must be between 1 and 120.");
                return;
            }

            Patient p = new Patient(
                patientCounter++, name, age, phone
            );

            patients.add(p);

            saveData();
            refreshAll();

            patientNameField.setText("");
            patientAgeField.setText("");
            patientPhoneField.setText("");

            JOptionPane.showMessageDialog(this,
                "Patient registered successfully!");

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                "Age must be a valid number.");
        }
    }

    // =================================================
    // SEARCH PATIENTS - FUNCTIONAL PROGRAMMING
    // =================================================
    void searchPatients() {

        String keyword = patientSearchField.getText()
            .trim().toLowerCase();

        // STREAM FILTER
        List<Patient> filtered = patients.stream()
            .filter(p ->
                p.name.toLowerCase().contains(keyword) ||
                String.valueOf(p.patientId).contains(keyword)
            )
            .collect(Collectors.toList());

        patientModel.setRowCount(0);

        for (Patient p : filtered) {
            patientModel.addRow(new Object[]{
                p.patientId, p.name, p.age, p.phone
            });
        }
    }

    void refreshPatientTable() {

        patientModel.setRowCount(0);

        for (Patient p : patients) {
            patientModel.addRow(new Object[]{
                p.patientId, p.name, p.age, p.phone
            });
        }
    }

    // =================================================
    // DOCTOR PANEL
    // =================================================
    JPanel createDoctorPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        doctorNameField = new JTextField();
        doctorSpecializationField = new JTextField();

        form.add(new JLabel("Doctor Name:"));
        form.add(doctorNameField);

        form.add(new JLabel("Specialization:"));
        form.add(doctorSpecializationField);

        JButton addButton = new JButton("Add Doctor");

        form.add(new JLabel(""));
        form.add(addButton);

        doctorModel = new DefaultTableModel(
            new String[]{"ID", "Doctor Name", "Specialization"}, 0
        );

        doctorTable = new JTable(doctorModel);

        doctorSearchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        JPanel searchPanel = new JPanel();

        searchPanel.add(new JLabel("Search Doctor:"));
        searchPanel.add(doctorSearchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel top = new JPanel(new BorderLayout(10, 10));

        top.add(form, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addDoctor());

        searchButton.addActionListener(e -> searchDoctors());

        showAllButton.addActionListener(e -> refreshDoctorTable());

        doctorSearchField.addActionListener(e -> searchDoctors());

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(doctorTable), BorderLayout.CENTER);

        return panel;
    }

    // =================================================
    // ADD DOCTOR
    // =================================================
    void addDoctor() {

        String name = doctorNameField.getText().trim();
        String specialization =
            doctorSpecializationField.getText().trim();

        if (name.isEmpty() || specialization.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter doctor name and specialization.");
            return;
        }

        if (!name.matches("[\\p{L} .'-]+")) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid doctor name.");
            return;
        }

        Doctor d = new Doctor(
            doctorCounter++, name, specialization
        );

        doctors.add(d);

        saveData();
        refreshAll();

        doctorNameField.setText("");
        doctorSpecializationField.setText("");

        JOptionPane.showMessageDialog(this,
            "Doctor added successfully!");
    }

    // =================================================
    // SEARCH DOCTORS - FUNCTIONAL PROGRAMMING
    // =================================================
    void searchDoctors() {

        String keyword = doctorSearchField.getText()
            .trim().toLowerCase();

        List<Doctor> filtered = doctors.stream()
            .filter(d ->
                d.name.toLowerCase().contains(keyword) ||
                d.specialization.toLowerCase().contains(keyword) ||
                String.valueOf(d.doctorId).contains(keyword)
            )
            .collect(Collectors.toList());

        doctorModel.setRowCount(0);

        for (Doctor d : filtered) {
            doctorModel.addRow(new Object[]{
                d.doctorId, d.name, d.specialization
            });
        }
    }

    void refreshDoctorTable() {

        doctorModel.setRowCount(0);

        for (Doctor d : doctors) {
            doctorModel.addRow(new Object[]{
                d.doctorId, d.name, d.specialization
            });
        }
    }

    // =================================================
    // APPOINTMENT BOOKING PANEL
    // =================================================
    JPanel createBookingPanel() {

        JPanel panel = new JPanel(new GridLayout(6, 2, 15, 15));

        panel.setBorder(BorderFactory.createEmptyBorder(
            40, 80, 40, 80
        ));

        patientBox = new JComboBox<>();
        doctorBox = new JComboBox<>();

        bookingDateField = new JTextField(
            LocalDate.now().plusDays(1).toString()
        );

        bookingTimeField = new JTextField("10:00");

        panel.add(new JLabel("Select Patient:"));
        panel.add(patientBox);

        panel.add(new JLabel("Select Doctor:"));
        panel.add(doctorBox);

        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(bookingDateField);

        panel.add(new JLabel("Time (HH:MM):"));
        panel.add(bookingTimeField);

        JLabel timeInfo = new JLabel(
            "Working hours: 09:00 to 17:30"
        );

        panel.add(timeInfo);
        panel.add(new JLabel("30-minute appointment slots"));

        JButton bookButton = new JButton("Book Appointment");

        panel.add(new JLabel(""));
        panel.add(bookButton);

        bookButton.addActionListener(e -> bookAppointment());

        return panel;
    }

    // =================================================
    // BOOK APPOINTMENT
    // =================================================
    void bookAppointment() {

        Patient p = (Patient) patientBox.getSelectedItem();
        Doctor d = (Doctor) doctorBox.getSelectedItem();

        if (p == null || d == null) {
            JOptionPane.showMessageDialog(this,
                "Please register a patient and add a doctor.");
            return;
        }

        try {

            LocalDate date = LocalDate.parse(
                bookingDateField.getText().trim()
            );

            LocalTime time = LocalTime.parse(
                bookingTimeField.getText().trim()
            );

            if (date.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                    "Appointments cannot be booked for past dates.");
                return;
            }

            if (date.equals(LocalDate.now()) &&
                !time.isAfter(LocalTime.now())) {

                JOptionPane.showMessageDialog(this,
                    "Please select a future time.");
                return;
            }

            // SLOT VALIDATION
            if (time.isBefore(LocalTime.of(9, 0)) ||
                !time.isBefore(LocalTime.of(18, 0)) ||
                time.getMinute() % 30 != 0 ||
                time.getSecond() != 0) {

                JOptionPane.showMessageDialog(this,
                    "Choose a slot between 09:00 and 17:30 in 30-minute intervals.");
                return;
            }

            // FUNCTIONAL PROGRAMMING:
            // Check whether the doctor is already booked
            boolean slotBooked = appointments.stream()
                .anyMatch(a ->
                    a.doctor.doctorId == d.doctorId &&
                    a.date.equals(date) &&
                    a.time.equals(time) &&
                    a.status.equals("Confirmed")
                );

            if (slotBooked) {
                JOptionPane.showMessageDialog(this,
                    "Doctor already has an appointment at this time.");
                return;
            }

            Appointment a = new Appointment(
                appointmentCounter++, p, d, date, time
            );

            appointments.add(a);

            saveData();
            refreshAll();

            JOptionPane.showMessageDialog(this,
                "Appointment booked successfully!\n" +
                "Appointment ID: " + a.appointmentId);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                "Invalid date or time.\n" +
                "Date format: YYYY-MM-DD\n" +
                "Time format: HH:MM");
        }
    }

    // =================================================
    // APPOINTMENT HISTORY PANEL
    // =================================================
    JPanel createHistoryPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBorder(BorderFactory.createEmptyBorder(
            10, 10, 10, 10
        ));

        appointmentModel = new DefaultTableModel(
            new String[]{
                "ID", "Patient", "Doctor",
                "Date", "Time", "Status"
            }, 0
        );

        appointmentTable = new JTable(appointmentModel);

        appointmentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        statusFilterBox = new JComboBox<>(new String[]{
            "All", "Confirmed", "Cancelled", "Completed"
        });

        historySearchField = new JTextField(15);

        JButton filterButton = new JButton("Filter");
        JButton showAllButton = new JButton("Show All");

        JButton cancelButton = new JButton("Cancel Appointment");
        JButton completeButton = new JButton("Mark Completed");

        JPanel top = new JPanel();

        top.add(new JLabel("Status:"));
        top.add(statusFilterBox);

        top.add(new JLabel("Search:"));
        top.add(historySearchField);

        top.add(filterButton);
        top.add(showAllButton);

        JPanel bottom = new JPanel();

        bottom.add(cancelButton);
        bottom.add(completeButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(appointmentTable),
            BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        filterButton.addActionListener(e -> filterAppointments());

        showAllButton.addActionListener(e -> refreshAppointmentTable());

        historySearchField.addActionListener(
            e -> filterAppointments()
        );

        cancelButton.addActionListener(
            e -> cancelAppointment()
        );

        completeButton.addActionListener(
            e -> completeAppointment()
        );

        return panel;
    }

    // =================================================
    // FILTER APPOINTMENTS - FUNCTIONAL PROGRAMMING
    // =================================================
    void filterAppointments() {

        String selectedStatus =
            (String) statusFilterBox.getSelectedItem();

        String keyword = historySearchField.getText()
            .trim().toLowerCase();

        List<Appointment> filtered = appointments.stream()

            .filter(a ->
                selectedStatus.equals("All") ||
                a.status.equals(selectedStatus)
            )

            .filter(a ->
                a.patient.name.toLowerCase().contains(keyword) ||
                a.doctor.name.toLowerCase().contains(keyword) ||
                String.valueOf(a.appointmentId).contains(keyword)
            )

            .sorted(Comparator
                .comparing((Appointment a) -> a.date)
                .thenComparing(a -> a.time))

            .collect(Collectors.toList());

        displayAppointments(filtered);
    }

    // =================================================
    // DISPLAY APPOINTMENTS
    // =================================================
    void displayAppointments(List<Appointment> list) {

        appointmentModel.setRowCount(0);

        for (Appointment a : list) {

            appointmentModel.addRow(new Object[]{
                a.appointmentId,
                a.patient.name,
                a.doctor.name,
                a.date,
                a.time,
                a.status
            });
        }
    }

    void refreshAppointmentTable() {

        List<Appointment> sorted = appointments.stream()

            .sorted(Comparator
                .comparing((Appointment a) -> a.date)
                .thenComparing(a -> a.time))

            .collect(Collectors.toList());

        displayAppointments(sorted);
    }

    // =================================================
    // CANCEL APPOINTMENT
    // =================================================
    void cancelAppointment() {

        int row = appointmentTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an appointment.");
            return;
        }

        int id = (int) appointmentModel.getValueAt(row, 0);

        Optional<Appointment> result = appointments.stream()
            .filter(a -> a.appointmentId == id)
            .findFirst();

        if (result.isPresent()) {

            Appointment a = result.get();

            if (!a.status.equals("Confirmed")) {
                JOptionPane.showMessageDialog(this,
                    "Only confirmed appointments can be cancelled.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel appointment " + id + "?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            a.status = "Cancelled";

            saveData();
            refreshAll();

            JOptionPane.showMessageDialog(this,
                "Appointment cancelled successfully!");
        }
    }

    // =================================================
    // COMPLETE APPOINTMENT
    // =================================================
    void completeAppointment() {

        int row = appointmentTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an appointment.");
            return;
        }

        int id = (int) appointmentModel.getValueAt(row, 0);

        Optional<Appointment> result = appointments.stream()
            .filter(a -> a.appointmentId == id)
            .findFirst();

        if (result.isPresent()) {

            Appointment a = result.get();

            if (!a.status.equals("Confirmed")) {
                JOptionPane.showMessageDialog(this,
                    "Only confirmed appointments can be completed.");
                return;
            }

            if (a.date.isAfter(LocalDate.now()) ||
                (a.date.equals(LocalDate.now()) &&
                 a.time.isAfter(LocalTime.now()))) {

                JOptionPane.showMessageDialog(this,
                    "Future appointments cannot be marked completed.");
                return;
            }

            a.status = "Completed";

            saveData();
            refreshAll();

            JOptionPane.showMessageDialog(this,
                "Appointment marked as completed!");
        }
    }

    // =================================================
    // REFRESH ALL GUI COMPONENTS
    // =================================================
    void refreshAll() {

        refreshPatientTable();
        refreshDoctorTable();
        refreshAppointmentTable();
        refreshDashboard();
        refreshComboBoxes();
    }

    // =================================================
    // REFRESH COMBOBOXES
    // =================================================
    void refreshComboBoxes() {

        Patient selectedPatient =
            patientBox.getSelectedItem() instanceof Patient
            ? (Patient) patientBox.getSelectedItem()
            : null;

        Doctor selectedDoctor =
            doctorBox.getSelectedItem() instanceof Doctor
            ? (Doctor) doctorBox.getSelectedItem()
            : null;

        patientBox.removeAllItems();
        doctorBox.removeAllItems();

        for (Patient p : patients) {
            patientBox.addItem(p);
        }

        for (Doctor d : doctors) {
            doctorBox.addItem(d);
        }

        if (selectedPatient != null) {
            patientBox.setSelectedItem(selectedPatient);
        }

        if (selectedDoctor != null) {
            doctorBox.setSelectedItem(selectedDoctor);
        }
    }

    // =================================================
    // FILE STORAGE - SAVE DATA
    // =================================================
    void saveData() {

        try (ObjectOutputStream out =
                 new ObjectOutputStream(
                     new FileOutputStream(DATA_FILE))) {

            out.writeObject(patients);
            out.writeObject(doctors);
            out.writeObject(appointments);

            out.writeInt(patientCounter);
            out.writeInt(doctorCounter);
            out.writeInt(appointmentCounter);

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(this,
                "Unable to save data: " + ex.getMessage());
        }
    }

    // =================================================
    // FILE STORAGE - LOAD DATA
    // =================================================
    @SuppressWarnings("unchecked")
    void loadData() {

        File file = new File(DATA_FILE);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in =
                 new ObjectInputStream(
                     new FileInputStream(file))) {

            patients = (ArrayList<Patient>) in.readObject();
            doctors = (ArrayList<Doctor>) in.readObject();
            appointments = (ArrayList<Appointment>) in.readObject();

            patientCounter = in.readInt();
            doctorCounter = in.readInt();
            appointmentCounter = in.readInt();

        } catch (Exception ex) {

            patients = new ArrayList<>();
            doctors = new ArrayList<>();
            appointments = new ArrayList<>();

            patientCounter = 101;
            doctorCounter = 201;
            appointmentCounter = 301;

            JOptionPane.showMessageDialog(this,
                "Saved data could not be loaded. " +
                "Starting with empty records.");
        }
    }

    // =================================================
    // MAIN METHOD
    // =================================================
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ClinicManagementSystem app =
                new ClinicManagementSystem();

            app.setVisible(true);
        });
    }
}
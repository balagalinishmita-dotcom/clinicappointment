/* ============================================
   CLINIC MANAGEMENT SYSTEM
   FRONTEND JAVASCRIPT
============================================ */

// DATA STORAGE

let patients = JSON.parse(localStorage.getItem("clinicPatients")) || [];
let doctors = JSON.parse(localStorage.getItem("clinicDoctors")) || [];
let appointments = JSON.parse(localStorage.getItem("clinicAppointments")) || [];

let patientCounter = Math.max(
    101, ...patients.map(p => Number(p.patientId) + 1)
);

let doctorCounter = Math.max(
    201, ...doctors.map(d => Number(d.doctorId) + 1)
);

let appointmentCounter = Math.max(
    301, ...appointments.map(a => Number(a.appointmentId) + 1)
);

// DEFAULT DOCTORS

if (doctors.length === 0) {
    doctors = [
        { doctorId: 201, name: "Dr. Sharma", specialization: "Cardiologist" },
        { doctorId: 202, name: "Dr. Mehta", specialization: "Dermatologist" },
        { doctorId: 203, name: "Dr. Rao", specialization: "General Physician" }
    ];

    doctorCounter = 204;
    saveData();
}

// SAVE DATA

function saveData() {
    localStorage.setItem("clinicPatients", JSON.stringify(patients));
    localStorage.setItem("clinicDoctors", JSON.stringify(doctors));
    localStorage.setItem("clinicAppointments", JSON.stringify(appointments));
}

// HTML SAFETY

function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    }[char]));
}

// NAVIGATION

const navButtons = document.querySelectorAll(".nav-btn");
const pages = document.querySelectorAll(".page");

const pageTitles = {
    dashboard: "Dashboard",
    patients: "Patients",
    doctors: "Doctors",
    booking: "Book Appointment",
    history: "Appointment History"
};

navButtons.forEach(button => {
    button.addEventListener("click", () => {
        showPage(button.dataset.page);
    });
});

function showPage(pageName) {
    pages.forEach(page => page.classList.remove("active"));

    navButtons.forEach(button => button.classList.remove("active"));

    document.getElementById(pageName).classList.add("active");

    document.querySelector(`[data-page="${pageName}"]`)
        .classList.add("active");

    document.getElementById("pageTitle").textContent =
        pageTitles[pageName];

    refreshAll();
}

// DATE DISPLAY

document.getElementById("todayDate").textContent =
    new Date().toLocaleDateString(undefined, {
        day: "numeric",
        month: "short",
        year: "numeric"
    });

// PATIENT REGISTRATION

document.getElementById("patientForm")
    .addEventListener("submit", function(e) {

        e.preventDefault();

        const name = document.getElementById("patientName").value.trim();
        const age = Number(document.getElementById("patientAge").value);
        const phone = document.getElementById("patientPhone").value.trim();

        if (!/^[\p{L} .'-]+$/u.test(name)) {
            alert("Please enter a valid patient name.");
            return;
        }

        if (!Number.isInteger(age) || age < 1 || age > 120) {
            alert("Age must be between 1 and 120.");
            return;
        }

        if (!/^[0-9]{10}$/.test(phone)) {
            alert("Phone number must contain 10 digits.");
            return;
        }

        const patient = {
            patientId: patientCounter++,
            name,
            age,
            phone
        };

        patients.push(patient);

        saveData();
        refreshAll();

        this.reset();

        alert("Patient registered successfully!");
    });

// SEARCH PATIENTS

document.getElementById("patientSearch")
    .addEventListener("input", refreshPatientTable);

function refreshPatientTable() {

    const keyword = document.getElementById("patientSearch")
        .value.trim().toLowerCase();

    const filtered = patients.filter(p =>
        p.name.toLowerCase().includes(keyword) ||
        String(p.patientId).includes(keyword)
    );

    const table = document.getElementById("patientTable");

    table.innerHTML = filtered.map(p => `
        <tr>
            <td>${p.patientId}</td>
            <td>${escapeHTML(p.name)}</td>
            <td>${p.age}</td>
            <td>${escapeHTML(p.phone)}</td>
        </tr>
    `).join("");
}

// DOCTOR REGISTRATION

document.getElementById("doctorForm")
    .addEventListener("submit", function(e) {

        e.preventDefault();

        const name = document.getElementById("doctorName")
            .value.trim();

        const specialization = document.getElementById("doctorSpecialization")
            .value.trim();

        if (!/^[\p{L} .'-]+$/u.test(name)) {
            alert("Please enter a valid doctor name.");
            return;
        }

        if (!specialization) {
            alert("Please enter specialization.");
            return;
        }

        const doctor = {
            doctorId: doctorCounter++,
            name,
            specialization
        };

        doctors.push(doctor);

        saveData();
        refreshAll();

        this.reset();

        alert("Doctor added successfully!");
    });

// SEARCH DOCTORS

document.getElementById("doctorSearch")
    .addEventListener("input", refreshDoctorTable);

function refreshDoctorTable() {

    const keyword = document.getElementById("doctorSearch")
        .value.trim().toLowerCase();

    const filtered = doctors.filter(d =>
        d.name.toLowerCase().includes(keyword) ||
        d.specialization.toLowerCase().includes(keyword) ||
        String(d.doctorId).includes(keyword)
    );

    document.getElementById("doctorTable").innerHTML =
        filtered.map(d => `
            <tr>
                <td>${d.doctorId}</td>
                <td>${escapeHTML(d.name)}</td>
                <td>${escapeHTML(d.specialization)}</td>
            </tr>
        `).join("");
}

// PATIENT & DOCTOR DROPDOWNS

function refreshDropdowns() {

    const patientBox = document.getElementById("bookingPatient");
    const doctorBox = document.getElementById("bookingDoctor");

    patientBox.innerHTML =
        '<option value="">Select Patient</option>' +
        patients.map(p => `
            <option value="${p.patientId}">
                ${escapeHTML(p.name)} (ID: ${p.patientId})
            </option>
        `).join("");

    doctorBox.innerHTML =
        '<option value="">Select Doctor</option>' +
        doctors.map(d => `
            <option value="${d.doctorId}">
                ${escapeHTML(d.name)} - ${escapeHTML(d.specialization)}
            </option>
        `).join("");
}

// APPOINTMENT TIME SLOTS

function generateTimeSlots() {

    const timeSelect = document.getElementById("bookingTime");

    timeSelect.innerHTML = '<option value="">Select Time Slot</option>';

    for (let hour = 9; hour < 18; hour++) {

        for (let minute of [0, 30]) {

            if (hour === 17 && minute === 30) {
                // Include 17:30 as the last slot
            }

            const time =
                `${String(hour).padStart(2, "0")}:` +
                `${String(minute).padStart(2, "0")}`;

            const option = document.createElement("option");

            option.value = time;
            option.textContent = time;

            timeSelect.appendChild(option);
        }
    }
}

// DATE RESTRICTION

const dateInput = document.getElementById("bookingDate");

function localDateString(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

dateInput.min = localDateString(new Date());

dateInput.value = localDateString(
    new Date(Date.now() + 24 * 60 * 60 * 1000)
);

// BOOK APPOINTMENT

document.getElementById("bookingForm")
    .addEventListener("submit", function(e) {

        e.preventDefault();

        const patientId = Number(
            document.getElementById("bookingPatient").value
        );

        const doctorId = Number(
            document.getElementById("bookingDoctor").value
        );

        const date = document.getElementById("bookingDate").value;
        const time = document.getElementById("bookingTime").value;

        const patient = patients.find(p => p.patientId === patientId);
        const doctor = doctors.find(d => d.doctorId === doctorId);

        if (!patient || !doctor) {
            alert("Please select a patient and doctor.");
            return;
        }

        if (!date || !time) {
            alert("Please select date and time.");
            return;
        }

        const appointmentDate = new Date(date + "T00:00:00");
        const today = new Date();
        today.setHours(0, 0, 0, 0);

        if (appointmentDate < today) {
            alert("Appointments cannot be booked for past dates.");
            return;
        }

        const appointmentDateTime = new Date(date + "T" + time);
        const now = new Date();

        if (appointmentDateTime <= now) {
            alert("Please select a future time.");
            return;
        }

        // CHECK DOCTOR AVAILABILITY

        const slotBooked = appointments.some(a =>
            Number(a.doctorId) === doctorId &&
            a.date === date &&
            a.time === time &&
            a.status === "Confirmed"
        );

        if (slotBooked) {
            alert("Doctor already has an appointment at this time.");
            return;
        }

        const appointment = {
            appointmentId: appointmentCounter++,
            patientId: patient.patientId,
            patientName: patient.name,
            doctorId: doctor.doctorId,
            doctorName: doctor.name,
            date,
            time,
            status: "Confirmed"
        };

        appointments.push(appointment);

        saveData();
        refreshAll();

        this.reset();

        dateInput.min = localDateString(new Date());

        dateInput.value = localDateString(
            new Date(Date.now() + 24 * 60 * 60 * 1000)
        );

        alert(
            "Appointment booked successfully!\nAppointment ID: " +
            appointment.appointmentId
        );
    });

// APPOINTMENT HISTORY SEARCH AND FILTER

document.getElementById("historySearch")
    .addEventListener("input", refreshAppointmentTable);

document.getElementById("statusFilter")
    .addEventListener("change", refreshAppointmentTable);

function refreshAppointmentTable() {

    const keyword = document.getElementById("historySearch")
        .value.trim().toLowerCase();

    const statusFilter = document.getElementById("statusFilter").value;

    const filtered = appointments.filter(a => {

        const matchesKeyword =
            String(a.appointmentId).includes(keyword) ||
            a.patientName.toLowerCase().includes(keyword) ||
            a.doctorName.toLowerCase().includes(keyword);

        const matchesStatus =
            statusFilter === "All" || a.status === statusFilter;

        return matchesKeyword && matchesStatus;
    });

    const table = document.getElementById("appointmentTable");

    table.innerHTML = filtered.map(a => {

        let statusClass = "status-confirmed";

        if (a.status === "Completed") {
            statusClass = "status-completed";
        }

        if (a.status === "Cancelled") {
            statusClass = "status-cancelled";
        }

        let actions = "";

        if (a.status === "Confirmed") {
            actions = `
                <button class="action-btn complete-btn"
                    data-action="complete"
                    data-id="${a.appointmentId}">
                    Complete
                </button>

                <button class="action-btn cancel-btn"
                    data-action="cancel"
                    data-id="${a.appointmentId}">
                    Cancel
                </button>
            `;
        } else {
            actions = "-";
        }

        return `
            <tr>
                <td>${a.appointmentId}</td>
                <td>${escapeHTML(a.patientName)}</td>
                <td>${escapeHTML(a.doctorName)}</td>
                <td>${escapeHTML(a.date)}</td>
                <td>${escapeHTML(a.time)}</td>
                <td>
                    <span class="status ${statusClass}">
                        ${escapeHTML(a.status)}
                    </span>
                </td>
                <td>${actions}</td>
            </tr>
        `;
    }).join("");
}

// APPOINTMENT ACTIONS

document.getElementById("appointmentTable")
    .addEventListener("click", function(e) {

        const button = e.target.closest("button[data-action]");

        if (!button) return;

        const id = Number(button.dataset.id);
        const action = button.dataset.action;

        const appointment = appointments.find(
            a => a.appointmentId === id
        );

        if (!appointment || appointment.status !== "Confirmed") {
            return;
        }

        if (action === "complete") {

            if (!confirm("Mark this appointment as completed?")) {
                return;
            }

            appointment.status = "Completed";
        }

        if (action === "cancel") {

            if (!confirm("Cancel this appointment?")) {
                return;
            }

            appointment.status = "Cancelled";
        }

        saveData();
        refreshAll();
    });

// DASHBOARD

function refreshDashboard() {

    document.getElementById("totalPatients").textContent =
        patients.length;

    document.getElementById("totalDoctors").textContent =
        doctors.length;

    document.getElementById("totalAppointments").textContent =
        appointments.length;

    document.getElementById("confirmedAppointments").textContent =
        appointments.filter(a => a.status === "Confirmed").length;

    document.getElementById("completedAppointments").textContent =
        appointments.filter(a => a.status === "Completed").length;

    document.getElementById("cancelledAppointments").textContent =
        appointments.filter(a => a.status === "Cancelled").length;

    // RECENT APPOINTMENTS

    const recent = [...appointments]
        .sort((a, b) =>
            b.appointmentId - a.appointmentId
        )
        .slice(0, 5);

    document.getElementById("recentTable").innerHTML =
        recent.map(a => {

            let statusClass = "status-confirmed";

            if (a.status === "Completed") {
                statusClass = "status-completed";
            }

            if (a.status === "Cancelled") {
                statusClass = "status-cancelled";
            }

            return `
                <tr>
                    <td>${a.appointmentId}</td>
                    <td>${escapeHTML(a.patientName)}</td>
                    <td>${escapeHTML(a.doctorName)}</td>
                    <td>${escapeHTML(a.date)}</td>
                    <td>${escapeHTML(a.time)}</td>
                    <td>
                        <span class="status ${statusClass}">
                            ${escapeHTML(a.status)}
                        </span>
                    </td>
                </tr>
            `;
        }).join("");
}

// REFRESH ALL

function refreshAll() {

    refreshDashboard();
    refreshPatientTable();
    refreshDoctorTable();
    refreshDropdowns();
    refreshAppointmentTable();
}

// DARK/LIGHT MODE

const themeBtn = document.getElementById("themeBtn");

if (localStorage.getItem("clinicTheme") === "dark") {
    document.body.classList.add("dark");
}

updateThemeButton();

themeBtn.addEventListener("click", function() {

    document.body.classList.toggle("dark");

    const theme = document.body.classList.contains("dark")
        ? "dark"
        : "light";

    localStorage.setItem("clinicTheme", theme);

    updateThemeButton();
});

function updateThemeButton() {

    themeBtn.textContent =
        document.body.classList.contains("dark")
        ? "☀ Light Mode"
        : "☾ Dark Mode";
}

// INITIALIZATION

generateTimeSlots();
refreshAll();
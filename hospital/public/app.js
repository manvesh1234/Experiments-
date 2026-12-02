
// ============================================
// MEDICORE HMS - FRONTEND + MYSQL CONNECTION
// ============================================

const API = "/api";

let data = {
    patients: [],
    doctors: [],
    admissions: [],
    bills: [],
    discharges: [],
    departments: [],
    rooms: [],
    dashboard: {}
};

let currentFormType = "";

// ============================================
// 1. HELPER FUNCTIONS
// ============================================

const $ = selector => document.querySelector(selector);

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

function formatCurrency(value) {
    return "₹" + Number(value || 0).toLocaleString("en-IN");
}

function today() {
    const date = new Date();
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

function showToast(message) {
    const toast = $("#toast");
    toast.textContent = message;
    toast.classList.add("show");

    clearTimeout(showToast.timer);

    showToast.timer = setTimeout(() => {
        toast.classList.remove("show");
    }, 3000);
}

// Send requests to Express backend
async function apiRequest(endpoint, options = {}) {
    const response = await fetch(`${API}${endpoint}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...options.headers
        }
    });

    const result = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(result.message || "Something went wrong.");
    }

    return result;
}

// ============================================
// 2. FETCH DATA FROM MYSQL
// ============================================

async function loadData() {
    try {
        const [
            patients,
            doctors,
            admissions,
            bills,
            discharges,
            departments,
            rooms,
            dashboard
        ] = await Promise.all([
            apiRequest("/patients"),
            apiRequest("/doctors"),
            apiRequest("/admissions"),
            apiRequest("/bills"),
            apiRequest("/discharges"),
            apiRequest("/departments"),
            apiRequest("/rooms"),
            apiRequest("/dashboard")
        ]);

        data.patients = patients;
        data.doctors = doctors;
        data.admissions = admissions;
        data.bills = bills;
        data.discharges = discharges;
        data.departments = departments;
        data.rooms = rooms;
        data.dashboard = dashboard;

        renderAll();

    } catch (error) {
        console.error("Database Error:", error);
        showToast("Unable to load database records: " + error.message);
    }
}

// ============================================
// 3. NAVIGATION
// ============================================

function showPage(pageName) {
    document.querySelectorAll(".page").forEach(page => {
        page.classList.toggle("active", page.id === pageName);
    });

    document.querySelectorAll(".nav-link").forEach(link => {
        link.classList.toggle("active", link.dataset.page === pageName);
    });

    $("#breadcrumb").textContent =
        pageName.charAt(0).toUpperCase() + pageName.slice(1);

    $("#sidebar").classList.remove("open");

    renderAll();
}

document.querySelectorAll(".nav-link").forEach(link => {
    link.addEventListener("click", () => {
        showPage(link.dataset.page);
    });
});

document.addEventListener("click", event => {
    const pageButton = event.target.closest("[data-page]");

    if (pageButton && !pageButton.classList.contains("nav-link")) {
        showPage(pageButton.dataset.page);
    }
});

$("#menuToggle").addEventListener("click", () => {
    $("#sidebar").classList.toggle("open");
});

// ============================================
// 4. DASHBOARD
// ============================================

function renderDashboard() {
    $("#statPatients").textContent = data.dashboard.patients ?? 0;
    $("#statDoctors").textContent = data.dashboard.doctors ?? 0;
    $("#statAdmissions").textContent = data.dashboard.admissions ?? 0;

    $("#statRevenue").textContent =
        formatCurrency(data.dashboard.revenue);

    const recent = data.patients.slice(0, 5);

    $("#recentPatients").innerHTML = recent.length
        ? recent.map(patient => `
            <tr>
                <td><strong>${escapeHTML(patient.patient_name)}</strong></td>
                <td>${escapeHTML(patient.gender)}</td>
                <td>${escapeHTML(patient.phone)}</td>
                <td>
                    ${deleteButton("patients", patient.patient_id)}
                </td>
            </tr>
        `).join("")
        : emptyRow(4);
}

// ============================================
// 5. PATIENTS
// ============================================

function renderPatients(search = "") {
    const filtered = data.patients.filter(patient =>
        `${patient.patient_name} ${patient.phone} ${patient.blood_group || ""}`
            .toLowerCase()
            .includes(search.toLowerCase())
    );

    $("#patientsTable").innerHTML = filtered.length
        ? filtered.map(patient => `
            <tr>
                <td>#P-${patient.patient_id}</td>
                <td><strong>${escapeHTML(patient.patient_name)}</strong></td>
                <td>${escapeHTML(patient.age)}</td>
                <td>${escapeHTML(patient.gender)}</td>
                <td>${escapeHTML(patient.phone)}</td>
                <td>${escapeHTML(patient.blood_group || "-")}</td>
                <td>${deleteButton("patients", patient.patient_id)}</td>
            </tr>
        `).join("")
        : emptyRow(7);
}

// ============================================
// 6. DOCTORS
// ============================================

function renderDoctors(search = "") {
    const filtered = data.doctors.filter(doctor =>
        `${doctor.doctor_name} ${doctor.specialization} ${doctor.department_name || ""}`
            .toLowerCase()
            .includes(search.toLowerCase())
    );

    $("#doctorsTable").innerHTML = filtered.length
        ? filtered.map(doctor => `
            <tr>
                <td>#D-${doctor.doctor_id}</td>
                <td><strong>${escapeHTML(doctor.doctor_name)}</strong></td>
                <td>${escapeHTML(doctor.specialization)}</td>
                <td>${escapeHTML(doctor.phone)}</td>
                <td>${escapeHTML(doctor.department_name || "-")}</td>
                <td>${deleteButton("doctors", doctor.doctor_id)}</td>
            </tr>
        `).join("")
        : emptyRow(6);
}

// ============================================
// 7. ADMISSIONS
// ============================================

function renderAdmissions() {
    $("#admissionsTable").innerHTML = data.admissions.length
        ? data.admissions.map(admission => `
            <tr>
                <td>#A-${admission.admission_id}</td>
                <td><strong>${escapeHTML(admission.patient_name)}</strong></td>
                <td>${escapeHTML(admission.doctor_name)}</td>
                <td>${escapeHTML(admission.room_number)}</td>
                <td>${escapeHTML(admission.admission_date)}</td>
                <td>
                    <span class="status ${admission.status.toLowerCase()}">
                        ${escapeHTML(admission.status)}
                    </span>
                </td>
            </tr>
        `).join("")
        : emptyRow(6);
}

// ============================================
// 8. BILLING
// ============================================

function renderBilling() {
    $("#billingTable").innerHTML = data.bills.length
        ? data.bills.map(bill => `
            <tr>
                <td>#B-${bill.bill_id}</td>
                <td><strong>${escapeHTML(bill.patient_name)}</strong></td>
                <td>${formatCurrency(bill.amount)}</td>
                <td>${escapeHTML(bill.bill_date)}</td>
                <td>
                    <span class="status ${bill.payment_status.toLowerCase()}">
                        ${escapeHTML(bill.payment_status)}
                    </span>
                </td>
            </tr>
        `).join("")
        : emptyRow(5);
}

// ============================================
// 9. DISCHARGE
// ============================================

function renderDischarges() {
    $("#dischargeTable").innerHTML = data.discharges.length
        ? data.discharges.map(discharge => `
            <tr>
                <td>#X-${discharge.discharge_id}</td>
                <td><strong>${escapeHTML(discharge.patient_name)}</strong></td>
                <td>#A-${discharge.admission_id}</td>
                <td>${escapeHTML(discharge.discharge_date)}</td>
                <td>${escapeHTML(discharge.discharge_summary || "-")}</td>
            </tr>
        `).join("")
        : emptyRow(5);
}

// ============================================
// 10. COMMON TABLE FUNCTIONS
// ============================================

function emptyRow(columns) {
    return `
        <tr>
            <td colspan="${columns}" class="empty-state">
                No records found
            </td>
        </tr>
    `;
}

function deleteButton(type, id) {
    return `
        <button class="action-delete"
            data-delete="${type}"
            data-id="${id}">
            Delete
        </button>
    `;
}

function renderAll() {
    renderDashboard();
    renderPatients($("#patientSearch")?.value || "");
    renderDoctors($("#doctorSearch")?.value || "");
    renderAdmissions();
    renderBilling();
    renderDischarges();
}

// ============================================
// 11. FORM DEFINITIONS
// ============================================

const formDefinitions = {
    patient: {
        title: "Register New Patient",
        fields: [
            {
                name: "patient_name",
                label: "Patient Name",
                required: true,
                placeholder: "Enter full name"
            },
            {
                name: "age",
                label: "Age",
                type: "number",
                required: true
            },
            {
                name: "gender",
                label: "Gender",
                type: "select",
                required: true,
                options: ["Male", "Female", "Other"]
            },
            {
                name: "phone",
                label: "Phone Number",
                required: true,
                placeholder: "10-digit phone number"
            },
            {
                name: "blood_group",
                label: "Blood Group",
                type: "select",
                options: ["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"]
            },
            {
                name: "address",
                label: "Address",
                placeholder: "Enter address",
                full: true
            }
        ]
    },

    doctor: {
        title: "Register New Doctor",
        fields: [
            {
                name: "doctor_name",
                label: "Doctor Name",
                required: true
            },
            {
                name: "specialization",
                label: "Specialization",
                required: true
            },
            {
                name: "phone",
                label: "Phone Number",
                required: true
            },
            {
                name: "department_id",
                label: "Department",
                type: "select",
                required: true,
                options: () => data.departments.map(department => ({
                    value: department.department_id,
                    label: department.department_name
                }))
            },
            {
                name: "email",
                label: "Email",
                type: "email"
            }
        ]
    },

    admission: {
        title: "New Patient Admission",
        fields: [
            {
                name: "patient_id",
                label: "Patient",
                type: "select",
                required: true,
                options: () => data.patients.map(patient => ({
                    value: patient.patient_id,
                    label: patient.patient_name
                }))
            },
            {
                name: "doctor_id",
                label: "Doctor",
                type: "select",
                required: true,
                options: () => data.doctors.map(doctor => ({
                    value: doctor.doctor_id,
                    label: doctor.doctor_name
                }))
            },
            {
                name: "room_id",
                label: "Available Room",
                type: "select",
                required: true,
                options: () => data.rooms
                    .filter(room => room.status === "Available")
                    .map(room => ({
                        value: room.room_id,
                        label: `${room.room_number} (${room.room_type})`
                    }))
            },
            {
                name: "admission_date",
                label: "Admission Date",
                type: "date",
                required: true
            },
            {
                name: "reason",
                label: "Reason for Admission",
                placeholder: "Enter reason",
                full: true
            }
        ]
    },

    bill: {
        title: "Create Patient Bill",
        fields: [
            {
                name: "patient_id",
                label: "Patient",
                type: "select",
                required: true,
                options: () => data.patients.map(patient => ({
                    value: patient.patient_id,
                    label: patient.patient_name
                }))
            },
            {
                name: "admission_id",
                label: "Admission",
                type: "select",
                options: () => [
                    { value: "", label: "No admission linked" },
                    ...data.admissions.map(admission => ({
                        value: admission.admission_id,
                        label: `#${admission.admission_id} - ${admission.patient_name}`
                    }))
                ]
            },
            {
                name: "amount",
                label: "Bill Amount (₹)",
                type: "number",
                required: true
            },
            {
                name: "bill_date",
                label: "Bill Date",
                type: "date",
                required: true
            },
            {
                name: "payment_status",
                label: "Payment Status",
                type: "select",
                required: true,
                options: ["Pending", "Paid"]
            }
        ]
    },

    discharge: {
        title: "Discharge Patient",
        fields: [
            {
                name: "admission_id",
                label: "Active Admission",
                type: "select",
                required: true,
                options: () => data.admissions
                    .filter(admission => admission.status === "Active")
                    .map(admission => ({
                        value: admission.admission_id,
                        label: `#${admission.admission_id} - ${admission.patient_name}`
                    }))
            },
            {
                name: "discharge_date",
                label: "Discharge Date",
                type: "date",
                required: true
            },
            {
                name: "discharge_summary",
                label: "Discharge Summary",
                type: "textarea",
                required: true,
                full: true
            }
        ]
    }
};

// ============================================
// 12. OPEN FORM MODAL
// ============================================

function openModal(type) {
    const definition = formDefinitions[type];

    if (!definition) return;

    if (type === "admission" &&
        (!data.patients.length || !data.doctors.length)) {
        showToast("Add patients and doctors first.");
        return;
    }

    if (type === "admission" &&
        !data.rooms.some(room => room.status === "Available")) {
        showToast("No available rooms.");
        return;
    }

    if (type === "bill" && !data.patients.length) {
        showToast("Register a patient first.");
        return;
    }

    if (type === "discharge" &&
        !data.admissions.some(a => a.status === "Active")) {
        showToast("No active admissions found.");
        return;
    }

    currentFormType = type;
    $("#modalTitle").textContent = definition.title;

    $("#formFields").innerHTML = definition.fields.map(field => {
        let control = "";

        if (field.type === "select") {
            const options = typeof field.options === "function"
                ? field.options()
                : field.options;

            control = `
                <select class="form-control"
                    name="${field.name}"
                    ${field.required ? "required" : ""}>
                    <option value="">Select ${field.label}</option>
                    ${options.map(option => {
                        const value = typeof option === "object"
                            ? option.value
                            : option;

                        const label = typeof option === "object"
                            ? option.label
                            : option;

                        if (value === "") {
                            return `<option value="">${escapeHTML(label)}</option>`;
                        }

                        return `<option value="${escapeHTML(value)}">${escapeHTML(label)}</option>`;
                    }).join("")}
                </select>
            `;
        } else if (field.type === "textarea") {
            control = `
                <textarea class="form-control"
                    name="${field.name}"
                    rows="3"
                    placeholder="${field.placeholder || ""}"
                    ${field.required ? "required" : ""}></textarea>
            `;
        } else {
            control = `
                <input class="form-control"
                    name="${field.name}"
                    type="${field.type || "text"}"
                    placeholder="${field.placeholder || ""}"
                    ${field.name.includes("date") ? `value="${today()}"` : ""}
                    ${field.type === "number" ? 'min="0"' : ""}
                    ${field.required ? "required" : ""}>
            `;
        }

        return `
            <div class="form-field ${field.full ? "full" : ""}">
                <label>${field.label}</label>
                ${control}
            </div>
        `;
    }).join("");

    $("#modalOverlay").classList.add("show");
}

function closeModal() {
    $("#modalOverlay").classList.remove("show");
    $("#recordForm").reset();
}

// ============================================
// 13. SAVE RECORDS TO MYSQL
// ============================================

$("#recordForm").addEventListener("submit", async event => {
    event.preventDefault();

    const formData = Object.fromEntries(
        new FormData(event.target).entries()
    );

    try {
        if (currentFormType === "patient") {
            if (!/^\d{10}$/.test(formData.phone)) {
                showToast("Enter a valid 10-digit phone number.");
                return;
            }

            formData.age = Number(formData.age);

            await apiRequest("/patients", {
                method: "POST",
                body: JSON.stringify(formData)
            });
        }

        else if (currentFormType === "doctor") {
            if (!/^\d{10}$/.test(formData.phone)) {
                showToast("Enter a valid 10-digit phone number.");
                return;
            }

            formData.department_id = Number(formData.department_id);

            await apiRequest("/doctors", {
                method: "POST",
                body: JSON.stringify(formData)
            });
        }

        else if (currentFormType === "admission") {
            formData.patient_id = Number(formData.patient_id);
            formData.doctor_id = Number(formData.doctor_id);
            formData.room_id = Number(formData.room_id);

            await apiRequest("/admissions", {
                method: "POST",
                body: JSON.stringify(formData)
            });
        }

        else if (currentFormType === "bill") {
            formData.patient_id = Number(formData.patient_id);
            formData.amount = Number(formData.amount);

            formData.admission_id = formData.admission_id
                ? Number(formData.admission_id)
                : null;

            await apiRequest("/bills", {
                method: "POST",
                body: JSON.stringify(formData)
            });
        }

        else if (currentFormType === "discharge") {
            formData.admission_id = Number(formData.admission_id);

            await apiRequest("/discharges", {
                method: "POST",
                body: JSON.stringify(formData)
            });
        }

        closeModal();

        await loadData();

        showToast("Record saved successfully in MySQL!");

    } catch (error) {
        console.error(error);
        showToast(error.message);
    }
});

// ============================================
// 14. DELETE PATIENTS AND DOCTORS
// ============================================

document.addEventListener("click", async event => {
    const button = event.target.closest("[data-delete]");

    if (!button) return;

    const type = button.dataset.delete;
    const id = button.dataset.id;

    const endpoints = {
        patients: "/patients/",
        doctors: "/doctors/"
    };

    if (!endpoints[type]) return;

    if (!confirm("Are you sure you want to delete this record?")) {
        return;
    }

    try {
        await apiRequest(endpoints[type] + id, {
            method: "DELETE"
        });

        await loadData();

        showToast("Record deleted from MySQL!");

    } catch (error) {
        showToast(error.message);
    }
});

// ============================================
// 15. SEARCH
// ============================================

$("#patientSearch").addEventListener("input", event => {
    renderPatients(event.target.value);
});

$("#doctorSearch").addEventListener("input", event => {
    renderDoctors(event.target.value);
});

// ============================================
// 16. MODAL CONTROLS
// ============================================

$("#closeModal").addEventListener("click", closeModal);
$("#cancelModal").addEventListener("click", closeModal);

$("#modalOverlay").addEventListener("click", event => {
    if (event.target.id === "modalOverlay") {
        closeModal();
    }
});

// ============================================
// 17. QUICK ACTION BUTTONS
// ============================================

document.addEventListener("click", event => {
    const button = event.target.closest("[data-action]");

    if (!button) return;

    const action = button.dataset.action;
    const type = action.replace("add-", "");

    openModal(type);
});

// ============================================
// 18. DATE AND INITIALIZATION
// ============================================

$("#todayDate").textContent = new Date().toLocaleDateString(
    "en-IN",
    {
        day: "numeric",
        month: "short",
        year: "numeric"
    }
);

// Load real records from MySQL when page opens
loadData();

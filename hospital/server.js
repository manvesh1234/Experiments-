
const express = require("express");
const mysql = require("mysql2/promise");
const dotenv = require("dotenv");
const path = require("path");

dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(express.json());
app.use(express.static(path.join(__dirname, "public")));

// MySQL connection pool
const db = mysql.createPool({
    host: process.env.DB_HOST,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_NAME,
    waitForConnections: true,
    connectionLimit: 10,
    dateStrings: true
});

// Helper: send server errors
function handleError(res, error) {
    console.error(error);
    res.status(500).json({
        success: false,
        message: "Something went wrong on the server."
    });
}

// ==========================================
// 1. DASHBOARD API
// ==========================================

app.get("/api/dashboard", async (req, res) => {
    try {
        const [[patients]] = await db.query(
            "SELECT COUNT(*) AS total FROM patients"
        );

        const [[doctors]] = await db.query(
            "SELECT COUNT(*) AS total FROM doctors"
        );

        const [[admissions]] = await db.query(
            "SELECT COUNT(*) AS total FROM admissions WHERE status = 'Active'"
        );

        const [[revenue]] = await db.query(
            "SELECT COALESCE(SUM(amount), 0) AS total FROM bills WHERE payment_status = 'Paid'"
        );

        res.json({
            patients: patients.total,
            doctors: doctors.total,
            admissions: admissions.total,
            revenue: revenue.total
        });
    } catch (error) {
        handleError(res, error);
    }
});

// ==========================================
// 2. PATIENT APIs
// ==========================================

// Get all patients
app.get("/api/patients", async (req, res) => {
    try {
        const [rows] = await db.query(
            "SELECT * FROM patients ORDER BY patient_id DESC"
        );
        res.json(rows);
    } catch (error) {
        handleError(res, error);
    }
});

// Add patient
app.post("/api/patients", async (req, res) => {
    try {
        const { patient_name, age, gender, phone, blood_group, address } = req.body;

        if (!patient_name || !age || !gender || !phone) {
            return res.status(400).json({ message: "Please fill all required fields." });
        }

        const [result] = await db.query(
            `INSERT INTO patients
            (patient_name, age, gender, phone, blood_group, address)
            VALUES (?, ?, ?, ?, ?, ?)`,
            [patient_name, age, gender, phone, blood_group || null, address || null]
        );

        res.status(201).json({
            success: true,
            message: "Patient added successfully.",
            patient_id: result.insertId
        });
    } catch (error) {
        handleError(res, error);
    }
});

// Delete patient
app.delete("/api/patients/:id", async (req, res) => {
    try {
        const [result] = await db.query(
            "DELETE FROM patients WHERE patient_id = ?",
            [req.params.id]
        );

        if (!result.affectedRows) {
            return res.status(404).json({ message: "Patient not found." });
        }

        res.json({ success: true, message: "Patient deleted successfully." });
    } catch (error) {
        handleError(res, error);
    }
});

// ==========================================
// 3. DOCTOR APIs
// ==========================================

// Get all doctors
app.get("/api/doctors", async (req, res) => {
    try {
        const [rows] = await db.query(`
            SELECT d.*, dep.department_name
            FROM doctors d
            LEFT JOIN departments dep
            ON d.department_id = dep.department_id
            ORDER BY d.doctor_id DESC
        `);

        res.json(rows);
    } catch (error) {
        handleError(res, error);
    }
});

// Add doctor
app.post("/api/doctors", async (req, res) => {
    try {
        const { doctor_name, specialization, phone, department_id, email } = req.body;

        if (!doctor_name || !specialization || !phone) {
            return res.status(400).json({ message: "Please fill all required fields." });
        }

        const [result] = await db.query(
            `INSERT INTO doctors
            (doctor_name, specialization, phone, department_id, email)
            VALUES (?, ?, ?, ?, ?)`,
            [doctor_name, specialization, phone, department_id || null, email || null]
        );

        res.status(201).json({
            success: true,
            message: "Doctor added successfully.",
            doctor_id: result.insertId
        });
    } catch (error) {
        handleError(res, error);
    }
});

// Delete doctor
app.delete("/api/doctors/:id", async (req, res) => {
    try {
        const [result] = await db.query(
            "DELETE FROM doctors WHERE doctor_id = ?",
            [req.params.id]
        );

        if (!result.affectedRows) {
            return res.status(404).json({ message: "Doctor not found." });
        }

        res.json({ success: true, message: "Doctor deleted successfully." });
    } catch (error) {
        handleError(res, error);
    }
});

// ==========================================
// 4. ADMISSION APIs
// ==========================================

// Get all admissions
app.get("/api/admissions", async (req, res) => {
    try {
        const [rows] = await db.query(`
            SELECT
                a.admission_id,
                a.patient_id,
                p.patient_name,
                a.doctor_id,
                d.doctor_name,
                a.room_id,
                r.room_number,
                a.admission_date,
                a.reason,
                a.status
            FROM admissions a
            JOIN patients p ON a.patient_id = p.patient_id
            JOIN doctors d ON a.doctor_id = d.doctor_id
            JOIN rooms r ON a.room_id = r.room_id
            ORDER BY a.admission_id DESC
        `);

        res.json(rows);
    } catch (error) {
        handleError(res, error);
    }
});

// Add admission
app.post("/api/admissions", async (req, res) => {
    const connection = await db.getConnection();

    try {
        const { patient_id, doctor_id, room_id, admission_date, reason } = req.body;

        if (!patient_id || !doctor_id || !room_id || !admission_date) {
            return res.status(400).json({ message: "Please fill all required fields." });
        }

        await connection.beginTransaction();

        const [rooms] = await connection.query(
            "SELECT status FROM rooms WHERE room_id = ? FOR UPDATE",
            [room_id]
        );

        if (!rooms.length) {
            await connection.rollback();
            return res.status(404).json({ message: "Room not found." });
        }

        if (rooms[0].status !== "Available") {
            await connection.rollback();
            return res.status(400).json({ message: "This room is not available." });
        }

        const [result] = await connection.query(
            `INSERT INTO admissions
            (patient_id, doctor_id, room_id, admission_date, reason, status)
            VALUES (?, ?, ?, ?, ?, 'Active')`,
            [patient_id, doctor_id, room_id, admission_date, reason || null]
        );

        await connection.query(
            "UPDATE rooms SET status = 'Occupied' WHERE room_id = ?",
            [room_id]
        );

        await connection.commit();

        res.status(201).json({
            success: true,
            message: "Patient admitted successfully.",
            admission_id: result.insertId
        });
    } catch (error) {
        await connection.rollback();
        handleError(res, error);
    } finally {
        connection.release();
    }
});

// ==========================================
// 5. BILLING APIs
// ==========================================

// Get all bills
app.get("/api/bills", async (req, res) => {
    try {
        const [rows] = await db.query(`
            SELECT
                b.*,
                p.patient_name
            FROM bills b
            JOIN patients p ON b.patient_id = p.patient_id
            ORDER BY b.bill_id DESC
        `);

        res.json(rows);
    } catch (error) {
        handleError(res, error);
    }
});

// Create bill
app.post("/api/bills", async (req, res) => {
    try {
        const { patient_id, admission_id, amount, bill_date, payment_status } = req.body;

        if (!patient_id || amount === undefined || Number(amount) <= 0 || !bill_date) {
            return res.status(400).json({ message: "Please provide valid bill details." });
        }

        const [result] = await db.query(
            `INSERT INTO bills
            (patient_id, admission_id, amount, bill_date, payment_status)
            VALUES (?, ?, ?, ?, ?)`,
            [
                patient_id,
                admission_id || null,
                amount,
                bill_date,
                payment_status || "Pending"
            ]
        );

        res.status(201).json({
            success: true,
            message: "Bill created successfully.",
            bill_id: result.insertId
        });
    } catch (error) {
        handleError(res, error);
    }
});

// ==========================================
// 6. DISCHARGE APIs
// ==========================================

// Get discharge records
app.get("/api/discharges", async (req, res) => {
    try {
        const [rows] = await db.query(`
            SELECT
                dis.discharge_id,
                dis.admission_id,
                p.patient_name,
                dis.discharge_date,
                dis.discharge_summary
            FROM discharges dis
            JOIN admissions a ON dis.admission_id = a.admission_id
            JOIN patients p ON a.patient_id = p.patient_id
            ORDER BY dis.discharge_id DESC
        `);

        res.json(rows);
    } catch (error) {
        handleError(res, error);
    }
});

// Discharge patient
app.post("/api/discharges", async (req, res) => {
    const connection = await db.getConnection();

    try {
        const { admission_id, discharge_date, discharge_summary } = req.body;

        if (!admission_id || !discharge_date) {
            return res.status(400).json({ message: "Please provide admission and discharge date." });
        }

        await connection.beginTransaction();

        const [admissions] = await connection.query(
            "SELECT room_id, status FROM admissions WHERE admission_id = ? FOR UPDATE",
            [admission_id]
        );

        if (!admissions.length || admissions[0].status !== "Active") {
            await connection.rollback();
            return res.status(400).json({ message: "Active admission not found." });
        }

        const roomId = admissions[0].room_id;

        await connection.query(
            `INSERT INTO discharges
            (admission_id, discharge_date, discharge_summary)
            VALUES (?, ?, ?)`,
            [admission_id, discharge_date, discharge_summary || null]
        );

        await connection.query(
            "UPDATE admissions SET status = 'Discharged' WHERE admission_id = ?",
            [admission_id]
        );

        await connection.query(
            "UPDATE rooms SET status = 'Available' WHERE room_id = ?",
            [roomId]
        );

        await connection.commit();

        res.status(201).json({
            success: true,
            message: "Patient discharged successfully."
        });
    } catch (error) {
        await connection.rollback();
        handleError(res, error);
    } finally {
        connection.release();
    }
});

// ==========================================
// 7. DEPARTMENTS AND ROOMS
// ==========================================

app.get("/api/departments", async (req, res) => {
    try {
        const [rows] = await db.query(
            "SELECT * FROM departments ORDER BY department_name"
        );
        res.json(rows);
    } catch (error) {
        handleError(res, error);
    }
});

app.get("/api/rooms", async (req, res) => {
    try {
        const [rows] = await db.query(
            "SELECT * FROM rooms ORDER BY room_number"
        );
        res.json(rows);
    } catch (error) {
        handleError(res, error);
    }
});

// ==========================================
// START SERVER
// ==========================================

async function startServer() {
    try {
        const connection = await db.getConnection();

        console.log("MySQL Connected Successfully!");

        connection.release();

        app.listen(PORT, () => {
            console.log(`MediCore Hospital Server running at http://localhost:${PORT}`);
        });
    } catch (error) {
        console.error("MySQL Connection Error:", error.message);
        process.exit(1);
    }
}

startServer();

# MediCore HMS — Hospital Management System (Java / Swing)

A desktop Hospital Management System covering **patients, doctors, admissions, billing and discharge**.
Pure Java — **no external libraries**, no database server. The UI is hand-painted with Java2D
(custom buttons, cards, rounded inputs, status badges, charts, icon set, toasts and dialogs).

![Dashboard](docs/dashboard.png)

## Run

```bash
java -jar MediCoreHMS.jar          # prebuilt (needs Java 11+)
# or build from source (needs a JDK 11+):
./build.sh        # macOS / Linux
build.bat         # Windows
```

**Login:** `admin` / `admin123`

On first launch the app seeds demo doctors, patients, admissions and bills.
Data is saved automatically to `~/.medicore-hms/data.bin` (delete that file to reset).

## Modules

| Module | What it does |
|---|---|
| **Dashboard** | Live KPIs (patients, doctors, admitted, revenue, dues), bed occupancy by ward, 7-day admissions chart, recent admissions |
| **Patients** | Register / edit / delete, validation, search, sortable columns, admitted vs outpatient badge |
| **Doctors** | Roster, specialization, consult fee, availability toggle, delete guard when treating patients |
| **Admissions** | Admit with doctor + ward + free-bed picker; one active stay per patient; auto-opens a bill |
| **Billing** | Itemised charges, partial/full payments (Cash/Card/UPI/Insurance/Net Banking), HTML invoice with export & print |
| **Discharge** | Room charges computed per day, balance must be settled, discharge summary saved, history view |

## Business rules enforced
- A patient can't be admitted twice; a doctor on leave can't be assigned; an occupied bed can't be booked.
- Admission automatically creates a bill (registration fee + consultation).
- Room charge = ward tariff × days (partial day rounds up, min 1 day), added at discharge.
- **Discharge is blocked until the bill is fully paid.**
- Patients with admission history and doctors treating admitted patients can't be deleted.

## Project layout
```
src/com/hms/
  Main.java
  model/    Patient, Doctor, Admission, Bill, RoomType
  service/  Hospital        (business rules + persistence + seed data)
  ui/       Theme, Widgets, Icons, Fmt, Toast, Dialogs, FormDialog,
            Page/TablePage, Dashboard/Patients/Doctors/Admissions/Billing/Discharge pages,
            Flows (admit, discharge, charge, payment, invoice), Sidebar, MainFrame, LoginFrame
```

## Ideas to extend
JDBC/SQLite storage in `Hospital`, role-based users, appointment scheduling, PDF invoices, lab/pharmacy modules.

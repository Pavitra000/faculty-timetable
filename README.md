# Faculty Display TimeTable - Problem 3.4

A faculty member signs in and sees every scheduled session for the courses assigned to them. Each timetable row shows the day, time, course code, course name, specialization, and room number. Selecting a row displays every student enrolled in that course.

## Technology

- Frontend: React 18 + Vite
- Backend: Java 17+ + Spring Boot 3.2.5 + Spring Security + Spring Data JPA
- Database: MySQL 8.0.16+
- Authentication: Google OAuth 2.0 / OpenID Connect

## Roles

| Role | Access |
|---|---|
| FACULTY | View their own timetable and the enrolled students for courses they teach. |
| ADMIN | Select any faculty member, view that faculty timetable, and view enrolled students. |

The ADMIN role is an additional demonstration feature. The normal faculty flow directly opens that faculty member's own timetable after login.

## 1. Configure Google sign-in

1. Open the [Google Cloud Console](https://console.cloud.google.com/) and create or select a project.
2. Configure the OAuth consent screen. For testing, add the Google accounts that will sign in as test users.
3. Create an OAuth Client ID with application type **Web application**.
4. Add this exact authorized redirect URI:

   `http://localhost:8080/login/oauth2/code/google`

5. Copy the Client ID and Client Secret. Keep the secret private; do not commit it to Git.

## 2. Create and seed the MySQL database

Start MySQL, then edit the three email variables at the top of `database/insert_timetable.sql`:

```sql
SET @admin_email = 'your.admin.email@gmail.com';
SET @faculty1_email = 'your.faculty.email@gmail.com';
SET @faculty2_email = 'your.faculty2.email@gmail.com';
```

Use the exact Google account e-mail addresses that will be used during sign-in. The first faculty account is the normal faculty demo account; the second is included for the sample data and optional second-faculty demo.

Run the scripts in this order from the project root:

```sql
SOURCE database/create_timetable.sql;
SOURCE database/alter_timetable.sql;
SOURCE database/insert_timetable.sql;
```

Or from a terminal:

```bash
mysql -u root -p < database/create_timetable.sql
mysql -u root -p timetable_db < database/alter_timetable.sql
mysql -u root -p timetable_db < database/insert_timetable.sql
```

**Important:** `create_timetable.sql` and `alter_timetable.sql` are first-time schema scripts. Run them once on a newly created database. The sample-data script is safe to run again; it uses natural keys and does not depend on fixed auto-increment IDs.

The sample data creates four courses, six students, course enrollments, and weekly timetable slots. The timetable has two meeting sessions per course, so a course may appear in more than one row.

## 3. Configure and start the backend

Set the environment variables before starting Spring Boot. Do not put real credentials in source files.

**Windows PowerShell:**

```powershell
cd backend
$env:GOOGLE_CLIENT_ID="YOUR_GOOGLE_CLIENT_ID"
$env:GOOGLE_CLIENT_SECRET="YOUR_GOOGLE_CLIENT_SECRET"
$env:DB_USER="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:FRONTEND_URL="http://localhost:3000"
mvn spring-boot:run
```

**macOS / Linux:**

```bash
cd backend
export GOOGLE_CLIENT_ID="YOUR_GOOGLE_CLIENT_ID"
export GOOGLE_CLIENT_SECRET="YOUR_GOOGLE_CLIENT_SECRET"
export DB_USER="root"
export DB_PASSWORD="YOUR_MYSQL_PASSWORD"
export FRONTEND_URL="http://localhost:3000"
mvn spring-boot:run
```

The backend runs at `http://localhost:8080`.

## 4. Install and start the frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:3000` in your browser. The frontend uses `http://localhost:8080` as the backend by default. To change it, copy `frontend/.env.example` to `frontend/.env` and set `VITE_API_URL`; set the matching `FRONTEND_URL` environment variable for the backend CORS and login redirect configuration.

## 5. Demonstration flow

1. Open `http://localhost:3000` and choose **Continue with Google**.
2. Sign in using the registered faculty Google account.
3. The faculty timetable loads automatically.
4. Verify that the timetable shows **Day, Time, Course Code, Course Name, Specialization, and Room Number**.
5. Select any timetable row. The enrolled-student list appears with **Roll Number, Student Name, and E-mail**.
6. Select another course row to view that course's enrolled students. Use **Close** to dismiss the list.
7. Optionally sign in with the ADMIN account to select and inspect either faculty timetable.

## REST API

All API endpoints require an authenticated Google session, except the OAuth login routes.

| Method | Endpoint | Access / purpose |
|---|---|---|
| GET | `/api/me` | Return the signed-in user, role, and faculty ID (if applicable). |
| GET | `/api/faculty` | ADMIN: list faculty members. |
| GET | `/api/faculty/{facultyId}/timetable` | FACULTY: own timetable; ADMIN: selected faculty timetable. |
| GET | `/api/courses/{courseId}/students` | FACULTY: students in own course; ADMIN: students in any course. |
| POST | `/api/logout` | End the current session. |

The backend checks ownership before returning timetable entries or student details. A faculty member cannot use another faculty member's ID or course ID to read their data.

## Database tables

| Table | Purpose |
|---|---|
| `app_user` | Google e-mail and application role (`ADMIN` / `FACULTY`). |
| `faculty` | Faculty profile linked one-to-one with an application user. |
| `specialization` | Course specialization names. |
| `course` | Course details, specialization, and assigned faculty. |
| `room` | Room numbers. |
| `timetable_slot` | Day, start/end time, course, and room for each class session. |
| `student` | Student identity and contact details. |
| `enrollment` | Many-to-many mapping between students and courses. |

## Troubleshooting

- **Google redirect URI error:** ensure the redirect URI is exactly `http://localhost:8080/login/oauth2/code/google` in Google Cloud Console.
- **Account not registered:** the Google e-mail used for login must match one of the e-mail values inserted into `app_user`.
- **No faculty profile:** confirm that the account has a matching row in `faculty` and the `faculty.user_id` points to its `app_user.user_id`.
- **No timetable rows:** check that the faculty has courses in `course` and that those courses have rows in `timetable_slot`.
- **No enrolled students:** check the `enrollment` rows for the selected `course_id`.
- **Cannot reach the server:** confirm that MySQL and the Spring Boot backend are running before starting the frontend.

## Project structure

```text
faculty-timetable/
├── database/
│   ├── create_timetable.sql
│   ├── alter_timetable.sql
│   └── insert_timetable.sql
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/example/timetable/
│       ├── config/       # Google OAuth and access configuration
│       ├── controller/   # REST endpoints
│       ├── dto/          # API response records
│       ├── entity/       # JPA entities
│       ├── exception/    # API error handling
│       ├── repository/   # Database queries
│       └── service/      # Timetable and authorization logic
└── frontend/
    ├── package.json
    └── src/
        ├── components/   # Login, timetable, student list
        ├── api.js
        └── App.jsx
```

import { useEffect, useRef, useState } from "react";
import { getMe, getAllFaculty, getTimetable, getStudents, logout } from "./api.js";
import Login from "./components/Login.jsx";
import TimetableTable from "./components/TimetableTable.jsx";
import StudentList from "./components/StudentList.jsx";

export default function App() {
  const [user, setUser] = useState(null);
  const [checking, setChecking] = useState(true);
  const [pageError, setPageError] = useState("");

  const [facultyList, setFacultyList] = useState([]);
  const [selectedFacultyId, setSelectedFacultyId] = useState("");
  const [timetable, setTimetable] = useState([]);
  const [timetableLoading, setTimetableLoading] = useState(false);
  const [timetableError, setTimetableError] = useState("");

  const [selectedCourse, setSelectedCourse] = useState(null);
  const [students, setStudents] = useState([]);
  const [studentsLoading, setStudentsLoading] = useState(false);
  const [studentsError, setStudentsError] = useState("");

  // Ignore stale responses when a user changes faculty/course before a request finishes.
  const timetableRequestId = useRef(0);
  const studentsRequestId = useRef(0);
  const loginError = new URLSearchParams(window.location.search).get("error");

  useEffect(() => {
    let active = true;
    getMe()
      .then((currentUser) => {
        if (active) setUser(currentUser);
      })
      .catch((error) => {
        if (active && error.status !== 401) setPageError(error.message);
      })
      .finally(() => {
        if (active) setChecking(false);
      });
    return () => { active = false; };
  }, []);

  useEffect(() => {
    if (!user) return;
    if (user.role === "ADMIN") {
      getAllFaculty()
        .then(setFacultyList)
        .catch((error) => setPageError(error.message));
    } else if (user.role === "FACULTY" && user.facultyId) {
      loadTimetable(user.facultyId);
    } else {
      setTimetableError("No faculty profile is linked to your account. Please contact the administrator.");
    }
    // loadTimetable is intentionally stable for this initial user load.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user]);

  function clearCourseSelection() {
    studentsRequestId.current += 1;
    setSelectedCourse(null);
    setStudents([]);
    setStudentsError("");
    setStudentsLoading(false);
  }

  function loadTimetable(facultyId) {
    const requestId = ++timetableRequestId.current;
    clearCourseSelection();
    setTimetable([]);
    setTimetableError("");
    setTimetableLoading(true);

    getTimetable(facultyId)
      .then((entries) => {
        if (requestId === timetableRequestId.current) setTimetable(entries);
      })
      .catch((error) => {
        if (requestId === timetableRequestId.current) setTimetableError(error.message);
      })
      .finally(() => {
        if (requestId === timetableRequestId.current) setTimetableLoading(false);
      });
  }

  function handleFacultyChange(event) {
    const facultyId = event.target.value;
    setSelectedFacultyId(facultyId);
    if (facultyId) {
      loadTimetable(facultyId);
    } else {
      timetableRequestId.current += 1;
      setTimetable([]);
      setTimetableError("");
      setTimetableLoading(false);
      clearCourseSelection();
    }
  }

  function handleSelectCourse(entry) {
    const requestId = ++studentsRequestId.current;
    setSelectedCourse(entry);
    setStudents([]);
    setStudentsError("");
    setStudentsLoading(true);

    getStudents(entry.courseId)
      .then((courseStudents) => {
        if (requestId === studentsRequestId.current) setStudents(courseStudents);
      })
      .catch((error) => {
        if (requestId === studentsRequestId.current) setStudentsError(error.message);
      })
      .finally(() => {
        if (requestId === studentsRequestId.current) setStudentsLoading(false);
      });
  }

  async function handleLogout() {
    try {
      await logout();
    } catch {
      // Navigate away even if the server session has already expired.
    }
    window.location.replace("/");
  }

  if (checking) return <p className="center">Checking login...</p>;
  if (!user) {
    return (
      <>
        {pageError && <div className="error center">{pageError}</div>}
        <Login errorCode={loginError} />
      </>
    );
  }

  const selectedFaculty = facultyList.find((faculty) => String(faculty.facultyId) === selectedFacultyId);

  return (
    <div className="container">
      <header className="app-header">
        <div>
          <h1>Faculty Timetable</h1>
          <p className="signed-in">Signed in as {user.name || user.email} ({user.role})</p>
        </div>
        <button className="btn btn-secondary" onClick={handleLogout}>Logout</button>
      </header>

      {pageError && <div className="error" role="alert">{pageError}</div>}

      {user.role === "ADMIN" && (
        <section className="card faculty-picker">
          <label htmlFor="faculty-select">Select faculty</label>
          <select id="faculty-select" value={selectedFacultyId} onChange={handleFacultyChange}>
            <option value="">-- Select a faculty member --</option>
            {facultyList.map((faculty) => (
              <option key={faculty.facultyId} value={faculty.facultyId}>{faculty.name}</option>
            ))}
          </select>
        </section>
      )}

      {(user.role === "FACULTY" || selectedFacultyId) && (
        <section className="card">
          <div className="section-heading">
            <div>
              <h2>{selectedFaculty ? `${selectedFaculty.name}'s Timetable` : "My Timetable"}</h2>
              <p className="hint">Select any course row to view all students enrolled in that course.</p>
            </div>
            {!timetableLoading && !timetableError && timetable.length > 0 && (
              <span className="count-label">{timetable.length} scheduled sessions</span>
            )}
          </div>
          {timetableLoading && <p>Loading timetable...</p>}
          {timetableError && <div className="error" role="alert">{timetableError}</div>}
          {!timetableLoading && !timetableError && (
            <TimetableTable
              entries={timetable}
              selectedCourseId={selectedCourse?.courseId}
              onSelectCourse={handleSelectCourse}
            />
          )}
        </section>
      )}

      {selectedCourse && (
        <StudentList
          course={selectedCourse}
          students={students}
          loading={studentsLoading}
          error={studentsError}
          onClose={clearCourseSelection}
        />
      )}
    </div>
  );
}

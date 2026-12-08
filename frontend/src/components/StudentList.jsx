export default function StudentList({ course, students, loading, error, onClose }) {
  return (
    <section className="card student-card">
      <div className="section-heading">
        <div>
          <h2>Enrolled Students</h2>
          <p className="hint">{course.courseCode} - {course.courseName}</p>
        </div>
        <button className="btn btn-secondary" onClick={onClose}>Close</button>
      </div>

      {loading && <p>Loading enrolled students...</p>}
      {error && <div className="error" role="alert">{error}</div>}
      {!loading && !error && students.length === 0 && <p>No students are enrolled in this course.</p>}
      {!loading && !error && students.length > 0 && (
        <>
          <p className="count-label">{students.length} students</p>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Roll Number</th><th>Student Name</th><th>E-mail</th></tr>
              </thead>
              <tbody>
                {students.map((student) => (
                  <tr key={student.studentId}>
                    <td>{student.rollNumber}</td>
                    <td>{student.name}</td>
                    <td>{student.email}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </section>
  );
}

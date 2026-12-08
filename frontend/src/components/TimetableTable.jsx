const DAY_NAMES = {
  MONDAY: "Monday",
  TUESDAY: "Tuesday",
  WEDNESDAY: "Wednesday",
  THURSDAY: "Thursday",
  FRIDAY: "Friday",
  SATURDAY: "Saturday",
  SUNDAY: "Sunday",
};

export default function TimetableTable({ entries, selectedCourseId, onSelectCourse }) {
  if (entries.length === 0) {
    return <p className="empty-state">No courses are scheduled for this faculty.</p>;
  }

  return (
    <div className="table-wrap">
      <table className="timetable-table">
        <thead>
          <tr>
            <th>Day</th>
            <th>Time</th>
            <th>Course Code</th>
            <th>Course Name</th>
            <th>Specialization</th>
            <th>Room Number</th>
          </tr>
        </thead>
        <tbody>
          {entries.map((entry) => {
            const selected = entry.courseId === selectedCourseId;
            return (
              <tr
                key={entry.slotId}
                className={selected ? "selected" : "clickable"}
                onClick={() => onSelectCourse(entry)}
                onKeyDown={(event) => {
                  if (event.key === "Enter" || event.key === " ") {
                    event.preventDefault();
                    onSelectCourse(entry);
                  }
                }}
                tabIndex={0}
                role="button"
                aria-pressed={selected}
                aria-label={`Show students enrolled in ${entry.courseCode} ${entry.courseName}`}
              >
                <td>{DAY_NAMES[entry.day] || entry.day}</td>
                <td>{entry.startTime.slice(0, 5)} - {entry.endTime.slice(0, 5)}</td>
                <td className="course-code">{entry.courseCode}</td>
                <td>{entry.courseName}</td>
                <td>{entry.specialization}</td>
                <td>{entry.roomNumber}</td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

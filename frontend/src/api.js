// Keep all backend requests in one place so the API URL can be changed per environment.
export const BASE_URL = (import.meta.env.VITE_API_URL || "http://localhost:8080").replace(/\/$/, "");

class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      credentials: "include",
      ...options,
    });
  } catch {
    throw new ApiError(0, "Cannot reach the server. Please check that the backend is running.");
  }

  if (!response.ok) {
    let message = "Something went wrong. Please try again.";
    try {
      const body = await response.json();
      if (body?.message) message = body.message;
    } catch {
      // Some authentication and proxy errors are returned without a JSON body.
    }
    if (response.status === 401) message = "You are not logged in. Please sign in again.";
    throw new ApiError(response.status, message);
  }

  // Logout and other no-content endpoints have no JSON body to parse.
  if (response.status === 204 || response.status === 205) return null;
  const responseText = await response.text();
  return responseText.trim() ? JSON.parse(responseText) : null;
}

export const googleLoginUrl = `${BASE_URL}/oauth2/authorization/google`;
export const getMe = () => request("/api/me");
export const getAllFaculty = () => request("/api/faculty");
export const getTimetable = (facultyId) => request(`/api/faculty/${facultyId}/timetable`);
export const getStudents = (courseId) => request(`/api/courses/${courseId}/students`);
export const logout = () => request("/api/logout", { method: "POST" });

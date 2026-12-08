import { googleLoginUrl } from "../api.js";

const ERRORS = {
  not_registered: "Your Google account is not registered in the system. Please contact the administrator.",
  email_not_verified: "Please sign in with a Google account that has a verified e-mail address.",
  login_failed: "Google login failed. Please try again.",
};

export default function Login({ errorCode }) {
  return (
    <main className="card login">
      <div className="login-mark" aria-hidden="true">FT</div>
      <h1>Faculty Timetable</h1>
      <p>Sign in with your registered Google account to view your teaching schedule.</p>
      {errorCode && <div className="error" role="alert">{ERRORS[errorCode] || ERRORS.login_failed}</div>}
      <a className="btn login-button" href={googleLoginUrl}>Continue with Google</a>
      <p className="login-note">Only accounts registered by the administrator can access this system.</p>
    </main>
  );
}

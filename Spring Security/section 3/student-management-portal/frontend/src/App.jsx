import { useEffect, useState } from "react";
import { api, loadCsrf } from "./api";

export default function App() {
  const [user, setUser] = useState(null);
  const [mode, setMode] = useState("login");
  const [creds, setCreds] = useState({ username: "", password: "" });
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState({ name: "", email: "", course: "" });
  const [message, setMessage] = useState("");

  // On page load: get the CSRF token, then check if the session is already logged in
  useEffect(() => {
    loadCsrf()
      .then(() => api.me())
      .then((data) => setUser(data.username))
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (user) loadStudents();
  }, [user]);

  const loadStudents = () =>
    api.listStudents().then(setStudents).catch((e) => setMessage(e.message));

  async function submitAuth(e) {
    e.preventDefault();
    setMessage("");
    try {
      if (mode === "register") {
        await api.register(creds.username, creds.password);
        setMessage("Registered successfully. Please login.");
        setMode("login");
      } else {
        const data = await api.login(creds.username, creds.password);
        setUser(data.username);
      }
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function addStudent(e) {
    e.preventDefault();
    setMessage("");
    try {
      await api.addStudent(form);
      setForm({ name: "", email: "", course: "" });
      loadStudents();
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function removeStudent(id) {
    try {
      await api.deleteStudent(id);
      loadStudents();
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function logout() {
    await api.logout();
    setUser(null);
    setStudents([]);
  }

  const box = { maxWidth: 560, margin: "40px auto", fontFamily: "sans-serif" };

  if (!user) {
    return (
      <div style={box}>
        <h2>Student Management Portal</h2>
        <form onSubmit={submitAuth}>
          <input placeholder="Username" value={creds.username}
            onChange={(e) => setCreds({ ...creds, username: e.target.value })} /> {" "}
          <input type="password" placeholder="Password" value={creds.password}
            onChange={(e) => setCreds({ ...creds, password: e.target.value })} /> {" "}
          <button type="submit">{mode === "login" ? "Login" : "Register"}</button>
        </form>
        <p>
          <a href="#" onClick={(e) => { e.preventDefault(); setMode(mode === "login" ? "register" : "login"); }}>
            {mode === "login" ? "New user? Register" : "Have an account? Login"}
          </a>
        </p>
        <p style={{ color: "crimson" }}>{message}</p>
      </div>
    );
  }

  return (
    <div style={box}>
      <h2>Student Management Portal</h2>
      <p>Logged in as <b>{user}</b> <button onClick={logout}>Logout</button></p>

      <form onSubmit={addStudent}>
        <input placeholder="Name" value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })} /> {" "}
        <input placeholder="Email" value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })} /> {" "}
        <input placeholder="Course" value={form.course}
          onChange={(e) => setForm({ ...form, course: e.target.value })} /> {" "}
        <button type="submit">Add Student</button>
      </form>
      <p style={{ color: "crimson" }}>{message}</p>

      <table border="1" cellPadding="6" style={{ borderCollapse: "collapse", width: "100%" }}>
        <thead>
          <tr><th>ID</th><th>Name</th><th>Email</th><th>Course</th><th></th></tr>
        </thead>
        <tbody>
          {students.map((s) => (
            <tr key={s.id}>
              <td>{s.id}</td><td>{s.name}</td><td>{s.email}</td><td>{s.course}</td>
              <td><button onClick={() => removeStudent(s.id)}>Delete</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

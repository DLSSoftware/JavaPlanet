// Backend address (a different origin from the React app, so CORS applies)
const BASE = "http://localhost:8080";

let csrf = { headerName: "X-XSRF-TOKEN", token: "" };

// Get the CSRF token from the backend (this also sets the XSRF-TOKEN cookie)
export async function loadCsrf() {
  const res = await fetch(`${BASE}/api/auth/csrf`, { credentials: "include" });
  csrf = await res.json();
}

async function request(path, options = {}) {
  const headers = { ...(options.headers || {}) };

  // Every state-changing request must carry the CSRF token header
  if (options.method && options.method !== "GET") {
    headers[csrf.headerName] = csrf.token;
  }

  const res = await fetch(`${BASE}${path}`, {
    ...options,
    headers,
    credentials: "include", // send and receive the session cookie across origins
  });

  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = null;
  }

  if (!res.ok) {
    throw new Error((data && data.message) || `Request failed (${res.status})`);
  }
  return data;
}

const json = { "Content-Type": "application/json" };

export const api = {
  register: (username, password) =>
    request("/api/auth/register", {
      method: "POST",
      headers: json,
      body: JSON.stringify({ username, password }),
    }),

  // Spring's form login expects form-encoded username and password
  login: async (username, password) => {
    const data = await request("/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams({ username, password }),
    });
    await loadCsrf(); // the CSRF token changes after login, so fetch the new one
    return data;
  },

  logout: async () => {
    await request("/api/auth/logout", { method: "POST" });
    await loadCsrf();
  },

  me: () => request("/api/auth/me"),

  listStudents: () => request("/api/students"),

  addStudent: (student) =>
    request("/api/students", {
      method: "POST",
      headers: json,
      body: JSON.stringify(student),
    }),

  deleteStudent: (id) => request(`/api/students/${id}`, { method: "DELETE" }),
};

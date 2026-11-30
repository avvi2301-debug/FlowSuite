const API = window.FLOWSUITE_API_URL || "http://localhost:8080/api";

function token() {
  return localStorage.getItem("flowsuite_token");
}

function authHeaders() {
  return {
    "Content-Type": "application/json",
    Authorization: "Bearer " + token(),
  };
}

async function api(path, options = {}) {
  const response = await fetch(API + path, {
    ...options,
    headers: {
      ...authHeaders(),
      ...(options.headers || {}),
    },
  });

  const data = await response.json().catch(() => ({
    success: false,
    message: "Server unavailable",
  }));

  if (!response.ok) {
    throw new Error(data.message || "Request failed");
  }

  return data.data;
}

function esc(value) {
  return String(value ?? "").replace(
    /[&<>"']/g,
    (character) =>
      ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;",
      })[character],
  );
}

function requireAuth() {
  const publicPages = [
    "login.html",
    "register.html",
    "index.html",
    "about.html",
    "features.html",
    "pricing.html",
    "contact.html",
    "forgot-password.html",
    "reset-password.html",
  ];
  const page = location.pathname.split("/").pop();
  if (!token() && !publicPages.includes(page)) {
    location.href = "login.html";
  }
}

requireAuth();

async function loginSubmit(form) {
  const body = {
    email: form.email.value,
    password: form.password.value,
  };
  const response = await fetch(API + "/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  const data = await response.json();
  if (!response.ok) {
    throw new Error(data.message || "Login failed");
  }
  localStorage.setItem("flowsuite_token", data.data.token);
  localStorage.setItem("flowsuite_user", JSON.stringify(data.data));
  location.href = "dashboard.html";
}

async function registerSubmit(form) {
  const body = {
    fullName: form.fullName.value,
    email: form.email.value,
    password: form.password.value,
    organizationName: form.organizationName.value,
  };
  if (body.password !== form.confirmPassword.value) {
    throw new Error("Passwords do not match");
  }
  const response = await fetch(API + "/auth/register", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  const data = await response.json();
  if (!response.ok) {
    throw new Error(data.message || "Registration failed");
  }
  localStorage.setItem("flowsuite_token", data.data.token);
  localStorage.setItem("flowsuite_user", JSON.stringify(data.data));
  location.href = "dashboard.html";
}

function logout() {
  localStorage.removeItem("flowsuite_token");
  localStorage.removeItem("flowsuite_user");
  location.href = "login.html";
}

window.FlowSuite = {
  api,
  esc,
  logout,
  loginSubmit,
  registerSubmit,
  token,
};

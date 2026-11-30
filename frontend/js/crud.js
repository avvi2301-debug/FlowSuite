function shell(title, body, active) {
  const user = JSON.parse(localStorage.getItem("flowsuite_user") || "{}");
  const initials = (user.fullName || "U").charAt(0).toUpperCase();

  return `
    <div class="app-shell">
      <aside class="sidebar" id="sidebar">
        <a class="brand" href="dashboard.html">
          <span class="brand-mark" style="background:#fff;color:var(--navy)">F</span>
          FlowSuite
        </a>
        <nav class="side-nav">
          <a class="side-link ${active === "dashboard" ? "active" : ""}" href="dashboard.html">▦ Dashboard</a>
          <a class="side-link ${active === "employees" ? "active" : ""}" href="employees.html">♙ Employees</a>
          <a class="side-link ${active === "projects" ? "active" : ""}" href="projects.html">▣ Projects</a>
          <a class="side-link ${active === "tasks" ? "active" : ""}" href="tasks.html">✓ Tasks</a>
          <a class="side-link ${active === "customers" ? "active" : ""}" href="customers.html">♚ Customers</a>
          <a class="side-link ${active === "billing" ? "active" : ""}" href="billing.html">$ Subscription</a>
          <a class="side-link ${active === "settings" ? "active" : ""}" href="settings.html">⚙ Settings</a>
          <button class="side-link" type="button" onclick="FlowSuite.logout()">↪ Logout</button>
        </nav>
      </aside>
      <main class="main">
        <header class="topbar">
          <button class="btn btn-outline mobile-menu" type="button" onclick="document.getElementById('sidebar').classList.toggle('open')">☰</button>
          <strong>${FlowSuite.esc(user.organizationName || "Workspace")}</strong>
          <div class="topbar-user">
            <div class="avatar">${FlowSuite.esc(initials)}</div>
            <div><strong>${FlowSuite.esc(user.fullName || "User")}</strong></div>
          </div>
        </header>
        <section class="content">
          <div class="page-head"><h1>${FlowSuite.esc(title)}</h1></div>
          ${body}
        </section>
      </main>
    </div>
  `;
}
async function loadTable(endpoint, columns, render) {
  const rows = await FlowSuite.api(endpoint);
  return `<div class="toolbar"><input class="search field" id="search" placeholder="Search"><button class="btn btn-primary" id="addBtn">Add new</button></div><div class="card"><div class="table-wrap"><table class="table"><thead><tr>${columns.map((c) => `<th>${c.label}</th>`).join("")}<th>Actions</th></tr></thead><tbody id="rows">${rows.map((r) => render(r)).join("")}</tbody></table></div></div>`;
}
function confirmDelete(label) {
  return confirm("Delete this " + label + "?");
}

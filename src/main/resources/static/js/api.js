// Shared helper for calling the backend. Use it in every page:
//   const workshops = await api("/api/workshops");
//   await api("/api/bookings", "POST", { workshopId: 3 });
async function api(url, method = "GET", body = null) {
  const options = { method, headers: {}, credentials: "same-origin" };
  if (body !== null) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }
  const res = await fetch(url, options);
  if (res.status === 401) { window.location.href = "/login.html"; return; }
  if (!res.ok) {
    let msg = "Something went wrong";
    try { const err = await res.json(); msg = err.error || msg; } catch (e) {}
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  const type = res.headers.get("Content-Type") || "";
  return type.includes("application/json") ? res.json() : res.text();
}

// Login uses form fields (Spring Security). Returns {role: "STUDENT" | "COORDINATOR"}
async function login(email, password) {
  const res = await fetch("/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({ email, password })
  });
  if (!res.ok) throw new Error("Invalid email or password");
  return res.json();
}

async function logout() {
  await fetch("/api/auth/logout", { method: "POST" });
  window.location.href = "/login.html";
}

// Show a Bootstrap alert inside <div id="alert" class="alert alert-box"></div>
function showAlert(message, type = "danger") {
  const box = document.getElementById("alert");
  if (!box) return alert(message);
  box.className = "alert alert-" + type;
  box.textContent = message;
  box.style.display = "block";
}

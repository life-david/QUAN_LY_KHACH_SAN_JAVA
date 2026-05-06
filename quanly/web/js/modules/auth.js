import { getLandingPage, setCurrentUser } from "../session.js";
import { resolveApiUrl } from "../api.js";

async function postJson(url, payload) {
  const res = await fetch(resolveApiUrl(url), {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });

  let data = null;
  try {
    data = await res.json();
  } catch {
    data = null;
  }

  if (!res.ok) {
    const message = data?.error || `HTTP ${res.status}`;
    throw new Error(message);
  }
  return data;
}

export function renderAuth(container) {
  container.innerHTML = `
    <div class="panel-head">
      <h3>Dang nhap</h3>
      <span class="badge">Auth Module</span>
    </div>
    <p id="authMsg" class="message"></p>
    <div class="login-grid">
      <form id="adminLoginForm" class="panel-card login-card">
        <div class="role-head">
          <h3>Admin</h3>
          <span class="role-tag">Quan tri</span>
        </div>
        <p class="role-note">Dang nhap bang tai khoan quan tri de vao trang dieu khien.</p>
        <div class="form-grid">
          <div class="full">
            <label for="adminLoginUsername">Ten dang nhap</label>
            <input id="adminLoginUsername" autocomplete="username" required />
          </div>
          <div class="full">
            <label for="adminLoginPassword">Mat khau</label>
            <input id="adminLoginPassword" type="password" autocomplete="current-password" required />
          </div>
        </div>
        <div class="button-row"><button type="submit">Dang nhap admin</button></div>
      </form>

      <form id="customerLoginForm" class="panel-card login-card">
        <div class="role-head">
          <h3>Khach hang</h3>
          <span class="role-tag alt">Khach</span>
        </div>
        <p class="role-note">Dang nhap bang tai khoan khach de dat phong , dich vu.</p>
        <div class="form-grid">
          <div class="full">
            <label for="customerLoginUsername">Ten dang nhap</label>
            <input id="customerLoginUsername" autocomplete="username" required />
          </div>
          <div class="full">
            <label for="customerLoginPassword">Mat khau</label>
            <input id="customerLoginPassword" type="password" autocomplete="current-password" required />
          </div>
        </div>
        <div class="button-row"><button type="submit">Dang nhap khach</button></div>
      </form>
    </div>
  `;

  const msg = container.querySelector("#authMsg");

  const handleLogin = async (event) => {
    event.preventDefault();
    const form = event.currentTarget;
    const username = form.querySelector("input[type='text'], input[autocomplete='username']").value.trim();
    const password = form.querySelector("input[type='password']").value;

    try {
      const data = await postJson("/api/auth/login", { username, password });
      const user = data?.user;
      if (!user) {
        throw new Error("Khong nhan duoc thong tin user");
      }

      setCurrentUser(user);
      const nextPage = getLandingPage(user);
      msg.textContent = `Xin chao ${user.fullName || user.username}. Dang nhap thanh cong, dang chuyen trang...`;
      msg.className = "message success";
      window.setTimeout(() => {
        window.location.href = nextPage;
      }, 500);
    } catch (error) {
      msg.textContent = `Dang nhap that bai: ${error.message}`;
      msg.className = "message error";
    }
  };

  container.querySelector("#adminLoginForm").addEventListener("submit", handleLogin);
  container.querySelector("#customerLoginForm").addEventListener("submit", handleLogin);
}

import { clearCurrentUser, getCurrentUser, getLandingPage, normalizeRole, setCurrentUser } from "../session.js";
import { resolveApiUrl } from "../api.js";

const APP_NAME = "HE THONG DAT PHONG KHACH SAN";

const ADMIN_MENU = [
  { id: 1, title: "Quan ly nhan vien (CRUD)", href: "staff.html" },
  { id: 2, title: "Quan ly loai phong (CRUD)", note: "Web module dang cap nhat" },
  { id: 3, title: "Quan ly dich vu (CRUD)", href: "services.html" },
  { id: 4, title: "Xem tat ca dat phong/dich vu", href: "admin-all.html" },
  { id: 5, title: "Xem tat ca hoa don", href: "invoices.html" },
  { id: 6, title: "Quan ly khach hang (RUD)", href: "customers.html" },
  { id: 7, title: "Xem tat ca danh gia (R)", href: "reviews.html" },
  { id: 8, title: "Thong ke doanh thu (R)", href: "revenue.html" }
];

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
    throw new Error(data?.error || `HTTP ${res.status}`);
  }
  return data;
}

function infoBanner(text, type = "") {
  if (!text) {
    return "";
  }
  return `<p class="console-msg ${type}">${text}</p>`;
}

function renderEntry(container, message = "") {
  container.innerHTML = `
    <section class="console-card">
      <h2>${APP_NAME}</h2>
      ${infoBanner(message)}
      <div class="menu-lines">
        <button type="button" class="menu-line" data-action="open-login">
          <span class="idx">1.</span>
          <span>Dang nhap</span>
        </button>
        <button type="button" class="menu-line" data-action="open-register">
          <span class="idx">2.</span>
          <span>Dang ky tai khoan</span>
        </button>
        <button type="button" class="menu-line danger" data-action="logout-exit">
          <span class="idx">0.</span>
          <span>Dang xuat</span>
        </button>
      </div>

      <form id="entryChoiceForm" class="choice-row">
        <label for="entryChoice">Xin moi ban nhap lua chon</label>
        <div class="choice-input-wrap">
          <input id="entryChoice" inputmode="numeric" pattern="[0-9]*" placeholder="1 / 2 / 0" required />
          <button type="submit">Xac nhan</button>
        </div>
      </form>
    </section>
  `;

  const gotoChoice = (choice) => {
    if (choice === "1") {
      renderLogin(container);
      return;
    }
    if (choice === "2") {
      renderRegister(container);
      return;
    }
    if (choice === "0") {
      clearCurrentUser();
      window.location.href = "index.html";
      return;
    }
    renderEntry(container, "Lua chon khong hop le.");
  };

  container.querySelectorAll("[data-action]").forEach((button) => {
    button.addEventListener("click", () => {
      const action = button.dataset.action;
      if (action === "open-login") {
        gotoChoice("1");
        return;
      }
      if (action === "open-register") {
        gotoChoice("2");
        return;
      }
      if (action === "logout-exit") {
        gotoChoice("0");
      }
    });
  });

  container.querySelector("#entryChoiceForm").addEventListener("submit", (event) => {
    event.preventDefault();
    const choice = container.querySelector("#entryChoice").value.trim();
    gotoChoice(choice);
  });
}

function renderLogin(container, message = "") {
  container.innerHTML = `
    <section class="console-card slim">
      <h2>DANG NHAP</h2>
      ${infoBanner(message)}

      <form id="loginForm" class="auth-form">
        <div>
          <label for="loginUsername">Ten dang nhap</label>
          <input id="loginUsername" autocomplete="username" required />
        </div>
        <div>
          <label for="loginPassword">Mat khau</label>
          <input id="loginPassword" type="password" autocomplete="current-password" required />
        </div>

        <div class="button-row">
          <button type="submit">Dang nhap</button>
          <button type="button" class="ghost" id="backEntry">Quay lai</button>
        </div>
      </form>
    </section>
  `;

  container.querySelector("#backEntry").addEventListener("click", () => renderEntry(container));

  container.querySelector("#loginForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const username = container.querySelector("#loginUsername").value.trim();
    const password = container.querySelector("#loginPassword").value;

    try {
      const data = await postJson("/api/auth/login", { username, password });
      const user = data?.user;
      if (!user) {
        throw new Error("Khong nhan duoc thong tin user");
      }

      if (normalizeRole(user.type) !== "admin") {
        setCurrentUser(user);
        const nextPage = getLandingPage(user);
        renderLogin(container, "Dang nhap thanh cong. Dang chuyen sang khu vuc khach hang...");
        window.setTimeout(() => {
          window.location.href = nextPage;
        }, 300);
        return;
      }

      setCurrentUser(user);
      renderAdminMenu(container, user, `Dang nhap thanh cong! Xin chao ${user.fullName || user.username}`);
    } catch (error) {
      renderLogin(container, `Dang nhap that bai: ${error.message}`);
    }
  });
}

function renderRegister(container, message = "") {
  container.innerHTML = `
    <section class="console-card">
      <h2>DANG KY TAI KHOAN KHACH HANG</h2>
      ${infoBanner(message)}

      <form id="registerForm" class="auth-form auth-grid">
        <div>
          <label for="regUsername">Ten dang nhap</label>
          <input id="regUsername" required />
        </div>
        <div>
          <label for="regPassword">Mat khau</label>
          <input id="regPassword" type="password" required />
        </div>
        <div>
          <label for="regFullName">Ho va ten</label>
          <input id="regFullName" required />
        </div>
        <div>
          <label for="regEmail">Email</label>
          <input id="regEmail" type="email" required />
        </div>
        <div>
          <label for="regPhone">So dien thoai</label>
          <input id="regPhone" required />
        </div>
        <div>
          <label for="regAddress">Dia chi</label>
          <input id="regAddress" required />
        </div>

        <div class="button-row full-row">
          <button type="submit">Tao tai khoan</button>
          <button type="button" class="ghost" id="backEntry">Quay lai</button>
        </div>
      </form>
    </section>
  `;

  container.querySelector("#backEntry").addEventListener("click", () => renderEntry(container));

  container.querySelector("#registerForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const payload = {
      username: container.querySelector("#regUsername").value.trim(),
      password: container.querySelector("#regPassword").value,
      fullName: container.querySelector("#regFullName").value.trim(),
      email: container.querySelector("#regEmail").value.trim(),
      phone: container.querySelector("#regPhone").value.trim(),
      address: container.querySelector("#regAddress").value.trim()
    };

    try {
      await postJson("/api/auth/register", payload);
      renderRegister(container, "Dang ky thanh cong! Ban co the dang nhap ngay.");
    } catch (error) {
      renderRegister(container, `Dang ky that bai: ${error.message}`);
    }
  });
}

function getMenuTarget(choice) {
  const item = ADMIN_MENU.find((menuItem) => String(menuItem.id) === String(choice));
  if (!item) {
    return null;
  }
  return item;
}

function renderAdminMenu(container, user, message = "") {
  const menuHtml = ADMIN_MENU.map((item) => {
    const disabled = !item.href;
    return `
      <button type="button" class="menu-line${disabled ? " muted" : ""}" data-choice="${item.id}">
        <span class="idx">${item.id}.</span>
        <span>${item.title}</span>
        <small>${item.note || "Mo man hinh"}</small>
      </button>
    `;
  }).join("");

  container.innerHTML = `
    <section class="console-card">
      <h2>MENU QUAN TRI</h2>
      <p class="whoami">Xin chao <strong>${user.fullName || user.username}</strong></p>
      ${infoBanner(message, "success")}

      <div class="menu-lines">
        ${menuHtml}
        <button type="button" class="menu-line danger" data-choice="0">
          <span class="idx">0.</span>
          <span>Dang xuat</span>
          <small>Thoat khoi menu quan tri</small>
        </button>
      </div>

      <form id="adminChoiceForm" class="choice-row">
        <label for="adminChoice">Nhap lua chon</label>
        <div class="choice-input-wrap">
          <input id="adminChoice" inputmode="numeric" pattern="[0-9]*" placeholder="1-8 / 0" required />
          <button type="submit">Di den chuc nang</button>
        </div>
      </form>
    </section>
  `;

  const goChoice = (choice) => {
    if (choice === "0") {
      clearCurrentUser();
      renderEntry(container, "Da dang xuat khoi he thong.");
      return;
    }

    const item = getMenuTarget(choice);
    if (!item) {
      renderAdminMenu(container, user, "Lua chon khong hop le.");
      return;
    }

    if (!item.href) {
      renderAdminMenu(container, user, item.note || "Chuc nang dang duoc cap nhat.");
      return;
    }

    window.location.href = item.href;
  };

  container.querySelectorAll("[data-choice]").forEach((button) => {
    button.addEventListener("click", () => {
      goChoice(button.dataset.choice);
    });
  });

  container.querySelector("#adminChoiceForm").addEventListener("submit", (event) => {
    event.preventDefault();
    const choice = container.querySelector("#adminChoice").value.trim();
    goChoice(choice);
  });
}

export function renderAdminConsole(container) {
  const currentUser = getCurrentUser();
  const role = normalizeRole(currentUser?.type);

  if (role === "admin") {
    renderAdminMenu(container, currentUser);
    return;
  }

  if (currentUser && role !== "admin") {
    renderEntry(container, "Tai khoan hien tai khong co quyen quan tri. Vui long dang nhap admin.");
    return;
  }

  renderEntry(container);
}

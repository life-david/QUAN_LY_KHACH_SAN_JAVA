import { getCurrentUser, getLandingPage, getVisibleNavKeys, isRoleAllowed } from "../session.js";

function formatGreeting(user) {
  const name = String(user?.fullName || user?.username || "khach").trim();
  if (String(user?.type || "").trim().toLowerCase() === "customer") {
    return `Xin chao quy khach, ${name}`;
  }

  return `Xin chao, ${name}`;
}

export function mountModulePage(config) {
  const { title, description, navKey, render, allowedRoles = [] } = config;

  const pageTitle = document.getElementById("pageTitle");
  const pageDesc = document.getElementById("pageDesc");
  const appRoot = document.getElementById("appRoot");
  const user = getCurrentUser();
  const navList = document.querySelector(".nav-list");

  if (!pageTitle || !pageDesc || !appRoot) {
    return;
  }

  if (!user) {
    window.location.href = "index.html";
    return;
  }

  if (!isRoleAllowed(user.type, allowedRoles)) {
    window.location.href = getLandingPage(user);
    return;
  }

  pageTitle.textContent = title;
  pageDesc.textContent = description;
  const pageGreeting = document.getElementById("pageGreeting");
  if (pageGreeting) {
    pageGreeting.textContent = formatGreeting(user);
  }
  appRoot.innerHTML = "";
  render(appRoot);

  const visibleNavKeys = getVisibleNavKeys(user.type);

  document.querySelectorAll("[data-nav]").forEach((item) => {
    item.hidden = !visibleNavKeys.includes(item.dataset.nav);
    item.classList.toggle("active", item.dataset.nav === navKey);
  });

  if (navList && !navList.querySelector("[data-action='logout']")) {
    const logoutLink = document.createElement("a");
    logoutLink.href = "#";
    logoutLink.dataset.action = "logout";
    logoutLink.textContent = "Dang xuat";
    logoutLink.addEventListener("click", (event) => {
      event.preventDefault();
      window.sessionStorage.removeItem("hung.currentUser");
      window.location.href = "index.html";
    });
    navList.appendChild(logoutLink);
  }
}

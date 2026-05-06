const STORAGE_KEY = "hung.currentUser";

export function normalizeRole(role) {
  const raw = String(role || "").trim().toLowerCase();
  if (raw === "admin") {
    return "admin";
  }
  if (raw === "customer" || raw === "khach" || raw === "user") {
    return "customer";
  }
  return raw;
}

export function getCurrentUser() {
  if (typeof window === "undefined") {
    return null;
  }

  const raw = window.sessionStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return null;
  }

  try {
    return JSON.parse(raw);
  } catch {
    window.sessionStorage.removeItem(STORAGE_KEY);
    return null;
  }
}

export function setCurrentUser(user) {
  if (typeof window === "undefined") {
    return;
  }

  if (!user) {
    window.sessionStorage.removeItem(STORAGE_KEY);
    return;
  }

  window.sessionStorage.setItem(STORAGE_KEY, JSON.stringify(user));
}

export function clearCurrentUser() {
  setCurrentUser(null);
}

export function getLandingPage(user) {
  if (!user) {
    return "index.html";
  }

  return normalizeRole(user.type) === "admin" ? "admin.html" : "bookings.html";
}

export function isRoleAllowed(role, allowedRoles = []) {
  if (!allowedRoles.length) {
    return true;
  }

  return allowedRoles.map(normalizeRole).includes(normalizeRole(role));
}

export function getVisibleNavKeys(role) {
  const normalizedRole = normalizeRole(role);

  if (normalizedRole === "admin") {
    return ["admin", "staff", "customers", "bookings", "services", "invoices", "reviews", "revenue"];
  }

  if (normalizedRole === "customer") {
    return ["bookings", "services", "invoices", "reviews"];
  }

  return [];
}
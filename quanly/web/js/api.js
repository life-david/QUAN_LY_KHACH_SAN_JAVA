const DEFAULT_LOCAL_API_PORT = "4567";

export function resolveApiUrl(url) {
  if (typeof window === "undefined") {
    return url;
  }

  if (typeof url !== "string" || !url.startsWith("/api/")) {
    return url;
  }

  if (/^https?:\/\//i.test(url)) {
    return url;
  }

  const explicitBase =
    window.__HUNG_API_BASE__ ||
    window.localStorage?.getItem("hung.apiBase") ||
    "";

  if (explicitBase) {
    return `${String(explicitBase).replace(/\/$/, "")}${url}`;
  }

  const { protocol, hostname, port } = window.location;
  const isLocalHost = hostname === "localhost" || hostname === "127.0.0.1";

  // If UI is opened from another local server (e.g. Live Server), force API to Java WebServer port.
  if (isLocalHost && port && port !== DEFAULT_LOCAL_API_PORT) {
    return `${protocol}//${hostname}:${DEFAULT_LOCAL_API_PORT}${url}`;
  }

  return url;
}

export async function fetchJson(url, options = {}) {
  const response = await fetch(resolveApiUrl(url), options);
  if (!response.ok) {
    const text = await response.text();
    throw new Error(`${response.status} ${text}`);
  }

  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get("content-type") || "";
  if (contentType.includes("application/json")) {
    return response.json();
  }

  return response.text();
}

export function sanitize(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

export function cardStat(label, value) {
  return `<div class="stat"><p>${sanitize(label)}</p><strong>${sanitize(value)}</strong></div>`;
}

export function formatCurrency(value) {
  const amount = Number(value || 0);
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
    maximumFractionDigits: 0
  }).format(amount);
}

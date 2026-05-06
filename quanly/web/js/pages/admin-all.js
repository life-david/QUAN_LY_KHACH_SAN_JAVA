import { fetchJson, formatCurrency, sanitize } from "../api.js";
import { getCurrentUser, normalizeRole } from "../session.js";

const root = document.getElementById("appRoot");

function renderBookings(bookings) {
  if (!Array.isArray(bookings) || bookings.length === 0) {
    return '<p>Khong co dat phong.</p>';
  }
  return `
    <table>
      <thead><tr><th>ID</th><th>User ID</th><th>RoomType</th><th>CheckIn</th><th>CheckOut</th></tr></thead>
      <tbody>${bookings.map(b => `
        <tr>
          <td>${sanitize(b.id)}</td>
          <td>${sanitize(b.userId)}</td>
          <td>${sanitize(b.roomtypeId)}</td>
          <td>${sanitize(b.checkInDate)}</td>
          <td>${sanitize(b.checkOutDate)}</td>
        </tr>
      `).join('')}</tbody>
    </table>
  `;
}

function renderBookedServices(services) {
  if (!Array.isArray(services) || services.length === 0) {
    return '<p>Khong co dich vu da dat.</p>';
  }
  return `
    <table>
      <thead><tr><th>ID</th><th>User ID</th><th>Service</th><th>Qty</th><th>Price</th></tr></thead>
      <tbody>${services.map(s => `
        <tr>
          <td>${sanitize(s.bookingServiceId)}</td>
          <td>${sanitize(s.userId || '-')}</td>
          <td>${sanitize(s.serviceName)}</td>
          <td>${sanitize(s.quantity)}</td>
          <td>${sanitize(formatCurrency(Number(s.price || s.gia || 0)))}</td>
        </tr>
      `).join('')}</tbody>
    </table>
  `;
}

async function load() {
  try {
    const bookings = await fetchJson('/api/bookings');
    const services = await fetchJson('/api/booking-services');
    root.innerHTML = `
      <section class="panel-card">
        <h3>Dat phong</h3>
        ${renderBookings(bookings)}
      </section>
      <section class="panel-card">
        <h3>Dich vu da dat</h3>
        ${renderBookedServices(services)}
      </section>
    `;
  } catch (err) {
    root.innerHTML = `<p class="message error">Tai du lieu that bai: ${sanitize(err.message)}</p>`;
  }
}

load();

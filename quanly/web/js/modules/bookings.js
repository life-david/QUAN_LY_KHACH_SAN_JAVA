import { fetchJson, formatCurrency, sanitize } from "../api.js";
import { getCurrentUser, normalizeRole } from "../session.js";

const API = "/api/bookings";
const ROOM_TYPES_API = "/api/room-types";

export function renderBookings(container) {
  const currentUser = getCurrentUser();
  const role = normalizeRole(currentUser?.type);
  const isAdmin = role === "admin";
  const customerId = role === "customer" ? currentUser.id : 0;

  container.innerHTML = `
    <div class="panel-head">
      <h3>Dat phong</h3>
      <span class="badge">Booking API</span>
    </div>
    <p id="bookingsMsg" class="message"></p>

    <form id="bookingsForm" class="panel-card">
      <div class="form-grid">
        <div>
          <label for="bookingUserId">User ID</label>
          <input id="bookingUserId" type="number" min="1" required ${isAdmin ? "" : `value="${customerId}" readonly`} />
        </div>
        <div>
          <label for="bookingRoomType">Room Type ID</label>
          <input id="bookingRoomType" type="number" min="1" required />
        </div>
        <div>
          <label for="bookingCheckIn">Check-in (YYYY-MM-DD)</label>
          <input id="bookingCheckIn" placeholder="2026-04-20" required />
        </div>
        <div>
          <label for="bookingCheckOut">Check-out (YYYY-MM-DD)</label>
          <input id="bookingCheckOut" placeholder="2026-04-22" required />
        </div>
      </div>
      <div class="button-row">
        <button type="submit">Tao booking</button>
        <button id="bookingsReload" type="button" class="ghost">Tai booking theo User ID</button>
      </div>
    </form>

    <section class="panel-card room-types-section">
      <div class="panel-head">
        <h3>Danh sach loai phong</h3>
        <button id="roomTypesReload" type="button" class="ghost">Tai danh sach phong</button>
      </div>
      <p class="muted">Khach hang co the xem thong tin phong va bam "Chon phong" de dien nhanh Room Type ID.</p>
      <div id="roomTypesList" class="room-types-grid"></div>
    </section>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>User ID</th>
            <th>Room Type ID</th>
            <th>Check-in</th>
            <th>Check-out</th>
            <th ${isAdmin ? "" : "hidden"}>Actions</th>
          </tr>
        </thead>
        <tbody id="bookingsBody"></tbody>
      </table>
    </div>
  `;

  const msg = container.querySelector("#bookingsMsg");
  const tbody = container.querySelector("#bookingsBody");
  const userIdInput = container.querySelector("#bookingUserId");
  const roomTypeInput = container.querySelector("#bookingRoomType");
  const roomTypesList = container.querySelector("#roomTypesList");
  let rows = [];
  let roomTypes = [];

  const setMsg = (text, type = "") => {
    msg.textContent = text;
    msg.className = "message";
    if (type) {
      msg.classList.add(type);
    }
  };

  const renderRows = () => {
    if (!rows.length) {
      tbody.innerHTML = '<tr><td class="empty" colspan="6">Khong co booking cho user nay.</td></tr>';
      return;
    }

    tbody.innerHTML = rows.map((r) => `
      <tr>
        <td>${sanitize(r.id)}</td>
        <td>${sanitize(r.userId)}</td>
        <td>${sanitize(r.roomtypeId)}</td>
        <td>${sanitize(r.checkInDate)}</td>
        <td>${sanitize(r.checkOutDate)}</td>
        <td>${isAdmin ? `<button class="action-btn" type="button" data-role="edit" data-id="${r.id}">Sua</button>
          <button class="action-btn warn" type="button" data-role="delete" data-id="${r.id}">Xoa</button>` : "-"}</td>
      </tr>
    `).join("");
  };

  const renderRoomTypes = () => {
    if (!roomTypes.length) {
      roomTypesList.innerHTML = '<p class="empty">Chua co du lieu loai phong.</p>';
      return;
    }

    roomTypesList.innerHTML = roomTypes
      .map((roomType) => `
        <article class="room-type-card">
          <h4>${sanitize(roomType.name)}</h4>
          <p><strong>ID:</strong> ${sanitize(roomType.id)}</p>
          <p><strong>Suc chua:</strong> ${sanitize(roomType.capacity)} nguoi</p>
          <p><strong>Gia/ngay:</strong> ${sanitize(formatCurrency(roomType.pricePerDay))}</p>
          <p>${sanitize(roomType.description || "Khong co mo ta")}</p>
          <div class="button-row">
            <button type="button" class="action-btn" data-role="pick-room" data-room-type-id="${roomType.id}">Chon phong</button>
          </div>
        </article>
      `)
      .join("");
  };

  const loadRoomTypes = async () => {
    try {
      roomTypes = await fetchJson(ROOM_TYPES_API);
      renderRoomTypes();
    } catch (error) {
      roomTypesList.innerHTML = `<p class="empty">Tai danh sach phong that bai: ${sanitize(error.message)}</p>`;
    }
  };

  const load = async () => {
    const userId = Number(isAdmin ? userIdInput.value || 0 : customerId || 0);
    if (userId <= 0) {
      setMsg("Nhap User ID de tai booking.", "error");
      return;
    }

    try {
      rows = await fetchJson(`${API}?userId=${userId}`);
      renderRows();
      setMsg("Da dong bo booking.", "success");
    } catch (error) {
      setMsg(`Tai booking that bai: ${error.message}`, "error");
    }
  };

  container.querySelector("#bookingsForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      userId: Number(isAdmin ? container.querySelector("#bookingUserId").value : customerId),
      roomtypeId: Number(container.querySelector("#bookingRoomType").value),
      checkInDate: container.querySelector("#bookingCheckIn").value.trim(),
      checkOutDate: container.querySelector("#bookingCheckOut").value.trim()
    };

    try {
      await fetchJson(API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      await load();
      setMsg("Tao booking thanh cong.", "success");
    } catch (error) {
      setMsg(`Tao booking that bai: ${error.message}`, "error");
    }
  });

  container.querySelector("#bookingsReload").addEventListener("click", load);
  container.querySelector("#roomTypesReload").addEventListener("click", loadRoomTypes);

  roomTypesList.addEventListener("click", (event) => {
    const target = event.target;
    if (target.dataset.role !== "pick-room") {
      return;
    }

    const roomTypeId = Number(target.dataset.roomTypeId || 0);
    if (roomTypeId <= 0) {
      return;
    }

    roomTypeInput.value = String(roomTypeId);
    setMsg(`Da chon Room Type ID = ${roomTypeId}.`, "success");
    roomTypeInput.focus();
  });

  if (isAdmin) {
    tbody.addEventListener("click", async (event) => {
      const target = event.target;
      const id = Number(target.dataset.id || 0);
      if (!id) {
        return;
      }

      if (target.dataset.role === "edit") {
        const row = rows.find((r) => Number(r.id) === id);
        if (!row) {
          return;
        }
        const checkInDate = window.prompt("Check-in moi", row.checkInDate || "");
        if (checkInDate == null) {
          return;
        }
        const checkOutDate = window.prompt("Check-out moi", row.checkOutDate || "");
        if (checkOutDate == null) {
          return;
        }

        try {
          await fetchJson(`${API}/${id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ checkInDate, checkOutDate })
          });
          await load();
          setMsg("Cap nhat booking thanh cong.", "success");
        } catch (error) {
          setMsg(`Cap nhat booking that bai: ${error.message}`, "error");
        }
        return;
      }

      if (target.dataset.role === "delete") {
        if (!window.confirm(`Xoa booking #${id}?`)) {
          return;
        }
        try {
          await fetchJson(`${API}/${id}`, { method: "DELETE" });
          await load();
          setMsg("Xoa booking thanh cong.", "success");
        } catch (error) {
          setMsg(`Xoa booking that bai: ${error.message}`, "error");
        }
      }
    });
  }

  load();
  loadRoomTypes();
}
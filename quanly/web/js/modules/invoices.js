import { fetchJson, formatCurrency, sanitize } from "../api.js";
import { getCurrentUser, normalizeRole } from "../session.js";

const API = "/api/invoices";

export function renderInvoices(container) {
  const currentUser = getCurrentUser();
  const role = normalizeRole(currentUser?.type);
  const isAdmin = role === "admin";
  const customerId = role === "customer" ? currentUser.id : 0;

  container.innerHTML = `
    <div class="panel-head">
      <h3>Hoa don</h3>
      <span class="badge">Invoices API</span>
    </div>
    <p id="invoicesMsg" class="message"></p>

    <form id="invoicesForm" class="panel-card" ${isAdmin ? "" : "hidden"}>
      <div class="form-grid">
        <div>
          <label for="invoiceUserId">User ID</label>
          <div class="input-with-action">
            <input id="invoiceUserId" type="number" min="1" required />
            <button id="invoiceFetchFromUser" type="button" class="ghost">Lấy từ User ID</button>
          </div>
        </div>
        <div><label for="invoiceBookingId">Booking ID</label><input id="invoiceBookingId" type="number" min="1" required /></div>
        <div><label for="invoiceRoom">Room total</label><input id="invoiceRoom" type="number" min="0" step="0.01" required /></div>
        <div><label for="invoiceService">Service total</label><input id="invoiceService" type="number" min="0" step="0.01" required /></div>
        <div><label for="invoiceTotal">Total</label><input id="invoiceTotal" type="number" min="0" step="0.01" required /></div>
        <div><label for="invoiceStatus">Status</label><input id="invoiceStatus" placeholder="paid/unpaid" value="unpaid" /></div>
      </div>
      <div class="button-row">
        <button type="submit">Tao hoa don</button>
        <button id="invoicesReload" type="button" class="ghost">Tai lai</button>
      </div>
    </form>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>User ID</th>
            <th>Booking ID</th>
            <th>Room</th>
            <th>Service</th>
            <th>Total</th>
            <th>Status</th>
            <th>Chi tiet</th>
            <th ${isAdmin ? "" : "hidden"}>Actions</th>
          </tr>
        </thead>
        <tbody id="invoicesBody"></tbody>
      </table>
    </div>

    <section id="invoiceDetail" class="invoice-detail" hidden>
      <h4>Chi tiet hoa don</h4>
      <div id="invoiceDetailBody" class="invoice-detail-grid"></div>
    </section>
  `;

  const msg = container.querySelector("#invoicesMsg");
  const tbody = container.querySelector("#invoicesBody");
  const detailPanel = container.querySelector("#invoiceDetail");
  const detailBody = container.querySelector("#invoiceDetailBody");
  let rows = [];

  const emptyColSpan = isAdmin ? 9 : 8;

  const setMsg = (text, type = "") => {
    msg.textContent = text;
    msg.className = "message";
    if (type) {
      msg.classList.add(type);
    }
  };

  const renderDetail = (invoice) => {
    if (!invoice) {
      detailPanel.hidden = true;
      detailBody.innerHTML = "";
      return;
    }

    const createdAt = invoice.createdAt || "-";
    const status = String(invoice.status || "").toLowerCase();
    const room = Number(invoice.totalRoomPrice || 0);
    const service = Number(invoice.totalServicePrice || 0);
    const total = Number(invoice.totalPrice || 0);

    detailBody.innerHTML = `
      <div class="detail-item"><strong>Ma hoa don</strong><span>#${sanitize(invoice.id)}</span></div>
      <div class="detail-item"><strong>Khach hang (User ID)</strong><span>${sanitize(invoice.userId)}</span></div>
      <div class="detail-item"><strong>Ma dat phong</strong><span>${sanitize(invoice.bookingRoomId)}</span></div>
      <div class="detail-item"><strong>Ngay tao</strong><span>${sanitize(createdAt)}</span></div>
      <div class="detail-item"><strong>Tien phong</strong><span>${sanitize(formatCurrency(room))}</span></div>
      <div class="detail-item"><strong>Tien dich vu</strong><span>${sanitize(formatCurrency(service))}</span></div>
      <div class="detail-item"><strong>Tong thanh toan</strong><span>${sanitize(formatCurrency(total))}</span></div>
      <div class="detail-item"><strong>Trang thai</strong><span class="status ${status}">${sanitize(invoice.status || "-")}</span></div>
    `;
    detailPanel.hidden = false;
  };

  const load = async () => {
    try {
      const url = isAdmin ? API : `${API}?userId=${encodeURIComponent(customerId)}`;
      rows = await fetchJson(url);
      if (!rows.length) {
        tbody.innerHTML = `<tr><td class="empty" colspan="${emptyColSpan}">Khong co hoa don.</td></tr>`;
        renderDetail(null);
      } else {
        tbody.innerHTML = rows.map((r) => `
          <tr>
            <td>${sanitize(r.id)}</td>
            <td>${sanitize(r.userId)}</td>
            <td>${sanitize(r.bookingRoomId)}</td>
            <td>${sanitize(formatCurrency(r.totalRoomPrice))}</td>
            <td>${sanitize(formatCurrency(r.totalServicePrice))}</td>
            <td>${sanitize(formatCurrency(r.totalPrice))}</td>
            <td>${sanitize(r.status)}</td>
            <td><button class="action-btn ghost" data-role="detail" data-id="${r.id}">Xem chi tiet</button></td>
            <td>${isAdmin ? `<button class="action-btn" data-role="edit" data-id="${r.id}">Sua</button>
              <button class="action-btn" data-role="status" data-id="${r.id}">Doi status</button>
              <button class="action-btn warn" data-role="delete" data-id="${r.id}">Xoa</button>` : "-"}</td>
          </tr>
        `).join("");
        renderDetail(rows[0]);
      }
      setMsg("Da dong bo hoa don.", "success");
    } catch (error) {
      setMsg(`Tai hoa don that bai: ${error.message}`, "error");
    }
  };

  const form = container.querySelector("#invoicesForm");
  if (form) {
    const userInput = container.querySelector("#invoiceUserId");
    const fetchBtn = container.querySelector("#invoiceFetchFromUser");
    if (!isAdmin) {
      userInput.value = String(customerId);
      userInput.readOnly = true;
    }
    if (fetchBtn) {
      fetchBtn.addEventListener("click", async () => {
        const id = Number(userInput.value);
        if (!id || id <= 0) {
          setMsg("User ID không hợp lệ.", "error");
          return;
        }
        try {
          setMsg("Đang tải thông tin người dùng...", "");
          // fetch bookings
          const bookings = await fetchJson(`/api/bookings?userId=${encodeURIComponent(id)}`);
          // fetch room types to get prices
          const roomTypes = await fetchJson(`/api/room-types`);
          const roomTypeMap = {};
          for (const rt of roomTypes) {
            roomTypeMap[Number(rt.id)] = Number(rt.pricePerDay || rt.pricePerDay || 0);
          }

          let booking = null;
          if (Array.isArray(bookings) && bookings.length > 0) {
            booking = bookings[0];
          }

          // compute room total
          let roomTotal = 0;
          if (booking) {
            const ci = new Date(booking.checkInDate);
            const co = new Date(booking.checkOutDate);
            const days = Math.max(1, Math.round((co - ci) / 86400000));
            const pricePerDay = roomTypeMap[Number(booking.roomtypeId)] || 0;
            roomTotal = days * pricePerDay;
          }

          // fetch booked services
          const services = await fetchJson(`/api/booking-services?userId=${encodeURIComponent(id)}`);
          let serviceTotal = 0;
          if (Array.isArray(services)) {
            serviceTotal = services.reduce((s, b) => s + (Number(b.price || b.gia || 0) * Number(b.quantity || 0)), 0);
          }

          // fill the form
          if (booking) {
            container.querySelector("#invoiceBookingId").value = String(booking.id || booking.bookingRoomId || "");
          }
          container.querySelector("#invoiceRoom").value = String(roomTotal.toFixed(2));
          container.querySelector("#invoiceService").value = String(serviceTotal.toFixed(2));
          container.querySelector("#invoiceTotal").value = String((roomTotal + serviceTotal).toFixed(2));
          setMsg("Đã điền thông tin hóa đơn từ userId.", "success");
        } catch (err) {
          setMsg(`Lấy thông tin thất bại: ${err.message}`, "error");
        }
      });
    }
    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      const payload = {
        userId: Number(isAdmin ? userInput.value : customerId),
        bookingRoomId: Number(container.querySelector("#invoiceBookingId").value),
        totalRoomPrice: Number(container.querySelector("#invoiceRoom").value),
        totalServicePrice: Number(container.querySelector("#invoiceService").value),
        totalPrice: Number(container.querySelector("#invoiceTotal").value),
        status: container.querySelector("#invoiceStatus").value.trim() || "unpaid"
      };

      try {
        await fetchJson(API, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });
        event.target.reset();
        if (!isAdmin) {
          userInput.value = String(customerId);
          userInput.readOnly = true;
        }
        await load();
        setMsg("Tao hoa don thanh cong.", "success");
      } catch (error) {
        setMsg(`Tao hoa don that bai: ${error.message}`, "error");
      }
    });
  }

  const reloadButton = container.querySelector("#invoicesReload");
  if (reloadButton) {
    reloadButton.addEventListener("click", load);
  }

  if (isAdmin) {
    tbody.addEventListener("click", async (event) => {
      const target = event.target;
      const id = Number(target.dataset.id || 0);
      if (!id) {
        return;
      }

      const row = rows.find((r) => Number(r.id) === id);
      if (!row) {
        return;
      }

      if (target.dataset.role === "edit") {
        const totalRoomPrice = Number(window.prompt("Room total", String(row.totalRoomPrice ?? 0)));
        const totalServicePrice = Number(window.prompt("Service total", String(row.totalServicePrice ?? 0)));
        const totalPrice = Number(window.prompt("Total", String(row.totalPrice ?? 0)));
        try {
          await fetchJson(`${API}/${id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ totalRoomPrice, totalServicePrice, totalPrice })
          });
          await load();
          setMsg("Cap nhat hoa don thanh cong.", "success");
        } catch (error) {
          setMsg(`Cap nhat hoa don that bai: ${error.message}`, "error");
        }
        return;
      }

      if (target.dataset.role === "detail") {
        try {
          const detail = await fetchJson(`${API}/${id}`);
          renderDetail(detail);
          setMsg(`Da hien chi tiet hoa don #${id}.`, "success");
        } catch (error) {
          setMsg(`Tai chi tiet that bai: ${error.message}`, "error");
        }
        return;
      }

      if (target.dataset.role === "status") {
        const nextStatus = window.prompt("Nhap status moi (paid/unpaid)", row.status || "unpaid");
        if (nextStatus == null) {
          return;
        }
        try {
          await fetchJson(`${API}/${id}`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status: nextStatus })
          });
          await load();
          setMsg("Doi status thanh cong.", "success");
        } catch (error) {
          setMsg(`Doi status that bai: ${error.message}`, "error");
        }
        return;
      }

      if (target.dataset.role === "delete") {
        if (!window.confirm(`Xoa hoa don #${id}?`)) {
          return;
        }
        try {
          await fetchJson(`${API}/${id}`, { method: "DELETE" });
          await load();
          setMsg("Xoa hoa don thanh cong.", "success");
        } catch (error) {
          setMsg(`Xoa hoa don that bai: ${error.message}`, "error");
        }
      }
    });
  }

  load();
}
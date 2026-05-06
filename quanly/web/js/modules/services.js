import { fetchJson, formatCurrency, sanitize } from "../api.js";
import { getCurrentUser, normalizeRole } from "../session.js";

const API = "/api/services";
const BOOKING_API = "/api/booking-services";

export function renderServices(container) {
  const currentUser = getCurrentUser();
  const role = normalizeRole(currentUser?.type);
  const isAdmin = role === "admin";
  const isCustomer = role === "customer";
  const customerId = isCustomer ? Number(currentUser?.id || 0) : 0;

  container.innerHTML = `
    <div class="panel-head">
      <h3>Quan ly dich vu</h3>
      <span class="badge">Services API</span>
    </div>
    <p id="servicesMsg" class="message"></p>

    <form id="servicesForm" class="panel-card" ${isAdmin ? "" : "hidden"}>
      <div class="form-grid">
        <div>
          <label for="serviceName">Service name</label>
          <input id="serviceName" required />
        </div>
        <div>
          <label for="serviceType">Type</label>
          <input id="serviceType" required />
        </div>
        <div>
          <label for="servicePrice">Price</label>
          <input id="servicePrice" type="number" min="0" step="0.01" required />
        </div>
        <div>
          <label for="serviceUnit">Unit</label>
          <input id="serviceUnit" required />
        </div>
        <div>
          <label for="serviceCapacity">Capacity</label>
          <input id="serviceCapacity" type="number" min="0" required />
        </div>
        <div>
          <label for="serviceLevel">Level</label>
          <input id="serviceLevel" required />
        </div>
      </div>
      <div class="button-row">
        <button type="submit">Them dich vu</button>
        <button type="button" class="ghost" id="servicesReload">Tai lai</button>
      </div>
    </form>

    <section id="customerBookingSection" class="panel-card customer-booking-section" ${isCustomer ? "" : "hidden"}>
      <div class="panel-head">
        <h3>Dat dich vu</h3>
        <button id="bookingsReload" type="button" class="ghost">Tai dich vu da dat</button>
      </div>
      <p class="muted">Khach hang chon dich vu, nhap so luong va bam dat ngay.</p>
      <form id="customerServiceForm" class="service-booking-form">
        <div class="form-grid">
          <div>
            <label for="bookingServiceId">Service</label>
            <select id="bookingServiceId" required></select>
          </div>
          <div>
            <label for="bookingQuantity">So luong</label>
            <input id="bookingQuantity" type="number" min="1" value="1" required />
          </div>
        </div>
        <div class="button-row">
          <button type="submit">Dat dich vu</button>
        </div>
      </form>
      <p id="bookedServicesMsg" class="message"></p>
      <div class="table-wrap customer-booked-table">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Service</th>
              <th>So luong</th>
              <th>Gia</th>
              <th>Ngay dat</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody id="bookedServicesBody"></tbody>
        </table>
      </div>
    </section>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Type</th>
            <th>Price</th>
            <th>Unit</th>
            <th>Capacity</th>
            <th>Level</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody id="servicesBody"></tbody>
      </table>
    </div>
  `;

  const msg = container.querySelector("#servicesMsg");
  const tbody = container.querySelector("#servicesBody");
  const serviceSelect = container.querySelector("#bookingServiceId");
  const bookingQuantity = container.querySelector("#bookingQuantity");
  const customerBookingSection = container.querySelector("#customerBookingSection");
  const bookedServicesMsg = container.querySelector("#bookedServicesMsg");
  const bookedServicesBody = container.querySelector("#bookedServicesBody");
  let rows = [];
  let bookedRows = [];

  const setMsg = (text, type = "") => {
    msg.textContent = text;
    msg.className = "message";
    if (type) {
      msg.classList.add(type);
    }
  };

  const setBookedMsg = (text, type = "") => {
    if (!bookedServicesMsg) {
      return;
    }
    bookedServicesMsg.textContent = text;
    bookedServicesMsg.className = "message";
    if (type) {
      bookedServicesMsg.classList.add(type);
    }
  };

  const renderServiceSelect = () => {
    if (!serviceSelect) {
      return;
    }

    if (!rows.length) {
      serviceSelect.innerHTML = '<option value="">Khong co dich vu</option>';
      serviceSelect.disabled = true;
      return;
    }

    serviceSelect.disabled = false;
    serviceSelect.innerHTML = ['<option value="">-- Chon dich vu --</option>', ...rows.map((r) => `<option value="${r.id}">${sanitize(r.serviceName)} (#${sanitize(r.id)})</option>`)].join('');
  };

  const renderBookedRows = () => {
    if (!bookedServicesBody) {
      return;
    }

    if (!bookedRows.length) {
      bookedServicesBody.innerHTML = '<tr><td class="empty" colspan="6">Chua co dich vu da dat.</td></tr>';
      return;
    }

    bookedServicesBody.innerHTML = bookedRows.map((r) => `
      <tr>
        <td>${sanitize(r.bookingServiceId)}</td>
        <td>${sanitize(r.serviceName)}</td>
        <td>${sanitize(r.quantity)}</td>
        <td>${sanitize(formatCurrency(r.price))}</td>
        <td>${sanitize(r.createAt)}</td>
        <td><button class="action-btn warn" type="button" data-role="delete-booking" data-id="${r.bookingServiceId}">Xoa</button></td>
      </tr>
    `).join("");
  };

  const loadBookedServices = async () => {
    if (!isCustomer || !bookedServicesBody || !customerId) {
      return;
    }

    try {
      bookedRows = await fetchJson(`${BOOKING_API}?userId=${customerId}`);
      renderBookedRows();
      setBookedMsg("Da dong bo dich vu da dat.", "success");
    } catch (error) {
      setBookedMsg(`Tai dich vu da dat that bai: ${error.message}`, "error");
    }
  };

  const renderRows = () => {
    if (!rows.length) {
      tbody.innerHTML = '<tr><td class="empty" colspan="8">Khong co dich vu.</td></tr>';
      return;
    }

    tbody.innerHTML = rows.map((r) => `
      <tr>
        <td>${sanitize(r.id)}</td>
        <td>${sanitize(r.serviceName)}</td>
        <td>${sanitize(r.type)}</td>
        <td>${sanitize(formatCurrency(r.price))}</td>
        <td>${sanitize(r.unit)}</td>
        <td>${sanitize(r.capacity)}</td>
        <td>${sanitize(r.level)}</td>
        <td>
          ${isAdmin ? `<button class="action-btn" data-role="edit" data-id="${r.id}">Sua</button>
          <button class="action-btn warn" data-role="delete" data-id="${r.id}">Xoa</button>` : isCustomer ? `<button class="action-btn" data-role="book" data-id="${r.id}">Dat</button>` : "-"}
        </td>
      </tr>
    `).join("");
  };

  const load = async () => {
    try {
      rows = await fetchJson(API);
      renderRows();
      renderServiceSelect();
      setMsg("Da dong bo dich vu.", "success");
    } catch (error) {
      setMsg(`Tai dich vu that bai: ${error.message}`, "error");
    }
  };

  const form = container.querySelector("#servicesForm");
  if (form) {
    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      const payload = {
        serviceName: container.querySelector("#serviceName").value.trim(),
        type: container.querySelector("#serviceType").value.trim(),
        price: Number(container.querySelector("#servicePrice").value),
        unit: container.querySelector("#serviceUnit").value.trim(),
        capacity: Number(container.querySelector("#serviceCapacity").value),
        level: container.querySelector("#serviceLevel").value.trim()
      };

      try {
        await fetchJson(API, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });
        event.target.reset();
        await load();
        setMsg("Them dich vu thanh cong.", "success");
      } catch (error) {
        setMsg(`Them dich vu that bai: ${error.message}`, "error");
      }
    });
  }

  container.querySelector("#servicesReload").addEventListener("click", load);

  if (isCustomer && customerBookingSection && bookedServicesBody) {
    container.querySelector("#customerServiceForm").addEventListener("submit", async (event) => {
      event.preventDefault();
      const serviceId = Number(serviceSelect?.value || 0);
      const quantity = Number(bookingQuantity?.value || 0);

      if (serviceId <= 0 || quantity <= 0) {
        setBookedMsg("Vui long chon dich vu va so luong hop le.", "error");
        return;
      }

      try {
        await fetchJson(BOOKING_API, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ userId: customerId, serviceId, quantity })
        });
        await loadBookedServices();
        setBookedMsg("Dat dich vu thanh cong.", "success");
      } catch (error) {
        setBookedMsg(`Dat dich vu that bai: ${error.message}`, "error");
      }
    });

    container.querySelector("#bookingsReload").addEventListener("click", loadBookedServices);

    bookedServicesBody.addEventListener("click", async (event) => {
      const target = event.target;
      if (target.dataset.role !== "delete-booking") {
        return;
      }

      const bookingServiceId = Number(target.dataset.id || 0);
      if (!bookingServiceId) {
        return;
      }

      if (!window.confirm(`Xoa dich vu da dat #${bookingServiceId}?`)) {
        return;
      }

      try {
        await fetchJson(`${BOOKING_API}/${bookingServiceId}?userId=${customerId}`, { method: "DELETE" });
        await loadBookedServices();
        setBookedMsg("Xoa dich vu da dat thanh cong.", "success");
      } catch (error) {
        setBookedMsg(`Xoa dich vu da dat that bai: ${error.message}`, "error");
      }
    });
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
        const serviceName = window.prompt("Service name", row.serviceName || "");
        if (serviceName == null) return;
        const type = window.prompt("Type", row.type || "");
        if (type == null) return;
        const price = Number(window.prompt("Price", String(row.price ?? 0)));
        const unit = window.prompt("Unit", row.unit || "");
        if (unit == null) return;
        const capacity = Number(window.prompt("Capacity", String(row.capacity ?? 0)));
        const level = window.prompt("Level", row.level || "");
        if (level == null) return;

        try {
          await fetchJson(`${API}/${id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ serviceName, type, price, unit, capacity, level })
          });
          await load();
          setMsg("Cap nhat dich vu thanh cong.", "success");
        } catch (error) {
          setMsg(`Cap nhat dich vu that bai: ${error.message}`, "error");
        }
        return;
      }

      if (target.dataset.role === "delete") {
        if (!window.confirm(`Xoa dich vu #${id}?`)) {
          return;
        }
        try {
          await fetchJson(`${API}/${id}`, { method: "DELETE" });
          await load();
          setMsg("Xoa dich vu thanh cong.", "success");
        } catch (error) {
          setMsg(`Xoa dich vu that bai: ${error.message}`, "error");
        }
      }
    });
  }

  tbody.addEventListener("click", (event) => {
    const target = event.target;
    if (target.dataset.role !== "book") {
      return;
    }

    const id = Number(target.dataset.id || 0);
    if (!id || !serviceSelect) {
      return;
    }

    serviceSelect.value = String(id);
    setMsg(`Da chon dich vu #${id} de dat.`, "success");
    customerBookingSection?.scrollIntoView({ behavior: "smooth", block: "start" });
  });

  load();
  loadBookedServices();
}

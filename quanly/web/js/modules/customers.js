import { fetchJson, sanitize } from "../api.js";

const API = "/api/customers";

export function renderCustomers(container) {
  container.innerHTML = `
    <div class="panel-head">
      <h3>Quan ly khach hang</h3>
      <span class="badge">Customers API</span>
    </div>
    <p id="customersMsg" class="message"></p>

    <form id="customersForm" class="panel-card">
      <div class="form-grid">
        <div>
          <label for="customerUserId">User ID (customer)</label>
          <input id="customerUserId" type="number" min="1" required />
        </div>
        <div>
          <label for="customerMembership">Membership</label>
          <input id="customerMembership" placeholder="Standard / Vip" required />
        </div>
        <div class="full">
          <label for="customerAddress">Address</label>
          <input id="customerAddress" required />
        </div>
      </div>
      <div class="button-row">
        <button type="submit">Them customer</button>
        <button id="customersReload" class="ghost" type="button">Tai lai</button>
      </div>
    </form>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>User ID</th>
            <th>Username</th>
            <th>Full Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Customer ID</th>
            <th>Address</th>
            <th>Membership</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody id="customersBody"></tbody>
      </table>
    </div>
  `;

  const msg = container.querySelector("#customersMsg");
  const tbody = container.querySelector("#customersBody");
  let rows = [];

  const setMsg = (text, type = "") => {
    msg.textContent = text;
    msg.className = "message";
    if (type) {
      msg.classList.add(type);
    }
  };

  const renderRows = () => {
    if (!rows.length) {
      tbody.innerHTML = '<tr><td class="empty" colspan="9">Khong co du lieu customer.</td></tr>';
      return;
    }

    tbody.innerHTML = rows.map((r) => `
      <tr>
        <td>${sanitize(r.userId)}</td>
        <td>${sanitize(r.username)}</td>
        <td>${sanitize(r.fullName)}</td>
        <td>${sanitize(r.email)}</td>
        <td>${sanitize(r.phone)}</td>
        <td>${sanitize(r.customerId)}</td>
        <td>${sanitize(r.address)}</td>
        <td>${sanitize(r.membershipLevel)}</td>
        <td>
          <button class="action-btn" type="button" data-role="edit" data-user-id="${r.userId}" data-customer-id="${r.customerId}">Sua</button>
          <button class="action-btn warn" type="button" data-role="delete" data-user-id="${r.userId}">Xoa</button>
        </td>
      </tr>
    `).join("");
  };

  const load = async () => {
    try {
      rows = await fetchJson(API);
      renderRows();
      setMsg("Da dong bo danh sach customer.", "success");
    } catch (error) {
      setMsg(`Tai customer that bai: ${error.message}`, "error");
    }
  };

  container.querySelector("#customersForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      userId: Number(container.querySelector("#customerUserId").value),
      address: container.querySelector("#customerAddress").value.trim(),
      membershipLevel: container.querySelector("#customerMembership").value.trim()
    };

    try {
      await fetchJson(API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      event.target.reset();
      await load();
      setMsg("Them customer thanh cong.", "success");
    } catch (error) {
      setMsg(`Them customer that bai: ${error.message}`, "error");
    }
  });

  container.querySelector("#customersReload").addEventListener("click", load);

  tbody.addEventListener("click", async (event) => {
    const target = event.target;
    const role = target.dataset.role;
    if (!role) {
      return;
    }

    const userId = Number(target.dataset.userId || 0);
    const customerId = Number(target.dataset.customerId || 0);
    const row = rows.find((item) => Number(item.userId) === userId);
    if (!row) {
      return;
    }

    if (role === "edit") {
      const nextAddress = window.prompt("Address moi", row.address || "");
      if (nextAddress == null) {
        return;
      }
      const nextMembership = window.prompt("Membership moi", row.membershipLevel || "");
      if (nextMembership == null) {
        return;
      }

      try {
        await fetchJson(`${API}/${customerId}`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ address: nextAddress, membershipLevel: nextMembership })
        });
        await load();
        setMsg("Cap nhat customer thanh cong.", "success");
      } catch (error) {
        setMsg(`Cap nhat customer that bai: ${error.message}`, "error");
      }
      return;
    }

    if (role === "delete") {
      const ok = window.confirm(`Xoa customer user_id=${userId}?`);
      if (!ok) {
        return;
      }

      try {
        await fetchJson(`${API}/${userId}`, { method: "DELETE" });
        await load();
        setMsg("Xoa customer thanh cong.", "success");
      } catch (error) {
        setMsg(`Xoa customer that bai: ${error.message}`, "error");
      }
    }
  });

  load();
}

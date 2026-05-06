import { cardStat, fetchJson, sanitize } from "../api.js";

const API = "/api/staff";

function normalizeStaff(item) {
  return {
    id: item.id,
    name: item.name || "",
    year: Number(item.year) || "",
    phone: item.phone || item.sdt || "",
    email: item.email || "",
    position: item.position || item.chucvu || ""
  };
}

export function renderStaff(container) {
  container.innerHTML = `
    <div class="panel-head">
      <h3>Quan ly nhan vien</h3>
      <span id="staffMode" class="badge">Create</span>
    </div>
    <p id="staffMessage" class="message"></p>

    <form id="staffForm">
      <input type="hidden" id="staffId" />
      <div class="form-grid">
        <div>
          <label for="staffName">Ho ten</label>
          <input id="staffName" required />
        </div>
        <div>
          <label for="staffYear">Nam sinh</label>
          <input id="staffYear" type="number" min="1900" max="2100" required />
        </div>
        <div>
          <label for="staffPhone">So dien thoai</label>
          <input id="staffPhone" required />
        </div>
        <div>
          <label for="staffEmail">Email</label>
          <input id="staffEmail" type="email" required />
        </div>
        <div class="full">
          <label for="staffPosition">Chuc vu</label>
          <input id="staffPosition" required />
        </div>
      </div>
      <div class="button-row">
        <button type="submit">Luu</button>
        <button type="button" id="staffReset" class="ghost">Lam moi</button>
      </div>
    </form>

    <div class="toolbar">
      <input id="staffSearch" placeholder="Tim theo ten, email, sdt..." />
      <select id="staffPositionFilter"><option value="">Tat ca chuc vu</option></select>
      <button id="staffReload" type="button" class="ghost">Tai lai</button>
    </div>

    <div id="staffStats" class="stats"></div>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Ho ten</th>
            <th>Nam sinh</th>
            <th>So dien thoai</th>
            <th>Email</th>
            <th>Chuc vu</th>
            <th>Thao tac</th>
          </tr>
        </thead>
        <tbody id="staffBody"></tbody>
      </table>
    </div>
  `;

  const form = container.querySelector("#staffForm");
  const body = container.querySelector("#staffBody");
  const message = container.querySelector("#staffMessage");
  const mode = container.querySelector("#staffMode");
  const search = container.querySelector("#staffSearch");
  const positionFilter = container.querySelector("#staffPositionFilter");

  let allStaff = [];

  const setMessage = (text, type = "") => {
    message.textContent = text;
    message.className = "message";
    if (type) {
      message.classList.add(type);
    }
  };

  const resetForm = () => {
    form.reset();
    container.querySelector("#staffId").value = "";
    mode.textContent = "Create";
  };

  const toPayload = () => ({
    name: container.querySelector("#staffName").value.trim(),
    year: Number(container.querySelector("#staffYear").value),
    phone: container.querySelector("#staffPhone").value.trim(),
    email: container.querySelector("#staffEmail").value.trim(),
    position: container.querySelector("#staffPosition").value.trim()
  });

  const validate = (payload) => {
    if (!payload.name || !payload.phone || !payload.email || !payload.position) {
      return "Vui long nhap day du thong tin.";
    }
    const currentYear = new Date().getFullYear();
    if (!Number.isInteger(payload.year) || payload.year < 1900 || payload.year > currentYear) {
      return "Nam sinh khong hop le.";
    }
    return "";
  };

  const filteredData = () => {
    const keyword = search.value.trim().toLowerCase();
    const pos = positionFilter.value.trim().toLowerCase();
    return allStaff.filter((item) => {
      const text = `${item.name} ${item.phone} ${item.email} ${item.position}`.toLowerCase();
      const k = !keyword || text.includes(keyword);
      const p = !pos || item.position.toLowerCase() === pos;
      return k && p;
    });
  };

  const renderStats = (rows) => {
    const currentYear = new Date().getFullYear();
    const ages = rows.map((item) => currentYear - Number(item.year)).filter((item) => item > 0);
    const avg = ages.length ? Math.round(ages.reduce((x, y) => x + y, 0) / ages.length) : "--";
    const positions = new Set(rows.map((item) => item.position).filter(Boolean));

    container.querySelector("#staffStats").innerHTML = [
      cardStat("Tong nhan vien", rows.length),
      cardStat("So chuc vu", positions.size),
      cardStat("Tuoi TB", avg)
    ].join("");
  };

  const renderRows = () => {
    const rows = filteredData();
    renderStats(rows);
    if (!rows.length) {
      body.innerHTML = '<tr><td class="empty" colspan="7">Khong co du lieu.</td></tr>';
      return;
    }

    body.innerHTML = rows.map((item) => `
      <tr>
        <td>${sanitize(item.id)}</td>
        <td>${sanitize(item.name)}</td>
        <td>${sanitize(item.year)}</td>
        <td>${sanitize(item.phone)}</td>
        <td>${sanitize(item.email)}</td>
        <td>${sanitize(item.position)}</td>
        <td>
          <button type="button" class="action-btn" data-role="edit" data-id="${item.id}">Sua</button>
          <button type="button" class="action-btn warn" data-role="delete" data-id="${item.id}">Xoa</button>
        </td>
      </tr>
    `).join("");
  };

  const fillFilter = () => {
    const selected = positionFilter.value;
    const values = [...new Set(allStaff.map((item) => item.position).filter(Boolean))].sort((a, b) => a.localeCompare(b));
    positionFilter.innerHTML = '<option value="">Tat ca chuc vu</option>';
    values.forEach((value) => {
      const option = document.createElement("option");
      option.value = value;
      option.textContent = value;
      positionFilter.appendChild(option);
    });
    positionFilter.value = selected;
  };

  const loadData = async () => {
    try {
      setMessage("Dang tai du lieu...");
      const rows = await fetchJson(API);
      allStaff = rows.map(normalizeStaff);
      fillFilter();
      renderRows();
      setMessage("Da dong bo danh sach nhan vien.", "success");
    } catch (error) {
      setMessage(`Khong tai duoc du lieu: ${error.message}`, "error");
    }
  };

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const id = container.querySelector("#staffId").value;
    const payload = toPayload();
    const err = validate(payload);
    if (err) {
      setMessage(err, "error");
      return;
    }

    try {
      if (id) {
        await fetchJson(`${API}/${id}`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });
      } else {
        await fetchJson(API, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });
      }
      setMessage(id ? "Cap nhat thanh cong." : "Them moi thanh cong.", "success");
      resetForm();
      await loadData();
    } catch (error) {
      setMessage(`Luu that bai: ${error.message}`, "error");
    }
  });

  container.querySelector("#staffReset").addEventListener("click", () => {
    resetForm();
    setMessage("Da lam moi form.");
  });

  container.querySelector("#staffReload").addEventListener("click", loadData);
  search.addEventListener("input", renderRows);
  positionFilter.addEventListener("change", renderRows);

  body.addEventListener("click", async (event) => {
    const target = event.target;
    const id = Number(target.dataset.id);
    if (!id) {
      return;
    }

    const row = allStaff.find((item) => Number(item.id) === id);
    if (!row) {
      return;
    }

    if (target.dataset.role === "edit") {
      mode.textContent = "Update";
      container.querySelector("#staffId").value = row.id;
      container.querySelector("#staffName").value = row.name;
      container.querySelector("#staffYear").value = row.year;
      container.querySelector("#staffPhone").value = row.phone;
      container.querySelector("#staffEmail").value = row.email;
      container.querySelector("#staffPosition").value = row.position;
      setMessage(`Dang sua nhan vien #${row.id}`);
      return;
    }

    if (target.dataset.role === "delete") {
      const ok = window.confirm(`Xac nhan xoa nhan vien #${row.id}?`);
      if (!ok) {
        return;
      }

      try {
        await fetchJson(`${API}/${id}`, { method: "DELETE" });
        setMessage("Xoa thanh cong.", "success");
        await loadData();
      } catch (error) {
        setMessage(`Xoa that bai: ${error.message}`, "error");
      }
    }
  });

  resetForm();
  loadData();
}

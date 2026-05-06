import { fetchJson, formatCurrency, sanitize } from "../api.js";

const API = "/api/revenue";

export function renderRevenue(container) {
  container.innerHTML = `
    <div class="panel-head">
      <h3>Bao cao doanh thu</h3>
      <span class="badge">Revenue API</span>
    </div>
    <p id="revenueMsg" class="message"></p>

    <form id="revenueFilter" class="panel-card inline-form">
      <div>
        <label for="revenueUserId">Loc theo User ID (optional)</label>
        <input id="revenueUserId" type="number" min="1" placeholder="Vi du: 1" />
      </div>
      <div class="button-row">
        <button type="submit">Xem bao cao</button>
        <button id="revenueReset" type="button" class="ghost">Bo loc</button>
      </div>
    </form>

    <div id="revenueCards" class="panel-grid"></div>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Metric</th>
            <th>Value</th>
          </tr>
        </thead>
        <tbody id="revenueBody"></tbody>
      </table>
    </div>
  `;

  const msg = container.querySelector("#revenueMsg");
  const cards = container.querySelector("#revenueCards");
  const tbody = container.querySelector("#revenueBody");

  const setMsg = (text, type = "") => {
    msg.textContent = text;
    msg.className = "message";
    if (type) {
      msg.classList.add(type);
    }
  };

  const render = (data) => {
    const totalInvoices = Number(data.invoiceCount || data.totalInvoices || 0);
    const paidInvoices = Number(data.paidInvoiceCount || data.paidInvoices || 0);
    const pendingInvoices = Math.max(0, totalInvoices - paidInvoices);
    const roomRevenue = Number(data.roomRevenue || 0);
    const serviceRevenue = Number(data.serviceRevenue || 0);
    const totalRevenue = Number(data.totalRevenue || 0);
    const paidRevenue = Number(data.paidRevenue || 0);

    cards.innerHTML = `
      <article class="panel-card"><h3>Tong hoa don</h3><p>${sanitize(totalInvoices)}</p></article>
      <article class="panel-card"><h3>Hoa don da thanh toan</h3><p>${sanitize(paidInvoices)}</p></article>
      <article class="panel-card"><h3>Hoa don cho thanh toan</h3><p>${sanitize(pendingInvoices)}</p></article>
      <article class="panel-card"><h3>Tong doanh thu</h3><p>${sanitize(formatCurrency(totalRevenue))}</p></article>
    `;

    const rows = [
      ["totalInvoices", totalInvoices],
      ["paidInvoices", paidInvoices],
      ["pendingInvoices", pendingInvoices],
      ["roomRevenue", formatCurrency(roomRevenue)],
      ["serviceRevenue", formatCurrency(serviceRevenue)],
      ["paidRevenue", formatCurrency(paidRevenue)],
      ["totalRevenue", formatCurrency(totalRevenue)]
    ];

    tbody.innerHTML = rows
      .map(([key, value]) => `
        <tr>
          <td>${sanitize(key)}</td>
          <td>${sanitize(value)}</td>
        </tr>
      `)
      .join("");
  };

  const load = async (userId = "") => {
    try {
      const url = userId ? `${API}?userId=${encodeURIComponent(userId)}` : API;
      const data = await fetchJson(url);
      render(data);
      setMsg("Da cap nhat bao cao doanh thu.", "success");
    } catch (error) {
      cards.innerHTML = "";
      tbody.innerHTML = '<tr><td class="empty" colspan="2">Khong tai duoc du lieu.</td></tr>';
      setMsg(`Tai bao cao that bai: ${error.message}`, "error");
    }
  };

  container.querySelector("#revenueFilter").addEventListener("submit", (event) => {
    event.preventDefault();
    const userId = container.querySelector("#revenueUserId").value.trim();
    load(userId);
  });

  container.querySelector("#revenueReset").addEventListener("click", () => {
    container.querySelector("#revenueUserId").value = "";
    load();
  });

  load();
}

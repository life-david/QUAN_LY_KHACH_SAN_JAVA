import { fetchJson, sanitize } from "../api.js";
import { getCurrentUser, normalizeRole } from "../session.js";

const API = "/api/reviews";

export function renderReviews(container) {
  const currentUser = getCurrentUser();
  const role = normalizeRole(currentUser?.type);
  const isAdmin = role === "admin";
  const customerId = role === "customer" ? currentUser.id : 0;

  container.innerHTML = `
    <div class="panel-head">
      <h3>Review trai nghiem</h3>
      <span class="badge">Reviews API</span>
    </div>
    <p id="reviewsMsg" class="message"></p>

    <form id="reviewsForm" class="panel-card">
      <div class="form-grid">
        <div ${isAdmin ? "" : "hidden"}><label for="reviewUserId">User ID</label><input id="reviewUserId" type="number" min="1" required ${isAdmin ? "" : `value="${customerId}" readonly`} /></div>
        <div><label for="reviewBookingId">Booking ID</label><input id="reviewBookingId" type="number" min="1" required /></div>
        <div><label for="reviewRating">Rating (1-5)</label><input id="reviewRating" type="number" min="1" max="5" required /></div>
        <div class="full"><label for="reviewComment">Comment</label><input id="reviewComment" required /></div>
      </div>
      <div class="button-row">
        <button type="submit">Them review</button>
        <button id="reviewsReload" type="button" class="ghost">Tai lai</button>
      </div>
    </form>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>User ID</th>
            <th>Booking ID</th>
            <th>Rating</th>
            <th>Comment</th>
            <th ${isAdmin ? "" : "hidden"}>Actions</th>
          </tr>
        </thead>
        <tbody id="reviewsBody"></tbody>
      </table>
    </div>
  `;

  const msg = container.querySelector("#reviewsMsg");
  const tbody = container.querySelector("#reviewsBody");
  let rows = [];

  const setMsg = (text, type = "") => {
    msg.textContent = text;
    msg.className = "message";
    if (type) {
      msg.classList.add(type);
    }
  };

  const load = async () => {
    try {
      const url = isAdmin ? API : `${API}?userId=${encodeURIComponent(customerId)}`;
      rows = await fetchJson(url);
      if (!rows.length) {
        tbody.innerHTML = '<tr><td class="empty" colspan="6">Khong co review.</td></tr>';
      } else {
        tbody.innerHTML = rows.map((r) => `
          <tr>
            <td>${sanitize(r.id)}</td>
            <td>${sanitize(r.userId)}</td>
            <td>${sanitize(r.bookingRoomId)}</td>
            <td>${sanitize(r.rating)}</td>
            <td>${sanitize(r.comment)}</td>
            <td>${isAdmin ? `<button class="action-btn" data-role="edit" data-id="${r.id}">Sua</button>
              <button class="action-btn warn" data-role="delete" data-id="${r.id}">Xoa</button>` : "-"}</td>
          </tr>
        `).join("");
      }
      setMsg("Da dong bo review.", "success");
    } catch (error) {
      setMsg(`Tai review that bai: ${error.message}`, "error");
    }
  };

  const form = container.querySelector("#reviewsForm");
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
      userId: Number(isAdmin ? container.querySelector("#reviewUserId").value : customerId),
      bookingRoomId: Number(container.querySelector("#reviewBookingId").value),
      rating: Number(container.querySelector("#reviewRating").value),
      comment: container.querySelector("#reviewComment").value.trim()
    };

    try {
      await fetchJson(API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      event.target.reset();
      if (!isAdmin) {
        const userInput = container.querySelector("#reviewUserId");
        if (userInput) {
          userInput.value = String(customerId);
          userInput.readOnly = true;
        }
      }
      await load();
      setMsg("Them review thanh cong.", "success");
    } catch (error) {
      setMsg(`Them review that bai: ${error.message}`, "error");
    }
  });

  container.querySelector("#reviewsReload").addEventListener("click", load);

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
        const rating = Number(window.prompt("Rating moi (1-5)", String(row.rating ?? 5)));
        const comment = window.prompt("Comment moi", row.comment || "");
        if (comment == null) {
          return;
        }
        try {
          await fetchJson(`${API}/${id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ rating, comment })
          });
          await load();
          setMsg("Cap nhat review thanh cong.", "success");
        } catch (error) {
          setMsg(`Cap nhat review that bai: ${error.message}`, "error");
        }
        return;
      }

      if (target.dataset.role === "delete") {
        if (!window.confirm(`Xoa review #${id}?`)) {
          return;
        }
        try {
          await fetchJson(`${API}/${id}`, { method: "DELETE" });
          await load();
          setMsg("Xoa review thanh cong.", "success");
        } catch (error) {
          setMsg(`Xoa review that bai: ${error.message}`, "error");
        }
      }
    });
  }

  load();
}
import { renderAdminConsole } from "../modules/admin.js";

const root = document.getElementById("appRoot");
if (root) {
  renderAdminConsole(root);
}

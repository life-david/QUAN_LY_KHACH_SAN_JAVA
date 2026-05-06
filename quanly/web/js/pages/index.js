import { renderAuth } from "../modules/auth.js";
import { getCurrentUser, getLandingPage } from "../session.js";

const root = document.getElementById("authRoot");
if (root) {
  const currentUser = getCurrentUser();
  if (currentUser) {
    window.location.href = getLandingPage(currentUser);
  } else {
    renderAuth(root);
  }
}

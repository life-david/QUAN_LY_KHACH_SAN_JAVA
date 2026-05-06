import { renderAdmin } from "./modules/admin.js";
import { renderAuth } from "./modules/auth.js";
import { renderBookings } from "./modules/bookings.js";
import { renderCustomers } from "./modules/customers.js";
import { renderInvoices } from "./modules/invoices.js";
import { renderRevenue } from "./modules/revenue.js";
import { renderReviews } from "./modules/reviews.js";
import { renderServices } from "./modules/services.js";
import { renderStaff } from "./modules/staff.js";

const appRoot = document.getElementById("appRoot");
const pageTitle = document.getElementById("pageTitle");
const pageDesc = document.getElementById("pageDesc");

const routes = {
  admin: {
    title: "Admin",
    description: "Tong quan he thong va huong dieu huong den cac module tach rieng.",
    render: renderAdmin
  },
  auth: {
    title: "Dang nhap / Dang ky",
    description: "Module xac thuc duoc tach rieng de phuc vu login/register.",
    render: renderAuth
  },
  staff: {
    title: "Nhan vien",
    description: "CRUD nhan vien ket noi truc tiep API Java /api/staff.",
    render: renderStaff
  },
  customers: {
    title: "Khach hang",
    description: "Module quan ly khach hang tach doc lap de noi API CustomerDAO.",
    render: renderCustomers
  },
  bookings: {
    title: "Dat phong",
    description: "Module xu ly luong dat phong cho khach va admin.",
    render: renderBookings
  },
  services: {
    title: "Dich vu",
    description: "Module quan ly dich vu va dang ky dich vu kem theo booking.",
    render: renderServices
  },
  invoices: {
    title: "Hoa don",
    description: "Module lap hoa don va theo doi thanh toan.",
    render: renderInvoices
  },
  reviews: {
    title: "Review",
    description: "Module danh gia trai nghiem va quan ly phan hoi.",
    render: renderReviews
  },
  revenue: {
    title: "Doanh thu",
    description: "Module thong ke doanh thu theo ky va bao cao tong hop.",
    render: renderRevenue
  }
};

function highlight(route) {
  document.querySelectorAll("#mainNav a").forEach((anchor) => {
    anchor.classList.toggle("active", anchor.dataset.route === route);
  });
}

function currentRoute() {
  const hash = window.location.hash.replace("#", "").trim();
  return hash && routes[hash] ? hash : "admin";
}

function renderRoute() {
  const routeKey = currentRoute();
  const route = routes[routeKey];
  pageTitle.textContent = route.title;
  pageDesc.textContent = route.description;
  highlight(routeKey);
  appRoot.innerHTML = "";
  route.render(appRoot);
}

window.addEventListener("hashchange", renderRoute);
renderRoute();

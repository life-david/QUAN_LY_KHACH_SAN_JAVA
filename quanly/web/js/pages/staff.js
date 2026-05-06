import { mountModulePage } from "./common.js";
import { renderStaff } from "../modules/staff.js";

mountModulePage({
  title: "Nhan vien",
  description: "Quan ly CRUD nhan vien ket noi truc tiep API Java.",
  navKey: "staff",
  allowedRoles: ["admin"],
  render: renderStaff
});

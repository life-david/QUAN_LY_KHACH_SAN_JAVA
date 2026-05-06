import { mountModulePage } from "./common.js";
import { renderCustomers } from "../modules/customers.js";

mountModulePage({
  title: "Khach hang",
  description: "Quan ly thong tin khach hang va cap bac thanh vien.",
  navKey: "customers",
  allowedRoles: ["admin"],
  render: renderCustomers
});

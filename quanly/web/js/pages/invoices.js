import { mountModulePage } from "./common.js";
import { renderInvoices } from "../modules/invoices.js";

mountModulePage({
  title: "Hoa don",
  description: "Lap hoa don, cap nhat trang thai thanh toan va lich su giao dich.",
  navKey: "invoices",
  allowedRoles: ["admin", "customer"],
  render: renderInvoices
});

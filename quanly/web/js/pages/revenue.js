import { mountModulePage } from "./common.js";
import { renderRevenue } from "../modules/revenue.js";

mountModulePage({
  title: "Doanh thu",
  description: "Tong hop doanh thu theo hoa don va hien thi chi so tai chinh.",
  navKey: "revenue",
  allowedRoles: ["admin"],
  render: renderRevenue
});

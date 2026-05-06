import { mountModulePage } from "./common.js";
import { renderBookings } from "../modules/bookings.js";

mountModulePage({
  title: "Dat phong",
  description: "Theo doi luong dat phong, cap nhat va huy lich dat.",
  navKey: "bookings",
  allowedRoles: ["admin", "customer"],
  render: renderBookings
});

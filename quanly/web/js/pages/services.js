import { mountModulePage } from "./common.js";
import { renderServices } from "../modules/services.js";

mountModulePage({
  title: "Dich vu",
  description: "Quan ly danh muc dich vu va dich vu di kem dat phong.",
  navKey: "services",
  allowedRoles: ["admin", "customer"],
  render: renderServices
});

import { mountModulePage } from "./common.js";
import { renderReviews } from "../modules/reviews.js";

mountModulePage({
  title: "Review",
  description: "Quan ly danh gia trai nghiem va theo doi muc do hai long.",
  navKey: "reviews",
  allowedRoles: ["admin", "customer"],
  render: renderReviews
});

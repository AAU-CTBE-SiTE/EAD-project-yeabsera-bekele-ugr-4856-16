import api from "./api";

export const as = (user) => ({ headers: { "X-User-Id": user.id } });
export const message = (e) => e.response?.data?.message || "Request failed. Check the repair service terminal.";
export default api;
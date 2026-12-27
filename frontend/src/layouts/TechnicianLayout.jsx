import { Outlet, NavLink } from "react-router-dom";
import Navbar from "../components/Navbar";

export default function TechnicianLayout() {
  return (
    <>
      <Navbar />

      <div className="dashboard-layout">
        <aside className="sidebar">
          <h3>Technician Portal</h3>
          <NavLink to="/technician">My Dashboard</NavLink>
        </aside>

        <main className="main-content">
          <Outlet />
        </main>
      </div>
    </>
  );
}
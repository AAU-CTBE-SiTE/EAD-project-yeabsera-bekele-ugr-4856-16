import { Outlet, NavLink } from "react-router-dom";
import Navbar from "../components/Navbar";

export default function CustomerLayout() {
  return (
    <>
      <Navbar />

      <div className="dashboard-layout">
        <aside className="sidebar">
          <h3>Customer Portal</h3>
          <NavLink to="/customer">Overview</NavLink>
          <NavLink to="/customer/request">New Repair</NavLink>
        </aside>

        <main className="main-content">
          <Outlet />
        </main>
      </div>
    </>
  );
}
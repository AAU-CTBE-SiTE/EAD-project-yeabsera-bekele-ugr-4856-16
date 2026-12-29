import { Link } from "react-router-dom";
import Workspace from "../components/Workspace";

export default function CustomerDashboard() {
  return (
    <div>
      <h1>Customer dashboard</h1>
      <Link to="/customer/request" className="primary-link">New repair</Link>
      <Workspace />
    </div>
  );
}

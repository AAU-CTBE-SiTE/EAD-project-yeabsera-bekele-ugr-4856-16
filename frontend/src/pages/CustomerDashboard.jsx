import { Link } from "react-router-dom";
import { useEffect, useState } from "react";
import api from "../api/api";
import { PlusCircle, Wrench, Clock, CheckCircle } from "lucide-react";

export default function CustomerDashboard() {
  const [repairs, setRepairs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchRepairs = async () => {
      try {
        const response = await api.get("/api/repairs/my");
        setRepairs(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message || "Could not load repairs."
        );
      } finally {
        setLoading(false);
      }
    };

    fetchRepairs();
  }, []);

  const completed = repairs.filter(
    (repair) => repair.status === "COMPLETED"
  ).length;

  const pending = repairs.filter(
    (repair) =>
      repair.status === "PENDING" ||
      repair.status === "REQUESTED"
  ).length;

  return (
    <div>
      <div className="page-heading">
        <div>
          <h1>Customer Dashboard</h1>
          <p>Track your repairs and manage your devices.</p>
        </div>

        <Link to="/customer/request" className="primary-link">
          <PlusCircle size={18} /> New Repair
        </Link>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <Wrench />
          <h2>{repairs.length}</h2>
          <p>Total Repairs</p>
        </div>

        <div className="stat-card">
          <Clock />
          <h2>{pending}</h2>
          <p>Pending Repairs</p>
        </div>

        <div className="stat-card">
          <CheckCircle />
          <h2>{completed}</h2>
          <p>Completed Repairs</p>
        </div>
      </div>

      <section className="repair-section">
        <h2>My Repair Requests</h2>

        {loading && <p>Loading repairs...</p>}
        {error && <p className="error">{error}</p>}

        {!loading && !error && repairs.length === 0 && (
          <div className="empty-state">
            <Wrench size={40} />
            <h3>No repairs yet</h3>
            <p>Your repair requests will appear here.</p>
            <Link to="/customer/request" className="primary-link">
              Submit Your First Request
            </Link>
          </div>
        )}

        <div className="repair-list">
          {repairs.map((repair) => (
            <div className="repair-card" key={repair.id}>
              <div>
                <h3>{repair.deviceModel}</h3>
                <p>{repair.problemDescription}</p>
                <small>Repair #{repair.id}</small>
              </div>

              <span className="status">
                {repair.status}
              </span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
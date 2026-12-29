import { useCallback, useEffect, useState } from "react";
import { useAuth } from "../auth/AuthContext";
import api, { message } from "../api/repairs";
import RepairCard, { label } from "./RepairCard";
import Assistant from "./Assistant";
const CLOSED = ["COMPLETED", "REJECTED", "CANCELLED"];

export default function Workspace() {
  const { user } = useAuth();
  const technician = user.role === "TECHNICIAN";
  const [jobs, setJobs] = useState([]);
  const [open, setOpen] = useState([]);
  const [error, setError] = useState(user.id ? "" : "Log out and log in again.");

  const load = useCallback(async () => {
    if (!user.id) return;
    try {
      const mine = await api.get(`/api/repairs/${technician ? "technician" : "customer"}/${user.id}`);
      setJobs(mine.data);
      if (technician) setOpen((await api.get("/api/repairs/unassigned")).data);
      setError("");
    } catch (e) {
      setError(message(e));
    }
  }, [user.id, technician]);

  useEffect(() => {
    load();
    const timer = setInterval(load, 15000);
    return () => clearInterval(timer);
  }, [load]);

  const alerts = jobs.filter((j) =>
    technician ? ["APPROVED", "REJECTED"].includes(j.status) : ["ESTIMATE_SENT", "READY_FOR_PICKUP"].includes(j.status));
  const section = (title, list, empty) => (
    <section>
      <h2>{title}</h2>
      {list.length === 0 && <p>{empty}</p>}
      {list.map((j) => <RepairCard key={j.id} repair={j} user={user} reload={load} />)}
    </section>
  );

  return (
    <div>
      {error && <p className="error">{error}</p>}
      <section>
        <h2>Notifications</h2>
        {alerts.length === 0 && <p>Nothing needs your attention.</p>}
        {alerts.map((j) => <p key={j.id}>Repair #{j.id}: {label(j.status)}</p>)}
      </section>
      {technician && section("Unassigned jobs", open, "No jobs are waiting.")}
      {section(technician ? "My assigned jobs" : "My repairs", jobs.filter((j) => !CLOSED.includes(j.status)), "No active repairs.")}
      {section("Repair history", jobs.filter((j) => CLOSED.includes(j.status)), "No finished repairs yet.")}
    </div>
  );
}

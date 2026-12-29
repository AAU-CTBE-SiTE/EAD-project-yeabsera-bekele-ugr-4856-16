import { useEffect, useState } from "react";
import api, { as, message } from "../api/repairs";
import "./workflow.css";

const STEPS = ["SUBMITTED", "UNDER_REVIEW", "ESTIMATE_SENT", "APPROVED", "IN_PROGRESS", "READY_FOR_PICKUP", "COMPLETED"];
const NEXT = {
  SUBMITTED: ["UNDER_REVIEW"],
  APPROVED: ["IN_PROGRESS"],
  IN_PROGRESS: ["WAITING_FOR_PARTS", "READY_FOR_PICKUP"],
  WAITING_FOR_PARTS: ["IN_PROGRESS"],
  READY_FOR_PICKUP: ["COMPLETED"],
};
export const label = (s) => s.toLowerCase().replaceAll("_", " ");

export default function RepairCard({ repair, user, reload }) {
  const [estimate, setEstimate] = useState(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState({ estimatedCost: "", description: "", estimatedDays: "" });
  const technician = user.role === "TECHNICIAN";
  const { id, status } = repair;
  const step = STEPS.indexOf(status === "WAITING_FOR_PARTS" ? "IN_PROGRESS" : status);

  useEffect(() => {
    if (["SUBMITTED", "UNDER_REVIEW", "CANCELLED"].includes(status)) return;
    api.get(`/api/repairs/${id}/estimates`).then((r) => setEstimate(r.data)).catch((e) => setError(message(e)));
  }, [id, status]);

  const run = async (request) => {
    setBusy(true);
    setError("");
    try {
      await request();
      await reload();
    } catch (e) {
      setError(message(e));
    } finally {
      setBusy(false);
    }
  };

  const send = (e) => {
    e.preventDefault();
    run(() => api.post(`/api/repairs/${id}/estimates`, form, as(user)));
  };
  const field = (name) => ({
    name, value: form[name], required: true,
    onChange: (e) => setForm({ ...form, [name]: e.target.value }),
  });

  return (
    <article className="job">
      <h3>{repair.brand} {repair.model} <small>#{id}</small></h3>
      <p>{repair.problemDescription}</p>
      <p className="status">{label(status)}</p>
      {step >= 0 && (
        <ol className="timeline">
          {STEPS.map((s, i) => <li key={s} className={i <= step ? "done" : ""}>{label(s)}</li>)}
        </ol>
      )}
      {estimate && (
        <p>Estimate: {estimate.estimatedCost}, {estimate.estimatedDays} day(s). {estimate.description}</p>
      )}
      {!technician && status === "ESTIMATE_SENT" && ["approve", "reject"].map((d) => (
        <button key={d} disabled={busy} onClick={() => run(() => api.put(`/api/repairs/${id}/estimates/${d}`, null, as(user)))}>
          {d === "approve" ? "Approve estimate" : "Reject estimate"}
        </button>
      ))}
      {technician && !repair.technicianId && (
        <button disabled={busy} onClick={() => run(() => api.patch(`/api/repairs/${id}/assign/${user.id}`))}>Take this job</button>
      )}
      {technician && repair.technicianId && (NEXT[status] || []).map((s) => (
        <button key={s} disabled={busy} onClick={() => run(() => api.patch(`/api/repairs/${id}/status/${s}`, null, as(user)))}>
          Mark {label(s)}
        </button>
      ))}
      {technician && status === "UNDER_REVIEW" && (
        <form onSubmit={send}>
          <label>Cost<input type="number" min="0.01" step="0.01" {...field("estimatedCost")} /></label>
          <label>Days<input type="number" min="1" {...field("estimatedDays")} /></label>
          <label>Work needed<textarea {...field("description")} /></label>
          <button disabled={busy}>Send estimate</button>
        </form>
      )}
      {error && <p className="error">{error}</p>}
    </article>
  );
}

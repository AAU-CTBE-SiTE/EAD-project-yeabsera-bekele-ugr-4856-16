import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import api, { message } from "../api/repairs";
import RepairCard, { label } from "../components/RepairCard";
import "./assistant.css";

const CHIPS = ["What is the status of my repairs?", "Do I have an estimate waiting?", "Show my repair history"];

export default function AssistantPage() {
  const { user } = useAuth();
  const [chat, setChat] = useState([]);
  const [text, setText] = useState("");
  const [busy, setBusy] = useState(false);
  const [health, setHealth] = useState(null);
  const [selected, setSelected] = useState(null);
  const last = [...chat].reverse().find((m) => m.calls);
  const home = user.role === "TECHNICIAN" ? "/technician" : "/customer";

  useEffect(() => {
    api.get("/api/ai/health").then((r) => setHealth(r.data)).catch(() => setHealth(null));
  }, []);

  const ask = async (question) => {
    if (!question.trim() || busy) return;
    setText("");
    setBusy(true);
    setChat((c) => [...c, { me: true, answer: question }]);
    try {
      const { data } = await api.post("/api/ai/ask", { message: question });
      setChat((c) => [...c, data]);
    } catch (e) {
      setChat((c) => [...c, { error: true, answer: message(e) }]);
    } finally {
      setBusy(false);
    }
  };

  const view = async (id) => {
    try {
      setSelected((await api.get(`/api/repairs/${id}`)).data);
    } catch (e) {
      setChat((c) => [...c, { error: true, answer: message(e) }]);
    }
  };

  return (
    <div className="ai">
      <nav>
        <strong>Mendly</strong>
        <Link to={home}>Dashboard</Link>
        <Link to="/assistant">AI Assistant</Link>
        <small>Signed in as {user.name} · {user.role}</small>
      </nav>
      <main>
        <header>
          <h1>AI Assistant</h1>
          <span className="pill">{health ? `ai-service UP · ${health.model} (Ollama)` : "ai-service unreachable"}</span>
        </header>
        {chat.map((m, i) => (
          <div key={i} className={m.me ? "bubble me" : m.error ? "bubble error" : "bubble"}>
            <p>{m.answer}</p>
            {m.repairs?.length > 0 && (
              <div className="scroll">
                <table>
                  <thead><tr><th>Repair</th><th>Device</th><th>Status</th><th></th></tr></thead>
                  <tbody>
                    {m.repairs.map((r) => (
                      <tr key={r.id}>
                        <td>#{r.id}</td><td>{r.brand} {r.model}</td><td>{label(r.status)}</td>
                        <td><button onClick={() => view(r.id)}>View repair</button></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            {m.calls && <small>{m.calls.length} tool calls · {(m.totalMs / 1000).toFixed(1)} s</small>}
          </div>
        ))}
        {busy && <p>Thinking...</p>}
        {selected && (
          <div>
            <button onClick={() => setSelected(null)}>Close</button>
            <RepairCard repair={selected} user={user} reload={() => view(selected.id)} />
          </div>
        )}
        <div>{CHIPS.map((c) => <button key={c} onClick={() => ask(c)}>{c}</button>)}</div>
        <form onSubmit={(e) => { e.preventDefault(); ask(text); }}>
          <input aria-label="Question" placeholder="Ask about your repairs or estimates..." value={text} onChange={(e) => setText(e.target.value)} />
          <button disabled={busy}>Send</button>
        </form>
      </main>
      <aside>
        <h2>How this answer was produced</h2>
        {!last && <p>Ask a question to see the tool calls.</p>}
        {last?.calls.map((c, i) => (
          <div key={i} className="call">
            <b>{c.tool}</b><div>{c.arguments}</div><small>{c.service} · {c.result} · {c.ms} ms</small>
          </div>
        ))}
        {last && <p>Model: {last.model}<br />Endpoint: POST /api/ai/ask<br />Total: {last.totalMs} ms<br />Trace ID: {last.traceId}</p>}
        <p className="call">Tools run with your forwarded JWT, so the model only sees your own data.</p>
      </aside>
    </div>
  );
}

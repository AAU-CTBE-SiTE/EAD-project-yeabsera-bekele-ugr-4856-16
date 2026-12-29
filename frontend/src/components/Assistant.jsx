import { useState } from "react";
import { useAuth } from "../auth/AuthContext";
import repairs, { message } from "../api/repairs";

export default function Assistant() {
  const { token } = useAuth();
  const [text, setText] = useState("");
  const [chat, setChat] = useState([]);
  const [busy, setBusy] = useState(false);

  const ask = async (e) => {
    e.preventDefault();
    const question = text.trim();
    if (!question) return;
    setText("");
    setBusy(true);
    setChat((c) => [...c, `You: ${question}`]);
    try {
      const { data } = await repairs.post("/api/assistant", { message: question },
        { headers: { Authorization: `Bearer ${token}` } });
      setChat((c) => [...c, `Assistant: ${data.answer}`]);
    } catch (error) {
      setChat((c) => [...c, message(error)]);
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="job">
      <h2>Repair assistant</h2>
      {chat.map((line, i) => <p key={i} style={{ whiteSpace: "pre-wrap" }}>{line}</p>)}
      <form onSubmit={ask}>
        <label htmlFor="question">Ask about your repairs</label>
        <input id="question" value={text} onChange={(e) => setText(e.target.value)} />
        <button disabled={busy}>{busy ? "Thinking..." : "Ask"}</button>
      </form>
    </section>
  );
}

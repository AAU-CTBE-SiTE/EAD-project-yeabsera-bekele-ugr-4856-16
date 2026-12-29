import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/repairs";
import { useAuth } from "../auth/AuthContext";

export default function RepairRequest() {
  const navigate = useNavigate();
  const { user } = useAuth();

  const [form, setForm] = useState({
    category: "PHONE",
    brand: "",
    model: "",
    problemDescription: "",
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      await api.post("/api/repairs", { ...form, customerId: user.id });
      navigate("/customer");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Could not submit repair request."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h1>Submit a Repair Request</h1>
      <p>Tell us about your device and the problem you're experiencing.</p>

      {error && <p className="error">{error}</p>}

      <form onSubmit={handleSubmit}>
        <label>Device Type</label>
        <select
          name="category"
          value={form.category}
          onChange={handleChange}
        >
          <option value="PHONE">Phone</option>
          <option value="LAPTOP">Laptop</option>
          <option value="TABLET">Tablet</option>
          <option value="OTHER">Other Electronics</option>
        </select>

        <label>Brand</label>
        <input name="brand" value={form.brand} onChange={handleChange} required />

        <label>Device Model</label>
        <input
          name="model"
          placeholder="e.g. Samsung Galaxy S23"
          value={form.model}
          onChange={handleChange}
          required
        />

        <label>Describe the Problem</label>
        <textarea
          name="problemDescription"
          placeholder="Explain what happened to your device..."
          value={form.problemDescription}
          onChange={handleChange}
          rows="5"
          required
        />

        <button disabled={loading}>
          {loading ? "Submitting..." : "Submit Repair Request"}
        </button>
      </form>
    </div>
  );
}
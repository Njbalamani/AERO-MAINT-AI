import React, { useEffect, useState } from "react";
import { predictions as api, aircraft } from "../api/client";

function badge(s){ const v=(s||"").toUpperCase(); if(v==="CRITICAL"||v==="HIGH") return "badge b-red"; if(v==="MEDIUM") return "badge b-amber"; return "badge b-green"; }

export default function PredictionsPage() {
  const [rows, setRows] = useState([]);
  const [fleet, setFleet] = useState([]);
  const [aircraftId, setAircraftId] = useState("");
  const [msg, setMsg] = useState("");
  const [err, setErr] = useState("");
  const load = () => api.list({}).then(setRows).catch(e=>setErr(e?.response?.data?.message||"Failed to load predictions"));
  useEffect(()=>{ load(); aircraft.list().then(setFleet).catch(()=>{}); }, []);

  async function generate() {
    setErr(""); setMsg("");
    try {
      const res = await api.generate(aircraftId ? { aircraftId: Number(aircraftId) } : {});
      const n = Array.isArray(res) ? res.length : (res?.predictions?.length || 0);
      setMsg(`Generated ${n} prediction(s). Review before taking maintenance action.`);
      load();
    } catch(e) { setErr(e?.response?.data?.message || "Prediction generation failed (ML service may be offline; backend handles this gracefully)."); }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h2 style={{margin:0}}>Predictive Maintenance (Decision Support)</h2>
          <p>RUL/failure-risk indicators derived from health readings and the ML service. Outputs are advisory only — they do not authorize maintenance or certify airworthiness.</p>
        </div>
        <div className="filters">
          <select value={aircraftId} onChange={e=>setAircraftId(e.target.value)}>
            <option value="">All aircraft</option>
            {fleet.map(a => <option key={a.id} value={a.id}>{a.registration}</option>)}
          </select>
          <button className="btn-primary" onClick={generate}>Run prediction</button>
        </div>
      </div>
      {msg && <div className="notice">{msg}</div>}
      {err && <div className="error-box">{err}</div>}
      <div className="card">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Aircraft</th><th>Component</th><th>RUL (hours)</th><th>Failure Prob.</th><th>Confidence</th><th>Severity</th><th>Recommendation</th><th>Created</th></tr></thead>
            <tbody>
              {rows.map(p => (
                <tr key={p.id}>
                  <td style={{fontWeight:600}}>{p.aircraftRegistration || "-"}</td>
                  <td style={{fontFamily:"monospace"}}>{p.componentPartNumber || "Aircraft-level"}</td>
                  <td>{p.rulHours != null ? Number(p.rulHours).toFixed(1) : "-"}</td>
                  <td>{p.failureProbability != null ? (Number(p.failureProbability)*100).toFixed(1) + "%" : "-"}</td>
                  <td>{p.confidence != null ? (Number(p.confidence)*100).toFixed(0) + "%" : "-"}</td>
                  <td><span className={badge(p.severity)}>{p.severity}</span></td>
                  <td style={{maxWidth:360}}>{p.recommendedAction || "-"}</td>
                  <td className="muted">{p.createdAt ? new Date(p.createdAt).toLocaleString() : "-"}</td>
                </tr>
              ))}
              {!rows.length && <tr><td colSpan="8" className="empty">No predictions yet. Run a prediction to generate advisory indicators.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

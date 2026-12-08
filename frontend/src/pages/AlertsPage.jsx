import React, { useEffect, useState } from "react";
import { alerts as api } from "../api/client";

function badge(s) {
  const v=(s||"").toUpperCase();
  if (["CRITICAL","HIGH"].includes(v)) return "badge b-red";
  if (["MEDIUM","ACKNOWLEDGED"].includes(v)) return "badge b-amber";
  if (["LOW","RESOLVED","CLOSED"].includes(v)) return "badge b-green";
  if (["OPEN"].includes(v)) return "badge b-blue";
  return "badge b-gray";
}

export default function AlertsPage() {
  const [rows, setRows] = useState([]);
  const [status, setStatus] = useState("");
  const [err, setErr] = useState("");
  const load = () => api.list({ status: status || undefined }).then(setRows).catch(e=>setErr(e?.response?.data?.message||"Failed to load alerts"));
  useEffect(()=>{ load(); }, []); // eslint-disable-line

  async function act(id, fn) {
    setErr("");
    try { await fn(id); await load(); } catch(e){ setErr(e?.response?.data?.message || "Action failed."); }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h2 style={{margin:0}}>Alerts & Notifications</h2>
          <p>Operational and predictive alerts generated from health signals and maintenance rules. Alerts support acknowledgement and resolution for auditability.</p>
        </div>
        <div className="filters">
          <select value={status} onChange={e=>setStatus(e.target.value)}>
            <option value="">All statuses</option>
            <option>OPEN</option><option>ACKNOWLEDGED</option><option>RESOLVED</option><option>CLOSED</option>
          </select>
          <button className="btn-ghost" onClick={load}>Filter</button>
        </div>
      </div>
      {err && <div className="error-box">{err}</div>}
      <div className="card">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Severity</th><th>Status</th><th>Type</th><th>Aircraft</th><th>Message</th><th>Created</th><th>Actions</th></tr></thead>
            <tbody>
              {rows.map(a => (
                <tr key={a.id}>
                  <td><span className={badge(a.severity)}>{a.severity}</span></td>
                  <td><span className={badge(a.status)}>{a.status}</span></td>
                  <td className="muted">{a.alertType}</td>
                  <td style={{fontWeight:600}}>{a.aircraftRegistration || "-"}</td>
                  <td>{a.message}</td>
                  <td className="muted">{a.createdAt ? new Date(a.createdAt).toLocaleString() : "-"}</td>
                  <td style={{whiteSpace:"nowrap"}}>
                    {a.status === "OPEN" && <button className="btn-ghost btn-sm" onClick={()=>act(a.id, api.ack)}>Acknowledge</button>}{" "}
                    {(a.status === "OPEN" || a.status === "ACKNOWLEDGED") && <button className="btn-ghost btn-sm" onClick={()=>act(a.id, api.resolve)}>Resolve</button>}
                  </td>
                </tr>
              ))}
              {!rows.length && <tr><td colSpan="7" className="empty">No alerts.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

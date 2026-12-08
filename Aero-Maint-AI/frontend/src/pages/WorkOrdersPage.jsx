import React, { useEffect, useState } from "react";
import { workOrders as api } from "../api/client";

function badge(status) {
  const s = (status||"").toUpperCase();
  if (["COMPLETED"].includes(s)) return "badge b-green";
  if (["IN_PROGRESS","ASSIGNED","OPEN","AWAITING_APPROVAL","ON_HOLD"].includes(s)) return "badge b-amber";
  if (["CANCELLED","OVERDUE"].includes(s)) return "badge b-red";
  return "badge b-gray";
}
function pbadge(p) {
  const s=(p||"").toUpperCase();
  if (s==="CRITICAL"||s==="HIGH") return "badge b-red";
  if (s==="MEDIUM") return "badge b-amber";
  return "badge b-blue";
}

export default function WorkOrdersPage() {
  const [rows, setRows] = useState([]);
  const [status, setStatus] = useState("");
  const [q, setQ] = useState("");
  const [err, setErr] = useState("");
  const [busy, setBusy] = useState(null);
  const load = () => api.list({ status: status || undefined, search: q || undefined }).then(setRows).catch(e=>setErr(e?.response?.data?.message||"Failed to load work orders"));
  useEffect(() => { load(); }, []); // eslint-disable-line

  async function advance(wo) {
    const next = { OPEN:"IN_PROGRESS", ASSIGNED:"IN_PROGRESS", IN_PROGRESS:"AWAITING_APPROVAL", AWAITING_APPROVAL:"COMPLETED", ON_HOLD:"IN_PROGRESS" }[wo.status];
    if (!next) return;
    setBusy(wo.id); setErr("");
    try { await api.updateStatus(wo.id, { status: next }); await load(); }
    catch(e){ setErr(e?.response?.data?.message || "Status update failed (check role/transition rules)."); }
    finally { setBusy(null); }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h2 style={{margin:0}}>Work Orders</h2>
          <p>Track maintenance execution, assignment, and approval. Status transitions are enforced by the backend (e.g., completion requires manager/inspector role and all tasks done).</p>
        </div>
        <div className="filters">
          <input placeholder="Search WO / aircraft / title" value={q} onChange={e=>setQ(e.target.value)} />
          <select value={status} onChange={e=>setStatus(e.target.value)}>
            <option value="">All statuses</option>
            {["OPEN","ASSIGNED","IN_PROGRESS","ON_HOLD","AWAITING_APPROVAL","COMPLETED","CANCELLED"].map(s=><option key={s}>{s}</option>)}
          </select>
          <button className="btn-ghost" onClick={load}>Filter</button>
        </div>
      </div>
      {err && <div className="error-box">{err}</div>}
      <div className="card">
        <div className="table-wrap">
          <table>
            <thead><tr><th>WO #</th><th>Aircraft</th><th>Title</th><th>Type</th><th>Priority</th><th>Due</th><th>Progress</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>
              {rows.map(w => {
                const next = { OPEN:"Start", ASSIGNED:"Start", IN_PROGRESS:"Send for approval", AWAITING_APPROVAL:"Approve/Complete", ON_HOLD:"Resume" }[w.status];
                return (
                  <tr key={w.id}>
                    <td style={{fontFamily:"monospace"}}>{w.workOrderNumber}</td>
                    <td style={{fontWeight:600}}>{w.aircraftRegistration}</td>
                    <td>{w.title}</td>
                    <td><span className="muted">{w.type}</span></td>
                    <td><span className={pbadge(w.priority)}>{w.priority}</span></td>
                    <td>{w.dueDate || "-"}</td>
                    <td>{w.taskProgressPercent ?? 0}%</td>
                    <td><span className={badge(w.status)}>{w.status}</span></td>
                    <td>{next ? <button className="btn-ghost btn-sm" disabled={busy===w.id} onClick={()=>advance(w)}>{busy===w.id?"...":next}</button> : <span className="muted">—</span>}</td>
                  </tr>
                );
              })}
              {!rows.length && <tr><td colSpan="9" className="empty">No work orders found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

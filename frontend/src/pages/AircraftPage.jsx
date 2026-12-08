import React, { useEffect, useState } from "react";
import { aircraft as api } from "../api/client";

function badge(status) {
  const s = (status||"").toUpperCase();
  if (s==="IN_SERVICE") return "badge b-green";
  if (s==="MAINTENANCE"||s==="STORED") return "badge b-amber";
  if (s==="AOG"||s==="RETIRED") return "badge b-red";
  return "badge b-gray";
}

export default function AircraftPage() {
  const [rows, setRows] = useState([]);
  const [q, setQ] = useState("");
  const [status, setStatus] = useState("");
  const [err, setErr] = useState("");
  const load = () => api.list({ search: q || undefined, status: status || undefined }).then(setRows).catch(e=>setErr(e?.response?.data?.message||"Failed to load fleet"));
  useEffect(() => { load(); }, []); // eslint-disable-line

  return (
    <>
      <div className="page-head">
        <div>
          <h2 style={{margin:0}}>Fleet & Aircraft</h2>
          <p>Registered aircraft, utilization, and current maintenance status. Data shown is from the system of record (seeded demo data in this environment).</p>
        </div>
        <div className="filters">
          <input placeholder="Search registration / serial" value={q} onChange={e=>setQ(e.target.value)} />
          <select value={status} onChange={e=>setStatus(e.target.value)}>
            <option value="">All statuses</option>
            <option>IN_SERVICE</option><option>MAINTENANCE</option><option>AOG</option><option>STORED</option><option>RETIRED</option>
          </select>
          <button className="btn-ghost" onClick={load}>Filter</button>
        </div>
      </div>
      {err && <div className="error-box">{err}</div>}
      <div className="card">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Registration</th><th>Model</th><th>Serial</th><th>Status</th><th>Flight Hours</th><th>Cycles</th><th>Base</th><th>Next Due</th><th>Open WOs</th><th>Health</th></tr></thead>
            <tbody>
              {rows.map(a => (
                <tr key={a.id}>
                  <td style={{fontWeight:650}}>{a.registration}</td>
                  <td>{a.model?.manufacturer} {a.model?.modelName}</td>
                  <td style={{fontFamily:"monospace", fontSize:12}}>{a.serialNumber}</td>
                  <td><span className={badge(a.status)}>{a.status}</span></td>
                  <td>{Number(a.flightHours).toFixed(1)}</td>
                  <td>{a.flightCycles}</td>
                  <td>{a.baseLocation || "-"}</td>
                  <td>{a.nextDueDate || "-"}</td>
                  <td>{a.openWorkOrders}</td>
                  <td>{a.healthScore != null ? Number(a.healthScore).toFixed(1) : <span className="muted">N/A</span>}</td>
                </tr>
              ))}
              {!rows.length && <tr><td colSpan="10" className="empty">No aircraft found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

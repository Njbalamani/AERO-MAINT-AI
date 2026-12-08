import React, { useEffect, useState } from "react";
import { dashboard } from "../api/client";
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, BarChart, Bar } from "recharts";

function Kpi({ label, value, sub, tone="" }) {
  return (
    <div className={`card kpi ${tone}`}>
      <div className="label">{label}</div>
      <div className="value">{value}</div>
      {sub && <div className="sub">{sub}</div>}
    </div>
  );
}
function badge(status) {
  const s = (status||"").toUpperCase();
  if (["IN_SERVICE","COMPLETED","RESOLVED","CLOSED","LOW"].includes(s)) return "badge b-green";
  if (["MAINTENANCE","IN_PROGRESS","ASSIGNED","ACKNOWLEDGED","MEDIUM","OPEN"].includes(s)) return "badge b-amber";
  if (["AOG","CRITICAL","HIGH","OVERDUE","CANCELLED"].includes(s)) return "badge b-red";
  if (["SCHEDULED","PLANNED"].includes(s)) return "badge b-blue";
  return "badge b-gray";
}

export default function DashboardPage() {
  const [d, setD] = useState(null);
  const [err, setErr] = useState("");
  useEffect(() => { dashboard.get().then(setD).catch(e => setErr(e?.response?.data?.message || "Failed to load dashboard")); }, []);
  if (err) return <div className="error-box">{err}</div>;
  if (!d) return <div className="muted">Loading dashboard...</div>;

  return (
    <>
      <div className="disclaimer">
        <strong>Decision-support notice:</strong> {d.dataDisclaimer}
      </div>

      <div className="grid-kpi">
        <Kpi label="Total Aircraft" value={d.totalAircraft} sub={`${d.operationalAircraft} in service`} tone="good" />
        <Kpi label="In Maintenance / AOG" value={d.aircraftInMaintenance} sub="Requires operational attention" tone={d.aircraftInMaintenance>0?"warn":"good"} />
        <Kpi label="Open Work Orders" value={d.openWorkOrders} sub="Active maintenance workload" />
        <Kpi label="Overdue Items" value={d.overdueInspections + d.overdueSchedules} sub={`${d.overdueInspections} inspections, ${d.overdueSchedules} schedules`} tone={(d.overdueInspections+d.overdueSchedules)>0?"bad":"good"} />
        <Kpi label="Open Alerts" value={d.openAlerts} sub={`${d.criticalAlerts} critical`} tone={d.criticalAlerts>0?"bad":d.openAlerts>0?"warn":"good"} />
        <Kpi label="Fleet Avg Health" value={d.fleetAverageHealth ? d.fleetAverageHealth.toFixed(1) : "N/A"} sub="Component health score (0-100)" tone={d.fleetAverageHealth>=80?"good":d.fleetAverageHealth>=60?"warn":"bad"} />
      </div>

      <div className="grid-2">
        <div className="card">
          <h3>Flight Hours Trend (6 months)</h3>
          <div style={{width:"100%", height:280}}>
            <ResponsiveContainer>
              <AreaChart data={d.flightHoursTrend}>
                <defs><linearGradient id="g1" x1="0" y1="0" x2="0" y2="1"><stop offset="5%" stopColor="#4da3ff" stopOpacity={0.5}/><stop offset="95%" stopColor="#4da3ff" stopOpacity={0}/></linearGradient></defs>
                <CartesianGrid stroke="#22324f" strokeDasharray="3 3" />
                <XAxis dataKey="label" stroke="#7f93b2" fontSize={12} />
                <YAxis stroke="#7f93b2" fontSize={12} />
                <Tooltip contentStyle={{background:"#121c31", border:"1px solid #2a3a5a", color:"#e8eef9"}} />
                <Area type="monotone" dataKey="value" stroke="#4da3ff" fill="url(#g1)" name="Flight hours" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div className="card">
          <h3>Work Orders / Month</h3>
          <div style={{width:"100%", height:280}}>
            <ResponsiveContainer>
              <BarChart data={d.workOrderTrend}>
                <CartesianGrid stroke="#22324f" strokeDasharray="3 3" />
                <XAxis dataKey="label" stroke="#7f93b2" fontSize={12} />
                <YAxis stroke="#7f93b2" fontSize={12} allowDecimals={false} />
                <Tooltip contentStyle={{background:"#121c31", border:"1px solid #2a3a5a", color:"#e8eef9"}} />
                <Bar dataKey="value" fill="#3dd6a3" radius={[6,6,0,0]} name="Work orders" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="grid-2e">
        <div className="card">
          <h3>Recent Work Orders</h3>
          <div className="table-wrap">
            <table>
              <thead><tr><th>WO #</th><th>Aircraft</th><th>Title</th><th>Priority</th><th>Status</th></tr></thead>
              <tbody>
                {d.recentWorkOrders?.length ? d.recentWorkOrders.map(w => (
                  <tr key={w.id}>
                    <td style={{fontFamily:"monospace"}}>{w.workOrderNumber}</td>
                    <td>{w.registration}</td>
                    <td>{w.title}</td>
                    <td><span className={badge(w.priority)}>{w.priority}</span></td>
                    <td><span className={badge(w.status)}>{w.status}</span></td>
                  </tr>
                )) : <tr><td colSpan="5" className="empty">No work orders yet.</td></tr>}
              </tbody>
            </table>
          </div>
        </div>
        <div className="card">
          <h3>Predictive Alerts (High/Critical)</h3>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Aircraft</th><th>Component</th><th>RUL (hrs)</th><th>Severity</th></tr></thead>
              <tbody>
                {d.predictiveAlerts?.length ? d.predictiveAlerts.map(p => (
                  <tr key={p.id}>
                    <td>{p.registration || "-"}</td>
                    <td style={{fontFamily:"monospace"}}>{p.component || "-"}</td>
                    <td>{p.rulHours != null ? Number(p.rulHours).toFixed(1) : "-"}</td>
                    <td><span className={badge(p.severity)}>{p.severity}</span></td>
                  </tr>
                )) : <tr><td colSpan="4" className="empty">No high-severity predictions.</td></tr>}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div className="card">
        <h3>Fleet Snapshot</h3>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Registration</th><th>Model</th><th>Status</th><th>Flight Hours</th><th>Cycles</th><th>Health Score</th></tr></thead>
            <tbody>
              {d.fleetSnapshot?.map(a => (
                <tr key={a.id}>
                  <td style={{fontWeight:600}}>{a.registration}</td>
                  <td>{a.modelName}</td>
                  <td><span className={badge(a.status)}>{a.status}</span></td>
                  <td>{Number(a.flightHours).toFixed(1)}</td>
                  <td>{a.flightCycles}</td>
                  <td>{a.healthScore != null ? <span className={badge(a.healthScore>=80?"LOW":a.healthScore>=60?"MEDIUM":"HIGH")}>{Number(a.healthScore).toFixed(1)}</span> : <span className="muted">N/A</span>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

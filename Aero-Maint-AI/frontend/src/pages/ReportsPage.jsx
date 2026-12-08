import React, { useEffect, useState } from "react";
import { reports, system } from "../api/client";

function download(url) {
  // attach token via fetch -> blob so auth header works
  const token = localStorage.getItem("aeromaint_token");
  fetch(url, { headers: token ? { Authorization: `Bearer ${token}` } : {} })
    .then(async r => {
      if (!r.ok) throw new Error("Download failed (" + r.status + ")");
      const blob = await r.blob();
      const name = (r.headers.get("content-disposition") || "").split("filename=\"")[1]?.replace("\"","") || "report.csv";
      const a = document.createElement("a");
      a.href = URL.createObjectURL(blob); a.download = name; a.click(); URL.revokeObjectURL(a.href);
    }).catch(e => alert(e.message));
}

export default function ReportsPage() {
  const [info, setInfo] = useState(null);
  useEffect(()=>{ system.info().then(setInfo).catch(()=>{}); }, []);

  const cards = [
    { title: "Fleet Report (CSV)", desc: "Aircraft registry, status, utilization, and next-due dates.", url: reports.fleetUrl() },
    { title: "Work Orders Report (CSV)", desc: "All work orders with status, priority, costs, and timestamps.", url: reports.workOrdersUrl() },
    { title: "Predictive Maintenance Report (CSV)", desc: "Model outputs / RUL indicators with severity and confidence (advisory).", url: reports.predictionsUrl() },
    { title: "Inventory Report (CSV)", desc: "Spare parts stock levels, minimums, and below-minimum flags.", url: reports.inventoryUrl() },
  ];

  return (
    <>
      <div className="page-head">
        <div>
          <h2 style={{margin:0}}>Reports & Exports</h2>
          <p>Export operational data for maintenance review and record-keeping. Exports reflect current database records.</p>
        </div>
      </div>

      <div className="grid-2e">
        {cards.map(c => (
          <div className="card" key={c.title}>
            <h3 style={{marginBottom:6}}>{c.title}</h3>
            <p className="muted" style={{marginTop:0, fontSize:13, lineHeight:1.6}}>{c.desc}</p>
            <button className="btn-primary btn-sm" onClick={()=>download(c.url)}>Download CSV</button>
          </div>
        ))}
      </div>

      <div className="card">
        <h3>System / Compliance Notice</h3>
        <div className="disclaimer" style={{marginTop:8}}>
          <div><strong>Application:</strong> {info?.application || "AeroMaint AI"} v{info?.version || "1.0.0"}</div>
          <div style={{marginTop:8}}><strong>Signed in as:</strong> {info?.signedInAs || "-"} ({info?.role || "-"})</div>
          <div style={{marginTop:8}}><strong>ML service:</strong> {info?.mlService?.status || "unknown"} {info?.mlService?.detail ? `- ${info.mlService.detail}` : ""}</div>
          <div style={{marginTop:10}}>{info?.disclaimer || "AeroMaint AI is a maintenance decision-support platform. It does not authorize airworthiness or replace certified maintenance personnel."}</div>
          <div style={{marginTop:8}}>{info?.dataDisclaimer || "Development data is simulated/imported. Real sensor integration requires a certified data source."}</div>
        </div>
      </div>
    </>
  );
}

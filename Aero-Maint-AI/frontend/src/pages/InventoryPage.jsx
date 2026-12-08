import React, { useEffect, useState } from "react";
import { inventory as api } from "../api/client";

export default function InventoryPage() {
  const [rows, setRows] = useState([]);
  const [err, setErr] = useState("");
  useEffect(()=>{ api.parts().then(setRows).catch(e=>setErr(e?.response?.data?.message||"Failed to load inventory")); }, []);
  return (
    <>
      <div className="page-head">
        <div>
          <h2 style={{margin:0}}>Spare Parts Inventory</h2>
          <p>Stock levels, minimum thresholds, and reorder signals. Items below minimum are flagged for procurement review.</p>
        </div>
      </div>
      {err && <div className="error-box">{err}</div>}
      <div className="card">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Part #</th><th>Name</th><th>Category</th><th>Location</th><th>On Hand</th><th>Min</th><th>Unit Cost</th><th>Lead Time</th><th>Status</th></tr></thead>
            <tbody>
              {rows.map(p => {
                const below = p.minimumStock != null && p.quantityOnHand <= p.minimumStock;
                return (
                  <tr key={p.id}>
                    <td style={{fontFamily:"monospace"}}>{p.partNumber}</td>
                    <td style={{fontWeight:600}}>{p.name}</td>
                    <td className="muted">{p.category}</td>
                    <td>{p.location || "-"}</td>
                    <td>{p.quantityOnHand}</td>
                    <td>{p.minimumStock ?? "-"}</td>
                    <td>{p.unitCost != null ? `$${Number(p.unitCost).toFixed(2)}` : "-"}</td>
                    <td>{p.leadTimeDays != null ? `${p.leadTimeDays} d` : "-"}</td>
                    <td>{below ? <span className="badge b-red">BELOW MIN</span> : <span className="badge b-green">OK</span>}</td>
                  </tr>
                );
              })}
              {!rows.length && <tr><td colSpan="9" className="empty">No parts found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

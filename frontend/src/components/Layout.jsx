import React from "react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import { LayoutDashboard, Plane, Wrench, Bell, BrainCircuit, Package, FileBarChart2, LogOut, ShieldCheck } from "lucide-react";
import { useAuth } from "../App";

const nav = [
  { to: "/", label: "Dashboard", icon: LayoutDashboard, end: true },
  { to: "/aircraft", label: "Fleet", icon: Plane },
  { to: "/work-orders", label: "Work Orders", icon: Wrench },
  { to: "/alerts", label: "Alerts", icon: Bell },
  { to: "/predictions", label: "Predictive AI", icon: BrainCircuit },
  { to: "/inventory", label: "Inventory", icon: Package },
  { to: "/reports", label: "Reports", icon: FileBarChart2 },
];

const titles = {
  "/": "Operations Dashboard",
  "/aircraft": "Fleet & Aircraft",
  "/work-orders": "Work Orders",
  "/alerts": "Alerts & Notifications",
  "/predictions": "Predictive Maintenance (Decision Support)",
  "/inventory": "Spare Parts Inventory",
  "/reports": "Reports & Exports",
};

export default function Layout() {
  const { user, logout } = useAuth();
  const loc = useLocation();
  const title = titles[loc.pathname] || "AeroMaint AI";
  const initials = (user?.fullName || user?.username || "U").split(" ").map(s => s[0]).slice(0,2).join("").toUpperCase();

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">A</div>
          <div>
            <h1>AeroMaint AI</h1>
            <small>Aviation MRO Decision Support</small>
          </div>
        </div>
        {nav.map(({ to, label, icon: Icon, end }) => (
          <NavLink key={to} to={to} end={end} className={({isActive}) => "nav-item" + (isActive ? " active" : "")}>
            <Icon size={18} /><span>{label}</span>
          </NavLink>
        ))}
        <div className="sidebar-foot">
          <div style={{display:"flex", gap:8, alignItems:"flex-start"}}>
            <ShieldCheck size={16} style={{marginTop:2, color:"#7fb3ff"}} />
            <span>Decision support only. Not an airworthiness certification system.</span>
          </div>
        </div>
      </aside>
      <div className="main">
        <header className="topbar">
          <div className="title">{title}</div>
          <div className="right">
            <span className="pill">{user?.organizationName || "Organization"}</span>
            <div className="userbox">
              <div className="avatar">{initials}</div>
              <div className="meta">
                <div className="name">{user?.fullName || user?.username}</div>
                <div className="role">{(user?.role || "").replaceAll("_"," ")}</div>
              </div>
            </div>
            <button className="btn-ghost" onClick={logout} title="Sign out"><LogOut size={16} /></button>
          </div>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

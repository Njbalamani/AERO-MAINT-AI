import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { auth, setSession } from "../api/client";
import { useAuth } from "../App";

export default function LoginPage() {
  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("Admin@12345");
  const [err, setErr] = useState("");
  const [loading, setLoading] = useState(false);
  const nav = useNavigate();
  const { login } = useAuth();

  async function submit(e) {
    e.preventDefault();
    setErr(""); setLoading(true);
    try {
      const res = await auth.login({ username, password });
      setSession(res);
      login(res.user);
      nav("/", { replace: true });
    } catch (ex) {
      setErr(ex?.response?.data?.message || "Sign-in failed. Check credentials and backend status.");
    } finally { setLoading(false); }
  }

  return (
    <div className="login-wrap">
      <div className="login-card">
        <div className="login-brand">
          <div className="brand-mark">A</div>
          <h1>AeroMaint AI</h1>
        </div>
        <p className="sub">Aviation maintenance, fleet health monitoring, and predictive decision support — in one secure workspace.</p>
        {err && <div className="error-box">{err}</div>}
        <form onSubmit={submit}>
          <div className="field">
            <label>Username</label>
            <input value={username} onChange={e=>setUsername(e.target.value)} autoComplete="username" required />
          </div>
          <div className="field">
            <label>Password</label>
            <input type="password" value={password} onChange={e=>setPassword(e.target.value)} autoComplete="current-password" required />
          </div>
          <button className="btn-primary" style={{width:"100%", marginTop:6}} disabled={loading}>
            {loading ? "Signing in..." : "Sign in"}
          </button>
        </form>
        <div className="demo-creds">
          <strong style={{color:"#d7e6fb"}}>Demo accounts (seeded)</strong><br/>
          Admin: <code>admin / Admin@12345</code><br/>
          Manager: <code>manager / Manager@12345</code><br/>
          Technician: <code>technician / Technician@12345</code>
        </div>
        <div className="notice" style={{marginTop:16}}>
          This system provides maintenance decision support only. It does not certify airworthiness or replace approved maintenance procedures.
        </div>
      </div>
    </div>
  );
}

import React, { createContext, useContext, useState } from "react";
import { BrowserRouter, Routes, Route, Navigate, useLocation } from "react-router-dom";
import Layout from "./components/Layout";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import AircraftPage from "./pages/AircraftPage";
import WorkOrdersPage from "./pages/WorkOrdersPage";
import AlertsPage from "./pages/AlertsPage";
import PredictionsPage from "./pages/PredictionsPage";
import InventoryPage from "./pages/InventoryPage";
import ReportsPage from "./pages/ReportsPage";
import { getUser, clearSession } from "./api/client";

const AuthCtx = createContext(null);
export function useAuth() { return useContext(AuthCtx); }

function Protected({ children }) {
  const { user } = useAuth();
  const loc = useLocation();
  if (!user) return <Navigate to="/login" state={{ from: loc }} replace />;
  return children;
}

export default function App() {
  const [user, setUser] = useState(getUser());
  const login = (u) => setUser(u);
  const logout = () => { clearSession(); setUser(null); };

  return (
    <AuthCtx.Provider value={{ user, login, logout }}>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={user ? <Navigate to="/" replace /> : <LoginPage />} />
          <Route path="/" element={<Protected><Layout /></Protected>}>
            <Route index element={<DashboardPage />} />
            <Route path="aircraft" element={<AircraftPage />} />
            <Route path="work-orders" element={<WorkOrdersPage />} />
            <Route path="alerts" element={<AlertsPage />} />
            <Route path="predictions" element={<PredictionsPage />} />
            <Route path="inventory" element={<InventoryPage />} />
            <Route path="reports" element={<ReportsPage />} />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthCtx.Provider>
  );
}

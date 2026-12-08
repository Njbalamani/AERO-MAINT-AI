import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Backend default is 8080 (.env.example). Local .env in this workspace uses 8081.
const target = process.env.VITE_API_PROXY || "http://localhost:8081";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": target,
      "/ws": { target, ws: true }
    }
  }
});

import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// The React app runs on http://localhost:5173 (must match app.cors.allowed-origins in the backend)
export default defineConfig({
  plugins: [react()],
  server: { port: 5173 },
});

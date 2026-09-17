import { defineConfig } from "vite";
import react, { reactCompilerPreset } from "@vitejs/plugin-react";
import babel from "@rolldown/plugin-babel";
import tailwindcss from "@tailwindcss/vite";
import { keycloakify } from "keycloakify/vite-plugin";

// https://vite.dev/config/
export default defineConfig({
  // Load .env from monorepo root if present
  envDir: "../../",
  // added server so i can share the project on the same network
  server: {
    host: true,
    allowedHosts: true, //for sharing with cloudflare
  },
  build: {
    chunkSizeWarningLimit: 700, // Increase to 700KB
  },
  plugins: [
    react(),
    tailwindcss(),
    babel({ presets: [reactCompilerPreset()] }),
    keycloakify({
      accountThemeImplementation: "none",
    }),
  ],
});

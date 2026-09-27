import { defineConfig } from "kubb/config";
import { pluginTs } from "@kubb/plugin-ts";
import { adapterOas } from "@kubb/adapter-oas";
import { pluginZod } from "@kubb/plugin-zod";
import { loadEnv } from "vite";

const env = loadEnv("development", process.cwd(), "");
const backendUrl = `${env.VITE_API_URL}/v3/api-docs`;

export default defineConfig({
  root: ".",
  input: backendUrl,
  output: { path: "./src/generated/api", clean: true },
  adapter: adapterOas(),
  plugins: [pluginTs(), pluginZod()],
});

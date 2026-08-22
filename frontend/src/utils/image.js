const API_BASE = (import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api").replace(/\/$/, "");
const SERVER_BASE = API_BASE.replace(/\/api$/, "");

export function resolveImageUrl(value, fallback) {
  if (!value || typeof value !== "string") return fallback;
  const raw = value.trim();
  if (!raw) return fallback;
  if (raw.startsWith("data:") || raw.startsWith("blob:")) return raw;
  if (/^https?:\/\//i.test(raw)) return raw;
  if (raw.startsWith("/images/")) return raw;
  if (raw.startsWith("/")) return `${SERVER_BASE}${raw}`;
  if (raw.startsWith("images/")) return `/${raw}`;
  return `${SERVER_BASE}/${raw.replace(/^\/+/, "")}`;
}

export function withImageFallback(event, fallback) {
  const image = event.currentTarget;
  if (image.dataset.fallbackApplied === "true") return;
  image.dataset.fallbackApplied = "true";
  image.src = fallback;
}
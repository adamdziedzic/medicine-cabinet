import wretch from "wretch";

/**
 * Pre-configured wretch instance with session cookie support.
 */
const api = wretch().options({ credentials: "include" });

export default api;

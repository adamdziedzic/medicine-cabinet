import wretch from "wretch";

/**
 * Default user ID for local development.
 * The backend seeder uses the same ID to create sample data.
 */
export const DEFAULT_USER_ID = "00000000-0000-0000-0000-000000000001";

/**
 * Pre-configured wretch instance with the X-User-Id header.
 */
const api = wretch().headers({ "X-User-Id": DEFAULT_USER_ID });

export default api;

const API_URL = import.meta.env.VITE_API_URL;

/** Error thrown when the API answers with an error status (400, 404, 409...). */
export class ApiError extends Error {
  constructor(status, body) {
    super(body?.message || `Request failed (${status})`);
    this.status = status;
    this.fieldErrors = body?.fieldErrors || {};
  }
}

/** Calls the API and returns the JSON answer (or null when there is no body). */
export async function request(path, options = {}) {
  const headers = options.body ? { 'Content-Type': 'application/json' } : {};

  let response;
  try {
    response = await fetch(`${API_URL}${path}`, { ...options, headers });
  } catch {
    throw new Error('The server cannot be reached');
  }

  const body = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) {
    throw new ApiError(response.status, body);
  }
  return body;
}
// Thin fetch wrapper used by every API call.

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';
let authToken = null;

export function setAuthToken(token) {
  authToken = token || null;
}

export class ApiError extends Error {
  constructor(status, problem) {
    const message = problem?.detail || problem?.title || `Request failed: ${status}`;
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.title = problem?.title ?? null;
    this.detail = problem?.detail ?? message;
    this.violations = Array.isArray(problem?.violations) ? problem.violations : [];
    this.projectId = problem?.projectId ?? null;
    this.currentStatus = problem?.currentStatus ?? null;
    this.operation = problem?.operation ?? null;
  }
}

async function request(method, path, body) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (authToken) headers['Authorization'] = `Basic ${authToken}`;
  const response = await fetch(BASE_URL + path, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  const text = await response.text();
  const data = text ? safeJsonParse(text) : null;
  if (!response.ok) {
    throw new ApiError(response.status, data);
  }
  return data;
}

function safeJsonParse(text) {
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body ?? {}),
  patch: (path, body) => request('PATCH', path, body),
};

// Thin fetch wrapper used by every API call.

const BASE_URL = 'http://localhost:8080/api';

async function request(method, path, body) {
  const response = await fetch(BASE_URL + path, {
    method,
    headers: body === undefined ? {} : { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    const err = new Error(data?.detail || data?.title || `Request failed: ${response.status}`);
    err.status = response.status;
    err.title = data?.title;
    err.violations = Array.isArray(data?.violations) ? data.violations : [];
    throw err;
  }
  return data;
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body ?? {}),
  patch: (path, body) => request('PATCH', path, body),
};

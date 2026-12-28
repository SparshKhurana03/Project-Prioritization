import { api } from './client.js';

// One function per backend endpoint. Each workflow call returns the updated project.

export const listProjects = (status) =>
  api.get(status ? `/projects?status=${encodeURIComponent(status)}` : '/projects');
export const getProject = (id) => api.get(`/projects/${id}`);
export const getBacklog = () => api.get('/backlog');
export const getReferenceData = () => api.get('/reference-data');
export const getCurrentUser = () => api.get('/me');
export const getActivity = (params = {}) => {
  const query = new URLSearchParams();
  if (params.limit) query.set('limit', params.limit);
  if (params.eventType) query.set('eventType', params.eventType);
  const qs = query.toString();
  return api.get(qs ? `/activity?${qs}` : '/activity');
};
export const getProjectActivity = (id) => api.get(`/projects/${id}/activity`);

export const createProject = (body) => api.post('/projects', body);
export const submitProject = (id) => api.post(`/projects/${id}/submit`);
export const startReview = (id) => api.post(`/projects/${id}/start-review`);
export const recordAssessment = (id, body) => api.post(`/projects/${id}/assessment`, body);
export const scoreProject = (id, body) => api.post(`/projects/${id}/score`, body);
export const approveProject = (id, body) => api.post(`/projects/${id}/approve`, body);
export const rejectProject = (id, body) => api.post(`/projects/${id}/reject`, body);
export const requestRework = (id, body) => api.post(`/projects/${id}/rework`, body);
export const resubmitForReview = (id) => api.post(`/projects/${id}/resubmit`);
export const pickForBacklog = (id, body) => api.post(`/projects/${id}/pick`, body);
export const attachRequirementsDocument = (id, body) => api.post(`/projects/${id}/requirements-document`, body);
export const addTask = (id, body) => api.post(`/projects/${id}/tasks`, body);
export const updateTaskStatus = (id, taskId, status) => api.patch(`/projects/${id}/tasks/${taskId}`, { status });
export const startExecution = (id) => api.post(`/projects/${id}/start-execution`);
export const completeProject = (id) => api.post(`/projects/${id}/complete`);
export const recordFeedback = (id, body) => api.post(`/projects/${id}/feedback`, body);

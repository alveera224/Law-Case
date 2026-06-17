import api from './axios';

export const getCases = (filters = {}) => api.get('/cases', { params: filters });
export const getCaseById = (id) => api.get(`/cases/${id}`);
export const createCase = (data) => api.post('/cases', data);
export const updateCase = (id, data) => api.put(`/cases/${id}`, data);
export const updateCaseStatus = (id, status) => api.patch(`/cases/${id}/status`, { status });
export const deleteCase = (id) => api.delete(`/cases/${id}`);

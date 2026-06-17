import api from './axios';

export const getHearingsByCase = (caseId, filters = {}) =>
  api.get(`/hearings/case/${caseId}`, { params: filters });
export const createHearing = (data) => api.post('/hearings', data);
export const updateHearing = (id, data) => api.put(`/hearings/${id}`, data);

import api from './axios';

export const getLawyers = (specialization) =>
  api.get('/lawyers', { params: { specialization } });
export const getLawyerById = (id) => api.get(`/lawyers/${id}`);
export const createLawyer = (data) => api.post('/lawyers', data);
export const updateLawyer = (id, data) => api.put(`/lawyers/${id}`, data);
export const deleteLawyer = (id) => api.delete(`/lawyers/${id}`);

import api from './axios';

export const getDocumentsByCase = (caseId) => api.get(`/cases/${caseId}/documents`);

export const uploadDocument = (caseId, file) => {
  const formData = new FormData();
  formData.append('file', file);
  return api.post(`/cases/${caseId}/documents`, formData, {
    headers: { 'Content-Type': undefined },
  });
};

export const downloadDocument = (id) =>
  axiosDownload(`/documents/${id}/download`);

export const deleteDocument = (id) => api.delete(`/documents/${id}`);

async function axiosDownload(path) {
  const token = localStorage.getItem('token');
  const headers = {};
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  const response = await fetch(`http://localhost:8080/api${path}`, { headers });
  if (!response.ok) throw new Error('Download failed');
  const blob = await response.blob();
  const disposition = response.headers.get('Content-Disposition');
  let filename = 'document';
  if (disposition) {
    const match = disposition.match(/filename="(.+)"/);
    if (match) filename = match[1];
  }
  return { blob, filename };
}

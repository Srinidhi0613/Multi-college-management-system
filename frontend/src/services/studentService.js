import apiClient from './apiClient';

const BASE = '/students';

const studentService = {
  getAll: (params = {}) => apiClient.get(BASE, { params }),
  getById: (id) => apiClient.get(`${BASE}/${id}`),
  create: (payload) => apiClient.post(BASE, payload),
  update: (id, payload) => apiClient.put(`${BASE}/${id}`, payload),
  remove: (id) => apiClient.delete(`${BASE}/${id}`),
};

export default studentService;

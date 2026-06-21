import apiClient from './apiClient';

const BASE = '/departments';

const departmentService = {
  getById: (id) => apiClient.get(`${BASE}/${id}`),
  create: (payload) => apiClient.post(BASE, payload),
  update: (id, payload) => apiClient.put(`${BASE}/${id}`, payload),
  remove: (id) => apiClient.delete(`${BASE}/${id}`),
};

export default departmentService;

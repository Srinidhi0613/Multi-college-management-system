import apiClient from './apiClient';

const BASE = '/colleges';

const collegeService = {
  getAll: (params = {}) => apiClient.get(BASE, { params }),
  getById: (id) => apiClient.get(`${BASE}/${id}`),
  create: (payload) => apiClient.post(BASE, payload),
  update: (id, payload) => apiClient.put(`${BASE}/${id}`, payload),
  remove: (id) => apiClient.delete(`${BASE}/${id}`),
  getDashboard: (id) => apiClient.get(`${BASE}/${id}/dashboard`),
  getStudents: (id, params = {}) => apiClient.get(`${BASE}/${id}/students`, { params }),
  getFaculty: (id, params = {}) => apiClient.get(`${BASE}/${id}/faculty`, { params }),
  getDepartments: (id) => apiClient.get(`${BASE}/${id}/departments`),
  getCourses: (id) => apiClient.get(`${BASE}/${id}/courses`),
};

export default collegeService;

import apiClient from './apiClient';

const dashboardService = {
  getGlobalDashboard: () => apiClient.get('/dashboard'),
};

export default dashboardService;

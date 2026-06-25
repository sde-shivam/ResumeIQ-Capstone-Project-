import axios from 'axios';

const api = axios.create({ baseURL: '/api', timeout: 90000 });

api.interceptors.request.use(config => {
  const token = localStorage.getItem('ra_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('ra_token');
      localStorage.removeItem('ra_user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

export const authAPI = {
  register: data => api.post('/auth/register', data),
  login: data => api.post('/auth/login', data),
};

export const resumeAPI = {
  upload: formData => api.post('/resumes/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } }),
  getAll: () => api.get('/resumes'),
  getById: id => api.get(`/resumes/${id}`),
  delete: id => api.delete(`/resumes/${id}`),
};

export const analysisAPI = {
  analyze: data => api.post('/analyses/analyze', data),
  getAll: () => api.get('/analyses'),
  getById: id => api.get(`/analyses/${id}`),
  getByResume: resumeId => api.get(`/analyses/resume/${resumeId}`),
  getDashboard: () => api.get('/analyses/dashboard'),
  downloadReport: id => api.get(`/analyses/${id}/report`, { responseType: 'blob' }),
};

export default api;

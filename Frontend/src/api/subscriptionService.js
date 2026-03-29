import api from './axiosConfig';

export const getAll = () => api.get('/api/subscriptions');
export const getById = (id) => api.get(`/api/subscriptions/${id}`);
export const getActive = () => api.get('/api/subscriptions/active');
export const getTotal = () => api.get('/api/subscriptions/total');
export const create = (data) => api.post('/api/subscriptions', data);
export const update = (id, data) => api.put(`/api/subscriptions/${id}`, data);
export const remove = (id) => api.delete(`/api/subscriptions/${id}`);

import api from './axiosConfig';

export const promoteUser = (id) => api.post(`/admin/promote/${id}`);
export const demoteUser = (id) => api.post(`/admin/depromote/${id}`);
export const getUsers = () => api.get('/admin/users');

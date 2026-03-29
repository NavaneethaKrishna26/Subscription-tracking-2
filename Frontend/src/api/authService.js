import api from './axiosConfig';

export const register = (username, password) =>
  api.post('/auth/register', { username, password });

export const login = (username, password) =>
  api.post('/auth/login', { username, password });

export const logout = () => {
  localStorage.removeItem('jwt_token');
};

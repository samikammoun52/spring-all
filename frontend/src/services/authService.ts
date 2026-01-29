import api from './api.ts';

export const login = async (username: string, password: string) => {
  return api.post('/api/auth/login', { username, password });
};

export const logout = async () => {
  return api.post('/api/auth/logout');
};

export const getCurrentUser = async () => {
  return api.get('/api/auth/me');
};

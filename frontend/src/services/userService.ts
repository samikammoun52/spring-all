import api from './api';

export const getUsers = async () => {
  return api.get('/api/users');
};

export const getUserById = async (id: number) => {
  return api.get(`/api/users/${id}`);
};

export const createUser = async (data: any) => {
  return api.post('/api/users', data);
};

export const updateUser = async (id: number, data: any) => {
  return api.put(`/api/users/${id}`, data);
};

export const deleteUser = async (id: number) => {
  return api.delete(`/api/users/${id}`);
};

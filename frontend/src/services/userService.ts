import api from './api.ts';

export const getUsers = async () => {
  return api.get('/users');
};

export const getUserById = async (id: number) => {
  return api.get(`/users/${id}`);
};

export const createUser = async (data: any) => {
  return api.post('/users', data);
};

export const updateUser = async (id: number, data: any) => {
  return api.put(`/users/${id}`, data);
};

export const deleteUser = async (id: number) => {
  return api.delete(`/users/${id}`);
};

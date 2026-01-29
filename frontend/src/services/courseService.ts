import api from './api.ts';

export const getCourses = async () => {
  return api.get('/api/cours');
};

export const getMesCours = async () => {
  return api.get('/api/cours/mes-cours');
};

export const getMesCoursFormateur = async () => {
  return api.get('/api/cours/mes-cours-formateur');
};

export const getCoursDisponibles = async () => {
  return api.get('/api/cours/disponibles');
};

export const inscrireAuCours = async (coursId: number) => {
  return api.post(`/api/cours/${coursId}/inscrire`);
};

export const desinscrireDuCours = async (coursId: number) => {
  return api.delete(`/api/cours/${coursId}/desinscrire`);
};

export const getCourseById = async (id: number) => {
  return api.get(`/api/cours/${id}`);
};

export const createCourse = async (data: any) => {
  return api.post('/api/cours', data);
};

export const updateCourse = async (id: number, data: any) => {
  return api.put(`/api/cours/${id}`, data);
};

export const deleteCourse = async (id: number) => {
  return api.delete(`/api/cours/${id}`);
};

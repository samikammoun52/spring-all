import api from './api';

export const getSalles = async () => {
  return api.get('/api/salles');
};

export const getSalleById = async (id: number) => {
  return api.get(`/api/salles/${id}`);
};

export const createSalle = async (salle: {
  numero: string;
  nom: string;
  capacite: number;
  equipements: string;
  estDisponible: boolean;
}) => {
  return api.post('/api/salles', salle);
};

export const updateSalle = async (
  id: number,
  salle: {
    numero: string;
    nom: string;
    capacite: number;
    equipements: string;
    estDisponible: boolean;
  }
) => {
  return api.put(`/api/salles/${id}`, salle);
};

export const deleteSalle = async (id: number) => {
  return api.delete(`/api/salles/${id}`);
};

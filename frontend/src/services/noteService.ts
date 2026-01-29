import api from './api.ts';

export const getNotes = async () => {
  return api.get('/api/notes');
};

export const getMesNotesFormateur = async () => {
  return api.get('/api/notes/mes-notes-formateur');
};

export const getMesNotesEtudiant = async () => {
  return api.get('/api/notes/mes-notes-etudiant');
};

export const getNoteById = async (id: number) => {
  return api.get(`/api/notes/${id}`);
};

export const getNotesByCours = async (coursId: number) => {
  return api.get(`/api/notes/cours/${coursId}`);
};

export const createNote = async (data: any) => {
  return api.post('/api/notes', data);
};

export const updateNote = async (id: number, data: any) => {
  return api.put(`/api/notes/${id}`, data);
};

export const saveNote = async (etudiantId: number, coursId: number, valeur: number) => {
  try {
    // First, check if a note already exists for this student in this course
    const notesResponse = await getNotesByCours(coursId);
    const existingNote = notesResponse.data.find((note: any) => 
      note.etudiant?.id === etudiantId || note.etudiantId === etudiantId
    );
    
    if (existingNote) {
      // Update existing note
      return await updateNote(existingNote.id, { etudiantId, coursId, valeur });
    } else {
      // Create new note
      return await createNote({ etudiantId, coursId, valeur });
    }
  } catch (error) {
    throw error;
  }
};

export const deleteNote = async (id: number) => {
  return api.delete(`/api/notes/${id}`);
};

export interface Course {
  id: number;
  code: string;
  titre: string;
  description: string;
  placesDisponibles: number;
  dateDebut: string;
  dateFin: string;
  estOuvertInscription: boolean;
  prix: number; // Price for course enrollment
  formateurId?: number;
  formateurNom?: string;
  formateur?: {
    id: number;
    nom: string;
    prenom: string;
    specialite: string;
  };
}

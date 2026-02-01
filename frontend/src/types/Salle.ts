export interface Seance {
  id: number;
  dateSeance: string;
  heureDebut: string;
  heureFin: string;
  typeSeance: string;
  description: string;
  estConfirme: boolean;
  jourSemaine: string;
  jourSemaineFrancais: string;
}

export interface Salle {
  id: number;
  numero: string;
  nom: string;
  capacite: number;
  equipements: string;
  estDisponible: boolean;
  seances: Seance[];
  descriptionComplete: string;
}

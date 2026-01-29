export interface Planning {
  id: number;
  dateSeance: string;
  heureDebut: string;
  heureFin: string;
  typeSeance: string;
  description: string;
  estConfirme: boolean;
  coursId?: number;
  coursCode?: string;
  coursTitre?: string;
  salleId?: number;
  salleNom?: string;
  formateurNom?: string;
  cours?: {
    id: number;
    code: string;
    titre: string;
  };
  salle?: {
    id: number;
    nom: string;
    capacite: number;
  };
}

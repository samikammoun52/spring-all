export interface Note {
  id: number;
  valeur: number;
  dateAttribution: string;
  etudiant?: {
    id: number;
    nom: string;
    prenom: string;
    matricule: string;
  };
  cours?: {
    id: number;
    code: string;
    titre: string;
  };
}

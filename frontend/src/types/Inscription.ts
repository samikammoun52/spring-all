export interface Inscription {
  id: number;
  dateInscription: string;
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

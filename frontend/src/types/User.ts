export interface User {
  id: number;
  email: string;
  nom: string;
  prenom: string;
  roles: string[];
}

export function hasRole(user: User | null, role: string): boolean {
  if (!user) return false;
  return user.roles.some(r => r === role || r === `ROLE_${role}`);
}

export function isAdmin(user: User | null): boolean {
  return hasRole(user, 'ADMIN');
}

export function isFormateur(user: User | null): boolean {
  return hasRole(user, 'FORMATEUR');
}

export function isEtudiant(user: User | null): boolean {
  return hasRole(user, 'ETUDIANT');
}

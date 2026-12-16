import { apiClient } from "@/lib/api";

/* ─── Administration (rôle ADMIN requis) ───────────────────────── */

export interface AdminUser {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  role: "ROLE_USER" | "ROLE_ADMIN";
  enabled: boolean;
  createdAt: string;
}

export interface AdminGym {
  id: number;
  nom: string;
  adresse: string;
  ville: string;
  latitude: number | null;
  longitude: number | null;
  prixMensuel: number;
  noteMoyenne: number | null;
  equipements: string[] | null;
}

export interface GymPayload {
  nom: string;
  adresse: string;
  ville: string;
  latitude?: number | null;
  longitude?: number | null;
  prixMensuel: number;
  equipements: string[];
}

export interface AdminOverview {
  users: number;
  activeUsers: number;
  admins: number;
  gyms: number;
  cities: number;
  exercices: number;
  aliments: number;
}

export const adminApiService = {
  /** GET /admin/users */
  getUsers: async (): Promise<AdminUser[]> => {
    const { data } = await apiClient.get<AdminUser[]>("/admin/users");
    return data;
  },

  /** PUT /admin/users/{id}/role */
  updateRole: async (id: number, role: AdminUser["role"]): Promise<AdminUser> => {
    const { data } = await apiClient.put<AdminUser>(`/admin/users/${id}/role`, { role });
    return data;
  },

  /** DELETE /admin/users/{id} (désactivation du compte) */
  disableUser: async (id: number): Promise<void> => {
    await apiClient.delete(`/admin/users/${id}`);
  },

  /** GET /gyms */
  getGyms: async (): Promise<AdminGym[]> => {
    const { data } = await apiClient.get<AdminGym[]>("/gyms");
    return [...data].sort((a, b) => a.nom.localeCompare(b.nom, "fr"));
  },

  /** POST /gyms */
  createGym: async (payload: GymPayload): Promise<AdminGym> => {
    const { data } = await apiClient.post<AdminGym>("/gyms", payload);
    return data;
  },

  /** PUT /gyms/{id} */
  updateGym: async (id: number, payload: GymPayload): Promise<AdminGym> => {
    const { data } = await apiClient.put<AdminGym>(`/gyms/${id}`, payload);
    return data;
  },

  /** DELETE /gyms/{id} */
  deleteGym: async (id: number): Promise<void> => {
    await apiClient.delete(`/gyms/${id}`);
  },

  /** Chiffres de la vue d'ensemble, calculés à partir des données réelles */
  getOverview: async (): Promise<AdminOverview> => {
    const [users, gyms, exercices, aliments] = await Promise.all([
      adminApiService.getUsers(),
      apiClient.get<AdminGym[]>("/gyms").then((r) => r.data),
      apiClient.get<unknown[]>("/exercices").then((r) => r.data),
      apiClient.get<unknown[]>("/aliments").then((r) => r.data),
    ]);
    return {
      users: users.length,
      activeUsers: users.filter((u) => u.enabled).length,
      admins: users.filter((u) => u.role === "ROLE_ADMIN").length,
      gyms: gyms.length,
      cities: new Set(gyms.map((g) => g.ville.trim().toLowerCase())).size,
      exercices: exercices.length,
      aliments: aliments.length,
    };
  },
};

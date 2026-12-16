import { apiClient } from "@/lib/api";
import { Gym, GymReview } from "@/types";

export interface GymFilters {
  city?: string;
  minPrice?: number;
  maxPrice?: number;
  equipment?: string;
  minRating?: number;
  openNow?: boolean;
  sort?: "price_asc" | "price_desc" | "rating_desc" | "distance_asc";
  lat?: number;
  lng?: number;
}

export interface CreateReviewPayload {
  rating: number;
  comment: string;
}

/* ─── Format du backend (/api/v1/gyms, /api/v1/gyms/{id}/avis) ──── */

interface ApiGym {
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

interface ApiAvis {
  id: number;
  gymId: number;
  auteurPrenom: string;
  auteurNom: string;
  note: number;
  commentaire: string | null;
  dateCreation: string;
}

/** Photos d'illustration (le backend ne stocke pas d'image de salle) */
const GYM_PHOTOS = [
  "photo-1534438327276-14e5300c3a48",
  "photo-1540497077202-7c8a3999166f",
  "photo-1517838277536-f5f99be501cd",
  "photo-1571902943202-507ec2618e8f",
  "photo-1574680096145-d05b474e2155",
];
const photo = (index: number, width: number) =>
  `https://images.unsplash.com/${GYM_PHOTOS[index % GYM_PHOTOS.length]}?q=80&w=${width}&auto=format&fit=crop`;

function mapGym(api: ApiGym, reviewCount = 0): Gym {
  const base = api.id - 1;
  return {
    id: String(api.id),
    name: api.nom,
    address: api.adresse,
    city: api.ville,
    latitude: api.latitude ?? 0,
    longitude: api.longitude ?? 0,
    rating: Math.round((api.noteMoyenne ?? 0) * 10) / 10,
    reviewCount,
    imageUrl: photo(base, 1200),
    galleryImages: [photo(base + 1, 600), photo(base + 2, 600)],
    amenities: [...(api.equipements ?? [])].sort((a, b) => a.localeCompare(b, "fr")),
    pricingPerMonth: Number(api.prixMensuel),
  };
}

function mapAvis(api: ApiAvis): GymReview {
  return {
    id: String(api.id),
    gymId: String(api.gymId),
    userId: "",
    userName: `${api.auteurPrenom} ${api.auteurNom}`.trim(),
    rating: api.note,
    comment: api.commentaire ?? "",
    createdAt: api.dateCreation,
  };
}

/** Distance à vol d'oiseau en km */
function distanceKm(lat1: number, lng1: number, lat2: number, lng2: number) {
  const toRad = (d: number) => (d * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a = Math.sin(dLat / 2) ** 2 + Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

async function countReviews(gymId: number): Promise<number> {
  try {
    const { data } = await apiClient.get<ApiAvis[]>(`/gyms/${gymId}/avis`);
    return data.length;
  } catch {
    return 0;
  }
}

export const gymsApiService = {
  /** GET /gyms (filtres ville, prix max, équipement et tri gérés par le backend) */
  getGyms: async (filters: GymFilters): Promise<Array<Gym & { distanceKm?: number }>> => {
    const params: Record<string, string | number> = {};
    if (filters.city) params.ville = filters.city;
    if (filters.maxPrice !== undefined) params.prixMax = filters.maxPrice;
    if (filters.equipment) params.equipement = filters.equipment;
    if (filters.sort === "price_asc" || filters.sort === "price_desc") {
      params.sortBy = "prixMensuel";
      params.direction = filters.sort === "price_asc" ? "asc" : "desc";
    } else if (filters.sort === "rating_desc") {
      params.sortBy = "noteMoyenne";
      params.direction = "desc";
    }

    const { data } = await apiClient.get<ApiGym[]>("/gyms", { params });
    const counts = await Promise.all(data.map((g) => countReviews(g.id)));
    let gyms: Array<Gym & { distanceKm?: number }> = data.map((g, i) => mapGym(g, counts[i]));

    // Filtres complémentaires appliqués ici
    if (filters.minPrice !== undefined) gyms = gyms.filter((g) => g.pricingPerMonth >= filters.minPrice!);
    if (filters.minRating !== undefined) gyms = gyms.filter((g) => g.rating >= filters.minRating!);
    if (filters.lat !== undefined && filters.lng !== undefined) {
      gyms = gyms.map((g) => ({ ...g, distanceKm: distanceKm(filters.lat!, filters.lng!, g.latitude, g.longitude) }));
      if (filters.sort === "distance_asc") gyms.sort((a, b) => (a.distanceKm ?? 0) - (b.distanceKm ?? 0));
    }
    return gyms;
  },

  /** GET /gyms/{id} */
  getGymById: async (id: string): Promise<Gym> => {
    const [{ data }, count] = await Promise.all([apiClient.get<ApiGym>(`/gyms/${id}`), countReviews(Number(id))]);
    return mapGym(data, count);
  },

  /** GET /gyms/{id}/avis */
  getGymReviews: async (gymId: string): Promise<GymReview[]> => {
    const { data } = await apiClient.get<ApiAvis[]>(`/gyms/${gymId}/avis`);
    return data.map(mapAvis);
  },

  /** POST /gyms/{id}/avis (un avis par utilisateur et par salle) */
  createReview: async (gymId: string, payload: CreateReviewPayload): Promise<GymReview> => {
    const { data } = await apiClient.post<ApiAvis>(`/gyms/${gymId}/avis`, {
      note: payload.rating,
      commentaire: payload.comment,
    });
    return mapAvis(data);
  },

  /** DELETE /gyms/{id} (administrateur) */
  deleteGym: async (gymId: string): Promise<void> => {
    await apiClient.delete(`/gyms/${gymId}`);
  },
};

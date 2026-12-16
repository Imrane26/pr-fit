import { apiClient } from "@/lib/api";
import { FitnessGoal, User, UserProfile, UserRole } from "@/types";

export interface RegisterPayload {
  email: string;
  password: string;
  name?: string;
  firstName?: string;
  lastName?: string;
}

export interface LoginPayload {
  email: string;
  password: string;
}

/* ─── Format des données du backend Spring (/api/v1) ─────────────── */

export type ApiObjectif = "PERTE_POIDS" | "PRISE_MASSE" | "MAINTIEN";

interface ApiUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: "ROLE_USER" | "ROLE_ADMIN" | string;
  age?: number | null;
  taille?: number | null;
  poids?: number | null;
  objectif?: ApiObjectif | null;
}

interface ApiAuthResponse extends ApiUser {
  token: string;
  tokenType: string;
}

interface ApiNutritionPlan {
  bmr: number;
  tdee: number;
  targetCalories: number;
  targetProteins: number;
  targetCarbs: number;
  targetFats: number;
  objectif: ApiObjectif;
  advice: string;
}

const GOAL_TO_API: Record<FitnessGoal, ApiObjectif> = {
  WEIGHT_LOSS: "PERTE_POIDS",
  MUSCLE_GAIN: "PRISE_MASSE",
  MAINTENANCE: "MAINTIEN",
};

const GOAL_FROM_API: Record<ApiObjectif, FitnessGoal> = {
  PERTE_POIDS: "WEIGHT_LOSS",
  PRISE_MASSE: "MUSCLE_GAIN",
  MAINTIEN: "MAINTENANCE",
};

export function roleFromApi(role: string): UserRole {
  return role === "ROLE_ADMIN" ? "ADMIN" : "USER";
}

function mapUser(api: ApiUser, plan?: ApiNutritionPlan | null): User {
  const profile: UserProfile = {
    age: api.age ?? undefined,
    height: api.taille ?? undefined,
    weight: api.poids ?? undefined,
    goal: api.objectif ? GOAL_FROM_API[api.objectif] : undefined,
  };
  if (plan) {
    profile.dailyCalories = plan.targetCalories;
    profile.dailyProtein = plan.targetProteins;
    profile.dailyCarbs = plan.targetCarbs;
    profile.dailyFat = plan.targetFats;
    profile.bmr = plan.bmr;
    profile.tdee = plan.tdee;
    profile.advice = plan.advice;
  }
  return {
    id: String(api.id),
    name: `${api.firstName} ${api.lastName}`.trim(),
    firstName: api.firstName,
    lastName: api.lastName,
    email: api.email,
    role: roleFromApi(api.role),
    profileCompleted: Boolean(api.age && api.taille && api.poids && api.objectif),
    profile,
  };
}

/** Valeurs provisoires envoyées à l'inscription : l'écran suivant (onboarding) les remplace. */
const REGISTER_DEFAULTS = { age: 25, taille: 175, poids: 70, objectif: "MAINTIEN" as ApiObjectif };

export interface AuthResult {
  token: string;
  user: User;
}

export const authService = {
  /** POST /auth/login */
  login: async (credentials: LoginPayload): Promise<AuthResult> => {
    const { data } = await apiClient.post<ApiAuthResponse>("/auth/login", credentials);
    return { token: data.token, user: mapUser(data) };
  },

  /** POST /auth/register */
  register: async (payload: RegisterPayload): Promise<AuthResult> => {
    const { data } = await apiClient.post<ApiAuthResponse>("/auth/register", {
      firstName: payload.firstName,
      lastName: payload.lastName || payload.firstName,
      email: payload.email,
      password: payload.password,
      ...REGISTER_DEFAULTS,
    });
    return { token: data.token, user: { ...mapUser(data), profileCompleted: false } };
  },

  /** GET /users/me + GET /nutrition/my-plan (objectifs calculés par le backend) */
  getProfile: async (): Promise<User> => {
    const [me, plan] = await Promise.all([
      apiClient.get<ApiUser>("/users/me"),
      apiClient.get<ApiNutritionPlan>("/nutrition/my-plan").catch(() => null),
    ]);
    return mapUser(me.data, plan?.data);
  },

  /** PUT /users/me */
  updateProfile: async (profile: UserProfile & { firstName?: string; lastName?: string }): Promise<User> => {
    await apiClient.put("/users/me", {
      firstName: profile.firstName || undefined,
      lastName: profile.lastName || undefined,
      age: profile.age,
      taille: profile.height,
      poids: profile.weight,
      objectif: profile.goal ? GOAL_TO_API[profile.goal] : undefined,
    });
    return authService.getProfile();
  },
};

/** Message d'erreur lisible à partir d'une réponse du backend */
export function apiErrorMessage(error: unknown, fallback = "Une erreur est survenue."): string {
  const err = error as { response?: { data?: { message?: string; validationErrors?: Record<string, string> } }; message?: string; code?: string };
  const data = err?.response?.data;
  if (data?.validationErrors) {
    const first = Object.values(data.validationErrors)[0];
    if (first) return first;
  }
  if (data?.message) return data.message;
  if (err?.code === "ERR_NETWORK") return "Le serveur NutriFit (backend) ne répond pas. Vérifiez qu'il est démarré.";
  return err?.message || fallback;
}

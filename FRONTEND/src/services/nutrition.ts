import { apiClient } from "@/lib/api";
import { MealLog } from "@/types";

type MealType = MealLog["mealType"];
type ApiTypeRepas = "PETIT_DEJEUNER" | "DEJEUNER" | "DINER" | "COLLATION";

export interface CreateMealPayload {
  date: string; // YYYY-MM-DD
  mealType: MealType;
  /** IA = repas reconnu sur une photo, MANUEL = saisie avec les références Ciqual */
  source?: "IA" | "MANUEL";
  items: Array<{
    name: string;
    calories: number;
    protein: number;
    carbs: number;
    fat: number;
    quantityInGrams: number;
    /** Confiance de la détection (0 à 1) */
    confidence?: number;
  }>;
  imageUrl?: string;
}

export interface UserTargets {
  dailyCalories: number;
  dailyProtein: number;
  dailyCarbs: number;
  dailyFat: number;
}

/* ─── Format du backend (/api/v1/repas) ─────────────────────────── */

interface ApiLigneRepas {
  id: number;
  alimentId: number;
  nomAliment: string;
  portionGrammes: number;
  indiceConfianceIA: number | null;
  calories: number;
  proteines: number;
  glucides: number;
  lipides: number;
}

export interface ApiRepas {
  id: number;
  dateHeure: string;
  typeRepas: ApiTypeRepas;
  source: "MANUEL" | "IA";
  totalCalories: number;
  totalProteines: number;
  totalGlucides: number;
  totalLipides: number;
  lignes: ApiLigneRepas[];
}

const TYPE_TO_API: Record<MealType, ApiTypeRepas> = {
  BREAKFAST: "PETIT_DEJEUNER",
  LUNCH: "DEJEUNER",
  DINNER: "DINER",
  SNACK: "COLLATION",
};

const TYPE_FROM_API: Record<ApiTypeRepas, MealType> = {
  PETIT_DEJEUNER: "BREAKFAST",
  DEJEUNER: "LUNCH",
  DINER: "DINNER",
  COLLATION: "SNACK",
};

export function mapRepas(repas: ApiRepas): MealLog {
  return {
    id: String(repas.id),
    userId: "",
    mealType: TYPE_FROM_API[repas.typeRepas],
    date: repas.dateHeure.slice(0, 10),
    time: repas.dateHeure.slice(11, 16),
    items: repas.lignes.map((l) => ({
      id: String(l.id),
      name: l.nomAliment,
      calories: l.calories,
      protein: l.proteines,
      carbs: l.glucides,
      fat: l.lipides,
      quantityInGrams: l.portionGrammes,
    })),
    totalCalories: Math.round(repas.totalCalories),
  };
}

const pad = (n: number) => String(n).padStart(2, "0");

/** Date et heure locales au format attendu par le backend (LocalDateTime, sans fuseau) */
function localDateTime(date: string): string {
  const now = new Date();
  const time = `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`;
  return `${date}T${time}`;
}

/** Valeur pour 100 g à partir de la valeur d'une portion */
const per100 = (value: number, grams: number) => Math.round(((value * 100) / grams) * 100) / 100;

export const nutritionApiService = {
  /** Tous les repas de l'utilisateur, du plus récent au plus ancien (GET /repas) */
  getMeals: async (): Promise<MealLog[]> => {
    const { data } = await apiClient.get<ApiRepas[]>("/repas");
    return data.map(mapRepas);
  },

  /** Repas d'une date (YYYY-MM-DD) */
  getMealsByDate: async (date: string): Promise<MealLog[]> => {
    const meals = await nutritionApiService.getMeals();
    return meals.filter((meal) => meal.date === date);
  },

  /** Objectifs calculés par le backend (GET /nutrition/my-plan) */
  getUserTargets: async (): Promise<UserTargets> => {
    const { data } = await apiClient.get<{
      targetCalories: number;
      targetProteins: number;
      targetCarbs: number;
      targetFats: number;
    }>("/nutrition/my-plan");
    return {
      dailyCalories: data.targetCalories,
      dailyProtein: data.targetProteins,
      dailyCarbs: data.targetCarbs,
      dailyFat: data.targetFats,
    };
  },

  /** DELETE /repas/{id} */
  deleteMeal: async (id: string): Promise<void> => {
    await apiClient.delete(`/repas/${id}`);
  },

  /**
   * Enregistre un repas (POST /repas/ia-detection).
   * Chaque aliment est envoyé avec ses valeurs Ciqual pour 100 g : le backend retrouve l'aliment
   * par son nom ou le crée, puis calcule lui-même les totaux du repas.
   */
  saveMeal: async (payload: CreateMealPayload): Promise<MealLog> => {
    const alimentsDetectes = payload.items
      .filter((item) => item.quantityInGrams > 0)
      .map((item) => ({
        nomAliment: item.name,
        portionGrammes: item.quantityInGrams,
        indiceConfianceIA: Math.min(1, Math.max(0, item.confidence ?? 1)),
        caloriesPour100g: per100(item.calories, item.quantityInGrams),
        proteinesPour100g: per100(item.protein, item.quantityInGrams),
        glucidesPour100g: per100(item.carbs, item.quantityInGrams),
        lipidesPour100g: per100(item.fat, item.quantityInGrams),
      }));
    const { data } = await apiClient.post<ApiRepas>("/repas/ia-detection", {
      dateHeure: localDateTime(payload.date),
      typeRepas: TYPE_TO_API[payload.mealType],
      source: payload.source ?? "IA",
      alimentsDetectes,
    });
    return mapRepas(data);
  },
};

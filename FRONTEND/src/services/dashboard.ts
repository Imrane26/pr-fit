import { apiClient } from "@/lib/api";
import type { DashboardStats } from "@/types";
import { ApiRepas } from "@/services/nutrition";
import { ApiSeance } from "@/services/coach-history";

/* ─── Format du backend (GET /api/v1/dashboard/summary) ─────────── */

interface ApiDashboardSummary {
  prenom: string;
  nutrition: {
    caloriesConsommeesAujourdhui: number;
    objectifCalories: number;
    caloriesRestantes: number;
    pourcentageCalories: number;
    proteinesAujourdhui: number;
    objectifProteines: number;
    glucidesAujourdhui: number;
    objectifGlucides: number;
    lipidesAujourdhui: number;
    objectifLipides: number;
  };
  sport: {
    seancesCetteSemaine: number;
    dureeTotaleSemaineSecondes: number;
    repetitionsTotalesSemaine: number;
    tauxReussiteMoyenSemainePourcent: number;
  };
  dernieresActivites: Array<{ type: string; id: number; titre: string; dateHeure: string }>;
}

/** Objectif d'entraînement affiché sur le tableau de bord */
export const SESSIONS_PER_WEEK_TARGET = 4;

const TYPE_LABEL: Record<ApiRepas["typeRepas"], string> = {
  PETIT_DEJEUNER: "Petit-déjeuner",
  DEJEUNER: "Déjeuner",
  DINER: "Dîner",
  COLLATION: "Collation",
};

const DAY_MS = 24 * 60 * 60 * 1000;
const pad = (n: number) => String(n).padStart(2, "0");
const dayKey = (d: Date) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
const startOfDay = (d: Date) => new Date(d.getFullYear(), d.getMonth(), d.getDate());
/** Lundi de la semaine de d */
const startOfWeek = (d: Date) => {
  const s = startOfDay(d);
  s.setDate(s.getDate() - ((s.getDay() + 6) % 7));
  return s;
};

function relativeDay(date: Date): string {
  const diff = Math.round((startOfDay(new Date()).getTime() - startOfDay(date).getTime()) / DAY_MS);
  const time = date.toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" });
  if (diff === 0) return `Aujourd'hui ${time}`;
  if (diff === 1) return `Hier ${time}`;
  if (diff < 7) return `Il y a ${diff} jours`;
  return date.toLocaleDateString("fr-FR", { day: "numeric", month: "short" });
}

const round = (n: number) => Math.round(n);

function buildStats(
  summary: ApiDashboardSummary,
  repas: ApiRepas[],
  seances: ApiSeance[],
  period: "week" | "month"
): DashboardStats {
  const now = new Date();
  const today = startOfDay(now);
  const n = summary.nutrition;
  const target = n.objectifCalories || 0;

  // Calories par jour
  const caloriesByDay = new Map<string, number>();
  for (const r of repas) {
    const key = r.dateHeure.slice(0, 10);
    caloriesByDay.set(key, (caloriesByDay.get(key) ?? 0) + r.totalCalories);
  }

  let caloriesHistory: DashboardStats["caloriesHistory"];
  if (period === "week") {
    caloriesHistory = Array.from({ length: 7 }, (_, i) => {
      const d = new Date(today.getTime() - (6 - i) * DAY_MS);
      const label = d.toLocaleDateString("fr-FR", { weekday: "short" }).replace(".", "");
      return { day: label.charAt(0).toUpperCase() + label.slice(1), consumed: round(caloriesByDay.get(dayKey(d)) ?? 0), target };
    });
  } else {
    // Moyenne quotidienne (jours avec repas) sur les 4 dernières semaines
    caloriesHistory = Array.from({ length: 4 }, (_, i) => {
      const end = new Date(today.getTime() - (3 - i) * 7 * DAY_MS);
      const values: number[] = [];
      for (let k = 0; k < 7; k++) {
        const v = caloriesByDay.get(dayKey(new Date(end.getTime() - k * DAY_MS)));
        if (v) values.push(v);
      }
      const avg = values.length ? values.reduce((a, b) => a + b, 0) / values.length : 0;
      return { day: i === 3 ? "Cette sem." : `S-${3 - i}`, consumed: round(avg), target };
    });
  }

  // Séances sur la période
  const periodStart = period === "week" ? startOfWeek(now) : new Date(now.getFullYear(), now.getMonth(), 1);
  const periodSeances = seances.filter((s) => new Date(s.dateHeure) >= periodStart);
  const validReps = periodSeances.reduce((sum, s) => sum + s.repetitionsValides, 0);
  const avgAccuracy = periodSeances.length
    ? periodSeances.reduce((sum, s) => sum + s.tauxReussitePourcent, 0) / periodSeances.length
    : 0;

  // Séances par semaine (5 dernières semaines)
  const thisWeek = startOfWeek(now);
  const sessionsPerWeek = Array.from({ length: 5 }, (_, i) => {
    const start = new Date(thisWeek.getTime() - (4 - i) * 7 * DAY_MS);
    const end = new Date(start.getTime() + 7 * DAY_MS);
    const count = seances.filter((s) => {
      const d = new Date(s.dateHeure);
      return d >= start && d < end;
    }).length;
    return { week: i === 4 ? "Actuelle" : `S-${4 - i}`, sessions: count };
  });

  // Progression par exercice (période)
  const byExercise = new Map<string, { reps: number; acc: number; count: number }>();
  for (const s of periodSeances) {
    const e = byExercise.get(s.nomExercice) ?? { reps: 0, acc: 0, count: 0 };
    e.reps += s.repetitionsTotales;
    e.acc += s.tauxReussitePourcent;
    e.count += 1;
    byExercise.set(s.nomExercice, e);
  }
  const exerciseProgress = Array.from(byExercise.entries()).map(([name, e]) => ({
    name,
    accuracy: round(e.acc / e.count),
    reps: e.reps,
  }));

  // Respect de l'objectif calorique sur les jours renseignés de la période
  const periodDays = period === "week" ? 7 : 30;
  const adherence: number[] = [];
  for (let k = 0; k < periodDays; k++) {
    const v = caloriesByDay.get(dayKey(new Date(today.getTime() - k * DAY_MS)));
    if (v && target) adherence.push(Math.min(v / target, target / v));
  }
  const goalProgress = adherence.length ? round((adherence.reduce((a, b) => a + b, 0) / adherence.length) * 100) : 0;

  return {
    todayCalories: round(n.caloriesConsommeesAujourdhui),
    caloriesTarget: target,
    todayProtein: round(n.proteinesAujourdhui),
    proteinTarget: n.objectifProteines,
    todayCarbs: round(n.glucidesAujourdhui),
    carbsTarget: n.objectifGlucides,
    todayFat: round(n.lipidesAujourdhui),
    fatTarget: n.objectifLipides,
    weekSessions: periodSeances.length,
    weekSessionsTarget: period === "week" ? SESSIONS_PER_WEEK_TARGET : SESSIONS_PER_WEEK_TARGET * 4,
    weekValidReps: validReps,
    goalProgress,
    avgAccuracy: round(avgAccuracy),
    caloriesHistory,
    macrosBreakdown: [
      { name: "Protéines", value: round(n.proteinesAujourdhui), color: "#16A34A" },
      { name: "Glucides", value: round(n.glucidesAujourdhui), color: "#0B5ED7" },
      { name: "Lipides", value: round(n.lipidesAujourdhui), color: "#6D28D9" },
    ],
    sessionsPerWeek,
    exerciseProgress,
    recentMeals: repas.slice(0, 3).map((r) => ({
      id: String(r.id),
      type: TYPE_LABEL[r.typeRepas],
      date: relativeDay(new Date(r.dateHeure)),
      calories: round(r.totalCalories),
      items: r.lignes.map((l) => l.nomAliment),
    })),
    recentSessions: seances.slice(0, 3).map((s) => ({
      id: String(s.id),
      exerciseName: s.nomExercice,
      date: relativeDay(new Date(s.dateHeure)),
      accuracyScore: round(s.tauxReussitePourcent),
      totalReps: s.repetitionsTotales,
      duration: s.dureeSecondes,
    })),
  };
}

export const dashboardApiService = {
  /** Tableau de bord : GET /dashboard/summary + historique des repas et des séances */
  getStats: async (period: "week" | "month" = "week"): Promise<DashboardStats> => {
    const [summary, repas, seances] = await Promise.all([
      apiClient.get<ApiDashboardSummary>("/dashboard/summary"),
      apiClient.get<ApiRepas[]>("/repas"),
      apiClient.get<ApiSeance[]>("/seances"),
    ]);
    return buildStats(summary.data, repas.data, seances.data, period);
  },
};

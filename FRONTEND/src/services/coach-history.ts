import { apiClient } from "@/lib/api";
import { EXERCISE_NAMES } from "@/services/fitmotion";

/** Résumé d'une séance du coach virtuel (affiché à la fin de la séance) */
export interface CoachSessionRecord {
  id: string;
  date: string; // ISO
  durationSeconds: number;
  totalReps: number;
  sets: number;
  targetReps: number;
  mode: "auto" | "manual";
  exercises: Record<string, number>; // id exercice FitMotion -> répétitions
  postureScore: number | null; // % d'images avec posture correcte
  /** Conseils de posture reçus pendant la séance -> nombre d'occurrences */
  postureErrors?: Record<string, number>;
}

/* ─── Format du backend (/api/v1/seances, /api/v1/exercices) ────── */

export interface ApiExercice {
  id: number;
  nom: string;
  description: string | null;
  typeExercice: string;
}

export interface ApiSeance {
  id: number;
  exerciceId: number;
  nomExercice: string;
  dateHeure: string;
  dureeSecondes: number;
  repetitionsTotales: number;
  repetitionsValides: number;
  tauxReussitePourcent: number;
  source: "IA_CAMERA" | "MANUEL";
  erreursPosture: Array<{ id: number; typeErreur: string; frequence: number }>;
}

export interface ApiSeanceStats {
  totalSeances: number;
  dureeTotaleSecondes: number;
  totalRepetitions: number;
  totalRepetitionsValides: number;
  tauxReussiteMoyenPourcent: number;
  erreursFrequentes: Array<{ typeErreur: string; totalOccurrences: number }>;
}

const pad = (n: number) => String(n).padStart(2, "0");
function localDateTime(d: Date): string {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

const normalize = (s: string) => s.normalize("NFD").replace(/[̀-ͯ]/g, "").toLowerCase().trim();

export const coachApiService = {
  getExercices: async (): Promise<ApiExercice[]> => {
    const { data } = await apiClient.get<ApiExercice[]>("/exercices");
    return data;
  },

  getSeances: async (): Promise<ApiSeance[]> => {
    const { data } = await apiClient.get<ApiSeance[]>("/seances");
    return data;
  },

  getStats: async (): Promise<ApiSeanceStats> => {
    const { data } = await apiClient.get<ApiSeanceStats>("/seances/stats");
    return data;
  },

  deleteSeance: async (id: number): Promise<void> => {
    await apiClient.delete(`/seances/${id}`);
  },

  /**
   * Enregistre une séance du coach dans le backend (POST /seances).
   * Le backend stocke une séance par exercice : une séance mixte (détection automatique)
   * devient une ligne par exercice, la durée étant répartie selon les répétitions.
   * Retourne le nombre de séances enregistrées.
   */
  saveSession: async (record: CoachSessionRecord, fallbackExercise: string | null): Promise<number> => {
    let entries = Object.entries(record.exercises).filter(([, reps]) => reps > 0);
    if (!entries.length && fallbackExercise) entries = [[fallbackExercise, 0]];
    if (!entries.length) return 0;

    const exercices = await coachApiService.getExercices();
    const findExercice = (fitMotionId: string) => {
      const name = normalize(EXERCISE_NAMES[fitMotionId] ?? fitMotionId.replace(/_/g, " "));
      return exercices.find((e) => normalize(e.nom) === name);
    };

    const totalReps = entries.reduce((sum, [, reps]) => sum + reps, 0);
    const ratio = record.postureScore !== null ? record.postureScore / 100 : 1;
    const erreursPosture = Object.entries(record.postureErrors ?? {})
      .filter(([, n]) => n > 0)
      .sort((a, b) => b[1] - a[1])
      .slice(0, 5)
      .map(([typeErreur, frequence]) => ({ typeErreur: typeErreur.slice(0, 250), frequence }));

    let saved = 0;
    for (let index = 0; index < entries.length; index++) {
      const [fitMotionId, reps] = entries[index];
      const exercice = findExercice(fitMotionId);
      if (!exercice) continue;
      const share = totalReps > 0 ? reps / totalReps : 1 / entries.length;
      await apiClient.post("/seances", {
        exerciceId: exercice.id,
        dateHeure: localDateTime(new Date(record.date)),
        dureeSecondes: Math.round(record.durationSeconds * share),
        repetitionsTotales: reps,
        repetitionsValides: Math.min(reps, Math.round(reps * ratio)),
        source: "IA_CAMERA",
        // Les erreurs de posture sont rattachées au premier exercice de la séance
        erreursPosture: index === 0 ? erreursPosture : [],
      });
      saved += 1;
    }
    return saved;
  },
};

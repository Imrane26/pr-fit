"use client";

import * as React from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft, Trash2, Activity, AlertTriangle } from "lucide-react";
import { PageHeader } from "@/components/ui/page-header";
import { Skeleton } from "@/components/ui/skeleton";
import { useToast } from "@/components/ui/toast";
import { apiErrorMessage } from "@/services";
import { ApiSeance, coachApiService } from "@/services/coach-history";

function formatDuration(seconds: number) {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return m ? `${m} min ${String(s).padStart(2, "0")} s` : `${s} s`;
}

export default function CoachHistoryPage() {
  const queryClient = useQueryClient();
  const { showToast } = useToast();

  const seancesQuery = useQuery({ queryKey: ["seances"], queryFn: coachApiService.getSeances });
  const statsQuery = useQuery({ queryKey: ["seances-stats"], queryFn: coachApiService.getStats });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => coachApiService.deleteSeance(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["seances"] });
      queryClient.invalidateQueries({ queryKey: ["seances-stats"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
    },
    onError: (e) => showToast({ type: "error", title: "Suppression impossible", description: apiErrorMessage(e) }),
  });

  const sessions = seancesQuery.data;
  const stats = statsQuery.data;

  return (
    <div className="flex flex-col gap-6">
      <Link href="/coach" className="inline-flex w-fit items-center gap-2 text-sm font-semibold text-muted-foreground hover:text-foreground">
        <ArrowLeft className="h-4 w-4" />
        Retour au coach
      </Link>
      <PageHeader title="Historique des séances" description="Vos séances avec le coach virtuel, enregistrées sur votre compte." />

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Stat label="Séances" value={stats?.totalSeances} />
        <Stat label="Répétitions" value={stats?.totalRepetitions} />
        <Stat label="Minutes d'entraînement" value={stats ? Math.round(stats.dureeTotaleSecondes / 60) : undefined} />
        <Stat label="Réussite moyenne" value={stats ? Math.round(stats.tauxReussiteMoyenPourcent) : undefined} suffix=" %" />
      </div>

      {stats && stats.erreursFrequentes.length > 0 && (
        <div className="rounded-2xl border border-border bg-card p-5">
          <h2 className="flex items-center gap-2 font-display text-base font-bold">
            <AlertTriangle className="h-4 w-4 text-amber-500" />
            Erreurs de posture les plus fréquentes
          </h2>
          <ul className="mt-3 flex flex-wrap gap-2">
            {stats.erreursFrequentes.slice(0, 6).map((e) => (
              <li key={e.typeErreur} className="rounded-full bg-muted px-3 py-1.5 text-sm">
                {e.typeErreur} · <b>{e.totalOccurrences}</b>
              </li>
            ))}
          </ul>
        </div>
      )}

      {seancesQuery.isError ? (
        <div className="rounded-2xl border border-destructive/30 bg-destructive/10 p-4 text-sm text-destructive" role="alert">
          Impossible de charger l&apos;historique : {apiErrorMessage(seancesQuery.error)}
        </div>
      ) : seancesQuery.isLoading ? (
        <div className="flex flex-col gap-3">
          <Skeleton className="h-24 w-full rounded-2xl" />
          <Skeleton className="h-24 w-full rounded-2xl" />
        </div>
      ) : sessions && sessions.length === 0 ? (
        <div className="flex flex-col items-center gap-4 rounded-3xl border border-dashed border-border bg-card p-12 text-center">
          <span className="flex h-14 w-14 items-center justify-center rounded-2xl bg-lime-400 text-ink-900">
            <Activity className="h-7 w-7" />
          </span>
          <div>
            <h2 className="font-display text-xl font-bold">Aucune séance pour l&apos;instant</h2>
            <p className="mt-1 text-sm text-muted-foreground">Lancez votre première séance : vos résultats apparaîtront ici.</p>
          </div>
          <Link href="/coach" className="inline-flex h-11 items-center rounded-full btn-ink px-5 text-sm font-semibold">
            Démarrer une séance
          </Link>
        </div>
      ) : (
        <ul className="flex flex-col gap-3">
          {sessions?.map((session) => (
            <SessionRow
              key={session.id}
              session={session}
              deleting={deleteMutation.isPending && deleteMutation.variables === session.id}
              onDelete={() => deleteMutation.mutate(session.id)}
            />
          ))}
        </ul>
      )}
    </div>
  );
}

function SessionRow({ session, deleting, onDelete }: { session: ApiSeance; deleting: boolean; onDelete: () => void }) {
  const date = new Date(session.dateHeure);
  return (
    <li className="flex flex-col gap-4 rounded-2xl border border-border bg-card p-5 sm:flex-row sm:items-center">
      <div className="min-w-[200px]">
        <p className="font-semibold capitalize">
          {date.toLocaleDateString("fr-FR", { weekday: "long", day: "numeric", month: "long" })}
        </p>
        <p className="text-sm text-muted-foreground">
          {date.toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" })} · {formatDuration(session.dureeSecondes)} ·{" "}
          {session.source === "IA_CAMERA" ? "caméra" : "manuel"}
        </p>
      </div>
      <div className="flex flex-1 flex-wrap items-center gap-2">
        <span className="rounded-full bg-muted px-3 py-1.5 text-sm font-semibold">{session.nomExercice}</span>
        {session.erreursPosture.slice(0, 2).map((e) => (
          <span key={e.id} className="rounded-full border border-border px-3 py-1.5 text-xs text-muted-foreground">
            {e.typeErreur} ×{e.frequence}
          </span>
        ))}
      </div>
      <div className="flex items-center gap-4">
        <div className="text-right">
          <p className="font-display text-2xl font-bold tabular-nums">
            {session.repetitionsValides}
            <span className="text-base text-muted-foreground">/{session.repetitionsTotales}</span>
          </p>
          <p className="text-xs text-muted-foreground">rép. valides · {Math.round(session.tauxReussitePourcent)} %</p>
        </div>
        <button
          type="button"
          onClick={onDelete}
          disabled={deleting}
          className="rounded-full p-2 text-muted-foreground hover:bg-muted hover:text-destructive disabled:opacity-50"
          aria-label="Supprimer cette séance"
        >
          <Trash2 className="h-4 w-4" />
        </button>
      </div>
    </li>
  );
}

function Stat({ label, value, suffix = "" }: { label: string; value: number | undefined; suffix?: string }) {
  return (
    <div className="rounded-2xl border border-border bg-card p-5">
      <p className="text-sm text-muted-foreground">{label}</p>
      {value === undefined ? (
        <Skeleton className="mt-2 h-10 w-20" />
      ) : (
        <p className="mt-1 font-display text-4xl font-bold tabular-nums">
          {value}
          {suffix && <span className="text-xl text-muted-foreground">{suffix}</span>}
        </p>
      )}
    </div>
  );
}

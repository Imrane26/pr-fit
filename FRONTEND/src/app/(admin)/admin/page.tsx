"use client";

import React from "react";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { Users, Dumbbell, Activity, Apple, ArrowRight, type LucideIcon } from "lucide-react";
import { adminApiService } from "@/services/admin";
import { apiErrorMessage } from "@/services";
import { AdminCard, AdminError, AdminHeader } from "@/components/features/admin/admin-ui";

export default function AdminDashboardPage() {
  const { data, isLoading, isError, error } = useQuery({
    queryKey: ["admin-overview"],
    queryFn: adminApiService.getOverview,
  });

  return (
    <div className="space-y-8 animate-in fade-in-50 duration-300">
      <AdminHeader
        title="Vue d'ensemble"
        description="Chiffres réels de la plateforme NutriFit, lus depuis la base de données."
      />

      {isError && <AdminError message={apiErrorMessage(error)} />}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Kpi
          icon={Users}
          label="Utilisateurs"
          value={data?.users}
          hint={data ? `${data.activeUsers} actifs · ${data.admins} admin${data.admins > 1 ? "s" : ""}` : undefined}
          loading={isLoading}
        />
        <Kpi
          icon={Dumbbell}
          label="Salles référencées"
          value={data?.gyms}
          hint={data ? `Dans ${data.cities} ville${data.cities > 1 ? "s" : ""}` : undefined}
          loading={isLoading}
        />
        <Kpi icon={Activity} label="Exercices du coach" value={data?.exercices} hint="Reconnus par FitMotion" loading={isLoading} />
        <Kpi icon={Apple} label="Aliments en base" value={data?.aliments} hint="Créés lors des repas enregistrés" loading={isLoading} />
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <Shortcut
          href="/admin/users"
          icon={Users}
          title="Gérer les utilisateurs"
          text="Consulter les comptes, changer un rôle, désactiver un compte."
        />
        <Shortcut
          href="/admin/gyms"
          icon={Dumbbell}
          title="Gérer les salles de sport"
          text="Ajouter, modifier ou retirer une salle du catalogue."
        />
      </div>
    </div>
  );
}

function Kpi({
  icon: Icon,
  label,
  value,
  hint,
  loading,
}: {
  icon: LucideIcon;
  label: string;
  value?: number;
  hint?: string;
  loading: boolean;
}) {
  return (
    <AdminCard className="p-5">
      <div className="flex items-center justify-between">
        <p className="text-sm text-slate-400">{label}</p>
        <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-slate-800 text-rose-400">
          <Icon className="h-4 w-4" />
        </span>
      </div>
      {loading ? (
        <div className="mt-3 h-9 w-16 animate-pulse rounded-lg bg-slate-800" />
      ) : (
        <p className="mt-2 text-3xl font-bold tabular-nums text-white">{value ?? "—"}</p>
      )}
      {hint && <p className="mt-1 text-xs text-slate-500">{hint}</p>}
    </AdminCard>
  );
}

function Shortcut({ href, icon: Icon, title, text }: { href: string; icon: LucideIcon; title: string; text: string }) {
  return (
    <Link href={href} className="group">
      <AdminCard className="flex items-center gap-4 p-5 transition-colors group-hover:border-slate-600">
        <span className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-rose-600 text-white">
          <Icon className="h-5 w-5" />
        </span>
        <div className="flex-1">
          <p className="font-semibold text-white">{title}</p>
          <p className="text-sm text-slate-400">{text}</p>
        </div>
        <ArrowRight className="h-4 w-4 text-slate-500 transition-transform group-hover:translate-x-0.5 group-hover:text-white" />
      </AdminCard>
    </Link>
  );
}

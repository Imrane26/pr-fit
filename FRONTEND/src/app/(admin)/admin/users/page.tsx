"use client";

import * as React from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Search, ShieldCheck, UserRound, UserX } from "lucide-react";
import { adminApiService, AdminUser } from "@/services/admin";
import { apiErrorMessage } from "@/services";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/components/ui/toast";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { AdminButton, AdminCard, AdminError, AdminHeader, adminInputClass } from "@/components/features/admin/admin-ui";
import { cn } from "@/lib/utils";

export default function AdminUsersPage() {
  const { user: me } = useAuth();
  const { showToast } = useToast();
  const queryClient = useQueryClient();
  const [search, setSearch] = React.useState("");
  const [toDisable, setToDisable] = React.useState<AdminUser | null>(null);

  const { data: users = [], isLoading, isError, error } = useQuery({
    queryKey: ["admin-users"],
    queryFn: adminApiService.getUsers,
  });

  const refresh = () => {
    queryClient.invalidateQueries({ queryKey: ["admin-users"] });
    queryClient.invalidateQueries({ queryKey: ["admin-overview"] });
  };

  const roleMutation = useMutation({
    mutationFn: ({ id, role }: { id: number; role: AdminUser["role"] }) => adminApiService.updateRole(id, role),
    onSuccess: (u) => {
      refresh();
      showToast({
        type: "success",
        title: "Rôle mis à jour",
        description: `${u.firstName} ${u.lastName} est maintenant ${u.role === "ROLE_ADMIN" ? "administrateur" : "utilisateur"}.`,
      });
    },
    onError: (e) => showToast({ type: "error", title: "Modification impossible", description: apiErrorMessage(e) }),
  });

  const disableMutation = useMutation({
    mutationFn: (id: number) => adminApiService.disableUser(id),
    onSuccess: () => {
      refresh();
      setToDisable(null);
      showToast({ type: "success", title: "Compte désactivé", description: "L'utilisateur ne peut plus se connecter." });
    },
    onError: (e) => {
      setToDisable(null);
      showToast({ type: "error", title: "Désactivation impossible", description: apiErrorMessage(e) });
    },
  });

  const query = search.trim().toLowerCase();
  const filtered = users.filter((u) =>
    !query || `${u.firstName} ${u.lastName} ${u.email}`.toLowerCase().includes(query)
  );

  return (
    <div className="space-y-6 animate-in fade-in-50 duration-300">
      <AdminHeader
        title="Utilisateurs"
        description={`${users.length} compte${users.length > 1 ? "s" : ""} enregistré${users.length > 1 ? "s" : ""}.`}
        action={
          <div className="relative w-full sm:w-72">
            <Search className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-slate-500" />
            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Rechercher un nom ou un e-mail"
              className={cn(adminInputClass, "pl-9")}
              aria-label="Rechercher un utilisateur"
            />
          </div>
        }
      />

      {isError && <AdminError message={apiErrorMessage(error)} />}

      <AdminCard className="overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-800 text-xs uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-5 py-3 font-semibold">Utilisateur</th>
                <th className="px-5 py-3 font-semibold">Rôle</th>
                <th className="px-5 py-3 font-semibold">Statut</th>
                <th className="px-5 py-3 font-semibold">Inscription</th>
                <th className="px-5 py-3 text-right font-semibold">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {isLoading &&
                [0, 1, 2].map((i) => (
                  <tr key={i}>
                    <td colSpan={5} className="px-5 py-4">
                      <div className="h-6 animate-pulse rounded bg-slate-800" />
                    </td>
                  </tr>
                ))}
              {!isLoading && filtered.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-5 py-10 text-center text-slate-500">
                    Aucun utilisateur ne correspond à la recherche.
                  </td>
                </tr>
              )}
              {filtered.map((u) => {
                const isMe = me?.email === u.email;
                const isAdmin = u.role === "ROLE_ADMIN";
                return (
                  <tr key={u.id} className={cn(!u.enabled && "opacity-60")}>
                    <td className="px-5 py-3.5">
                      <p className="font-semibold text-white">
                        {u.firstName} {u.lastName}
                        {isMe && <span className="ml-2 text-xs font-normal text-slate-500">(vous)</span>}
                      </p>
                      <p className="text-xs text-slate-400">{u.email}</p>
                    </td>
                    <td className="px-5 py-3.5">
                      <span
                        className={cn(
                          "inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-semibold",
                          isAdmin ? "bg-rose-950 text-rose-300" : "bg-slate-800 text-slate-300"
                        )}
                      >
                        {isAdmin ? <ShieldCheck className="h-3.5 w-3.5" /> : <UserRound className="h-3.5 w-3.5" />}
                        {isAdmin ? "Administrateur" : "Utilisateur"}
                      </span>
                    </td>
                    <td className="px-5 py-3.5">
                      <span className={cn("text-xs font-semibold", u.enabled ? "text-emerald-400" : "text-slate-500")}>
                        {u.enabled ? "Actif" : "Désactivé"}
                      </span>
                    </td>
                    <td className="px-5 py-3.5 text-slate-400 tabular-nums">
                      {new Date(u.createdAt).toLocaleDateString("fr-FR", { day: "numeric", month: "short", year: "numeric" })}
                    </td>
                    <td className="px-5 py-3.5">
                      <div className="flex justify-end gap-2">
                        <AdminButton
                          variant="ghost"
                          disabled={isMe || !u.enabled || roleMutation.isPending}
                          onClick={() => roleMutation.mutate({ id: u.id, role: isAdmin ? "ROLE_USER" : "ROLE_ADMIN" })}
                        >
                          {isAdmin ? "Retirer admin" : "Passer admin"}
                        </AdminButton>
                        <AdminButton
                          variant="danger"
                          disabled={isMe || !u.enabled}
                          onClick={() => setToDisable(u)}
                          aria-label={`Désactiver ${u.firstName} ${u.lastName}`}
                        >
                          <UserX className="h-4 w-4" />
                        </AdminButton>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </AdminCard>

      <ConfirmDialog
        isOpen={toDisable !== null}
        title="Désactiver ce compte ?"
        description={
          toDisable
            ? `${toDisable.firstName} ${toDisable.lastName} ne pourra plus se connecter. Ses données sont conservées.`
            : ""
        }
        confirmLabel="Désactiver"
        variant="destructive"
        isLoading={disableMutation.isPending}
        onConfirm={() => toDisable && disableMutation.mutate(toDisable.id)}
        onCancel={() => setToDisable(null)}
      />
    </div>
  );
}

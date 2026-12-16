"use client";

import * as React from "react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ExternalLink, MapPin, Pencil, Plus, Star, Trash2, X } from "lucide-react";
import { adminApiService, AdminGym, GymPayload } from "@/services/admin";
import { apiErrorMessage } from "@/services";
import { useToast } from "@/components/ui/toast";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { AdminButton, AdminCard, AdminError, AdminHeader, adminInputClass } from "@/components/features/admin/admin-ui";

interface FormState {
  nom: string;
  adresse: string;
  ville: string;
  latitude: string;
  longitude: string;
  prixMensuel: string;
  equipements: string;
}

const EMPTY_FORM: FormState = { nom: "", adresse: "", ville: "", latitude: "", longitude: "", prixMensuel: "", equipements: "" };

function toForm(g: AdminGym): FormState {
  return {
    nom: g.nom,
    adresse: g.adresse,
    ville: g.ville,
    latitude: g.latitude?.toString() ?? "",
    longitude: g.longitude?.toString() ?? "",
    prixMensuel: String(g.prixMensuel),
    equipements: (g.equipements ?? []).join(", "),
  };
}

function toPayload(f: FormState): GymPayload {
  const num = (v: string) => (v.trim() === "" ? null : Number(v.replace(",", ".")));
  return {
    nom: f.nom.trim(),
    adresse: f.adresse.trim(),
    ville: f.ville.trim(),
    latitude: num(f.latitude),
    longitude: num(f.longitude),
    prixMensuel: Number(f.prixMensuel.replace(",", ".")),
    equipements: f.equipements
      .split(",")
      .map((e) => e.trim())
      .filter(Boolean),
  };
}

export default function AdminGymsPage() {
  return (
    <React.Suspense fallback={null}>
      <AdminGymsContent />
    </React.Suspense>
  );
}

function AdminGymsContent() {
  const searchParams = useSearchParams();
  const { showToast } = useToast();
  const queryClient = useQueryClient();

  // null = formulaire fermé, "new" = création, sinon id de la salle modifiée
  const [editing, setEditing] = React.useState<number | "new" | null>(null);
  const [form, setForm] = React.useState<FormState>(EMPTY_FORM);
  const [formError, setFormError] = React.useState<string | null>(null);
  const [toDelete, setToDelete] = React.useState<AdminGym | null>(null);

  const { data: gyms = [], isLoading, isError, error } = useQuery({
    queryKey: ["admin-gyms"],
    queryFn: adminApiService.getGyms,
  });

  const openEdit = React.useCallback((g: AdminGym) => {
    setEditing(g.id);
    setForm(toForm(g));
    setFormError(null);
  }, []);

  // Lien « Modifier » depuis la fiche d'une salle : /admin/gyms?edit=ID
  const editParam = searchParams.get("edit");
  React.useEffect(() => {
    if (!editParam || !gyms.length) return;
    const g = gyms.find((x) => String(x.id) === editParam);
    if (g) openEdit(g);
  }, [editParam, gyms, openEdit]);

  const refresh = () => {
    queryClient.invalidateQueries({ queryKey: ["admin-gyms"] });
    queryClient.invalidateQueries({ queryKey: ["admin-overview"] });
    queryClient.invalidateQueries({ queryKey: ["gyms"] });
  };

  const saveMutation = useMutation({
    mutationFn: (payload: GymPayload) =>
      editing === "new" || editing === null ? adminApiService.createGym(payload) : adminApiService.updateGym(editing, payload),
    onSuccess: (g) => {
      refresh();
      showToast({ type: "success", title: editing === "new" ? "Salle ajoutée" : "Salle modifiée", description: g.nom });
      setEditing(null);
    },
    onError: (e) => setFormError(apiErrorMessage(e, "Enregistrement impossible.")),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => adminApiService.deleteGym(id),
    onSuccess: () => {
      refresh();
      setToDelete(null);
      showToast({ type: "success", title: "Salle supprimée", description: "Elle n'apparaît plus dans le catalogue." });
    },
    onError: (e) => {
      setToDelete(null);
      showToast({ type: "error", title: "Suppression impossible", description: apiErrorMessage(e) });
    },
  });

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    const payload = toPayload(form);
    if (!payload.nom || !payload.adresse || !payload.ville) return setFormError("Le nom, l'adresse et la ville sont obligatoires.");
    if (!(payload.prixMensuel > 0)) return setFormError("Le prix mensuel doit être supérieur à 0.");
    if (Number.isNaN(payload.latitude) || Number.isNaN(payload.longitude))
      return setFormError("La latitude et la longitude doivent être des nombres.");
    saveMutation.mutate(payload);
  };

  const field = (key: keyof FormState) => ({
    value: form[key],
    onChange: (e: React.ChangeEvent<HTMLInputElement>) => setForm((f) => ({ ...f, [key]: e.target.value })),
  });

  return (
    <div className="space-y-6 animate-in fade-in-50 duration-300">
      <AdminHeader
        title="Salles de sport"
        description={`${gyms.length} salle${gyms.length > 1 ? "s" : ""} dans le catalogue.`}
        action={
          <AdminButton
            onClick={() => {
              setEditing("new");
              setForm(EMPTY_FORM);
              setFormError(null);
            }}
          >
            <Plus className="h-4 w-4" />
            Ajouter une salle
          </AdminButton>
        }
      />

      {isError && <AdminError message={apiErrorMessage(error)} />}

      {editing !== null && (
        <AdminCard className="p-6">
          <form onSubmit={submit} className="space-y-5" noValidate>
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-bold text-white">{editing === "new" ? "Nouvelle salle" : "Modifier la salle"}</h2>
              <button
                type="button"
                onClick={() => setEditing(null)}
                className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-800 hover:text-white"
                aria-label="Fermer le formulaire"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            {formError && <AdminError message={formError} />}
            <div className="grid gap-4 sm:grid-cols-2">
              <Field label="Nom" required>
                <input className={adminInputClass} placeholder="Fitness Park Maarif" {...field("nom")} />
              </Field>
              <Field label="Ville" required>
                <input className={adminInputClass} placeholder="Casablanca" {...field("ville")} />
              </Field>
              <Field label="Adresse" required className="sm:col-span-2">
                <input className={adminInputClass} placeholder="12 Boulevard d'Anfa" {...field("adresse")} />
              </Field>
              <Field label="Latitude">
                <input className={adminInputClass} inputMode="decimal" placeholder="33.5898" {...field("latitude")} />
              </Field>
              <Field label="Longitude">
                <input className={adminInputClass} inputMode="decimal" placeholder="-7.6322" {...field("longitude")} />
              </Field>
              <Field label="Prix mensuel (€)" required>
                <input className={adminInputClass} inputMode="decimal" placeholder="30" {...field("prixMensuel")} />
              </Field>
              <Field label="Équipements (séparés par des virgules)">
                <input className={adminInputClass} placeholder="Musculation, Cardio, Sauna" {...field("equipements")} />
              </Field>
            </div>
            <div className="flex justify-end gap-2">
              <AdminButton variant="ghost" onClick={() => setEditing(null)}>
                Annuler
              </AdminButton>
              <AdminButton type="submit" disabled={saveMutation.isPending}>
                {saveMutation.isPending ? "Enregistrement…" : "Enregistrer"}
              </AdminButton>
            </div>
          </form>
        </AdminCard>
      )}

      <AdminCard className="overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-800 text-xs uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-5 py-3 font-semibold">Salle</th>
                <th className="px-5 py-3 font-semibold">Prix</th>
                <th className="px-5 py-3 font-semibold">Note</th>
                <th className="px-5 py-3 font-semibold">Équipements</th>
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
              {!isLoading && gyms.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-5 py-10 text-center text-slate-500">
                    Aucune salle pour l&apos;instant. Ajoutez la première.
                  </td>
                </tr>
              )}
              {gyms.map((g) => (
                <tr key={g.id}>
                  <td className="px-5 py-3.5">
                    <p className="font-semibold text-white">{g.nom}</p>
                    <p className="flex items-center gap-1 text-xs text-slate-400">
                      <MapPin className="h-3 w-3" />
                      {g.adresse}, {g.ville}
                    </p>
                  </td>
                  <td className="px-5 py-3.5 tabular-nums text-slate-200">{Number(g.prixMensuel)} €/mois</td>
                  <td className="px-5 py-3.5">
                    <span className="inline-flex items-center gap-1 tabular-nums text-slate-200">
                      <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" />
                      {(g.noteMoyenne ?? 0).toFixed(1)}
                    </span>
                  </td>
                  <td className="max-w-[260px] px-5 py-3.5 text-xs text-slate-400">
                    {(g.equipements ?? []).join(", ") || "—"}
                  </td>
                  <td className="px-5 py-3.5">
                    <div className="flex justify-end gap-1">
                      <Link
                        href={`/gyms/${g.id}`}
                        className="inline-flex h-9 w-9 items-center justify-center rounded-lg text-slate-400 hover:bg-slate-800 hover:text-white"
                        aria-label={`Voir la fiche de ${g.nom}`}
                      >
                        <ExternalLink className="h-4 w-4" />
                      </Link>
                      <AdminButton variant="danger" onClick={() => openEdit(g)} aria-label={`Modifier ${g.nom}`}>
                        <Pencil className="h-4 w-4" />
                      </AdminButton>
                      <AdminButton variant="danger" onClick={() => setToDelete(g)} aria-label={`Supprimer ${g.nom}`}>
                        <Trash2 className="h-4 w-4" />
                      </AdminButton>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </AdminCard>

      <ConfirmDialog
        isOpen={toDelete !== null}
        title="Supprimer cette salle ?"
        description={toDelete ? `« ${toDelete.nom} » et ses avis seront retirés du catalogue. Cette action est définitive.` : ""}
        confirmLabel="Supprimer"
        variant="destructive"
        isLoading={deleteMutation.isPending}
        onConfirm={() => toDelete && deleteMutation.mutate(toDelete.id)}
        onCancel={() => setToDelete(null)}
      />
    </div>
  );
}

function Field({
  label,
  required,
  className,
  children,
}: {
  label: string;
  required?: boolean;
  className?: string;
  children: React.ReactNode;
}) {
  return (
    <label className={`block space-y-1.5 ${className ?? ""}`}>
      <span className="text-xs font-semibold text-slate-300">
        {label}
        {required && <span className="text-rose-400"> *</span>}
      </span>
      {children}
    </label>
  );
}

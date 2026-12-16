import * as React from "react";
import { AlertCircle } from "lucide-react";
import { cn } from "@/lib/utils";

/** Petits composants de l'espace d'administration (thème sombre) */

export function AdminHeader({ title, description, action }: { title: string; description: string; action?: React.ReactNode }) {
  return (
    <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-white">{title}</h1>
        <p className="mt-1 text-sm text-slate-400">{description}</p>
      </div>
      {action}
    </div>
  );
}

export function AdminCard({ className, children }: { className?: string; children: React.ReactNode }) {
  return <div className={cn("rounded-2xl border border-slate-800 bg-slate-900/60", className)}>{children}</div>;
}

export function AdminError({ message }: { message: string }) {
  return (
    <div className="flex items-center gap-2 rounded-xl border border-rose-900 bg-rose-950/50 p-4 text-sm text-rose-300" role="alert">
      <AlertCircle className="h-4 w-4 shrink-0" />
      {message}
    </div>
  );
}

export function AdminButton({
  variant = "primary",
  className,
  ...props
}: React.ButtonHTMLAttributes<HTMLButtonElement> & { variant?: "primary" | "ghost" | "danger" }) {
  return (
    <button
      type="button"
      className={cn(
        "inline-flex h-9 shrink-0 items-center justify-center gap-1.5 whitespace-nowrap rounded-lg px-3 text-sm font-semibold transition-colors disabled:pointer-events-none disabled:opacity-50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-rose-500",
        variant === "primary" && "bg-rose-600 text-white hover:bg-rose-500",
        variant === "ghost" && "border border-slate-700 text-slate-200 hover:bg-slate-800",
        variant === "danger" && "text-slate-400 hover:bg-rose-950 hover:text-rose-300",
        className
      )}
      {...props}
    />
  );
}

export const adminInputClass =
  "h-10 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 text-sm text-white placeholder:text-slate-500 focus:outline-none focus:ring-2 focus:ring-rose-500";

"use client";

import React, { createContext, useContext, useEffect, useState } from "react";
import { User, UserRole, UserProfile } from "@/types";
import { authService, LoginPayload, RegisterPayload } from "@/services";
import { authStorage } from "@/lib/auth";
import axios from "axios";

interface AuthContextType {
  user: User | null;
  role: UserRole | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (payload: LoginPayload) => Promise<User>;
  register: (payload: RegisterPayload) => Promise<User>;
  updateProfile: (profile: UserProfile & { firstName?: string; lastName?: string }) => Promise<void>;
  logout: () => Promise<void>;
  refreshProfile: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  // Sync token to httpOnly cookie for Next.js Route handlers / Middleware
  const syncSessionCookie = async (token: string, userData: User) => {
    try {
      await axios.post("/api/auth/session", { token, user: userData });
    } catch (e) {
      console.error("Erreur lors de la synchronisation de session cookie:", e);
    }
  };

  const clearSessionCookie = async () => {
    try {
      await axios.post("/api/auth/logout");
    } catch (e) {
      console.error("Erreur lors du clear du cookie:", e);
    }
  };

  const refreshProfile = async () => {
    try {
      const profile = await authService.getProfile();
      setUser(profile);
      authStorage.setUser(profile);
      const token = authStorage.getToken();
      if (token) {
        await syncSessionCookie(token, profile);
      }
    } catch (error) {
      console.error("Échec du rechargement du profil:", error);
    }
  };

  useEffect(() => {
    const initAuth = async () => {
      const storedToken = authStorage.getToken();
      const storedUser = authStorage.getUser<User>();

      if (storedUser) {
        setUser(storedUser);
      }

      if (storedToken) {
        try {
          const profile = await authService.getProfile();
          setUser(profile);
          authStorage.setUser(profile);
          await syncSessionCookie(storedToken, profile);
        } catch (error) {
          console.warn("Session expirée ou invalide");
          authStorage.clear();
          await clearSessionCookie();
          setUser(null);
        }
      }
      setIsLoading(false);
    };

    initAuth();
  }, []);

  /** Enregistre le jeton puis charge le profil complet (avec les objectifs nutritionnels du backend) */
  const openSession = async (token: string, fallbackUser: User) => {
    authStorage.setToken(token);
    let fullUser = fallbackUser;
    try {
      fullUser = { ...(await authService.getProfile()), profileCompleted: fallbackUser.profileCompleted };
    } catch {
      /* le profil de base renvoyé par la connexion suffit */
    }
    authStorage.setUser(fullUser);
    setUser(fullUser);
    await syncSessionCookie(token, fullUser);
    return fullUser;
  };

  const login = async (payload: LoginPayload) => {
    const data = await authService.login(payload);
    if (!data.token) throw new Error("Aucun jeton reçu du serveur.");
    return openSession(data.token, data.user);
  };

  const register = async (payload: RegisterPayload) => {
    const data = await authService.register(payload);
    return openSession(data.token, data.user);
  };

  const updateProfile = async (profileData: UserProfile & { firstName?: string; lastName?: string }) => {
    const updatedUser = await authService.updateProfile(profileData);
    setUser(updatedUser);
    authStorage.setUser(updatedUser);
  };

  const logout = async () => {
    authStorage.clear();
    await clearSessionCookie();
    setUser(null);
    if (typeof window !== "undefined") {
      window.location.href = "/login";
    }
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        role: user?.role || null,
        isLoading,
        isAuthenticated: !!user,
        login,
        register,
        updateProfile,
        logout,
        refreshProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth doit être utilisé au sein d'un AuthProvider");
  }
  return context;
}

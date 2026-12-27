import { useState } from "react";
import type { ReactNode } from "react";
import { api, loadSession, saveSession } from "../api/client";
import type { Session, User } from "../api/client";
import { AuthContext } from "./auth-context";

interface LoginResponse {
    token: string;
    user: User;
}

export default function AuthProvider({ children }: { children: ReactNode }) {
    const [session, setSession] = useState<Session | null>(loadSession());

    async function login(email: string, password: string) {
        const result = await api<LoginResponse>("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password }),
        });
        const next = { token: result.token, user: result.user };
        saveSession(next);
        setSession(next);
    }

    async function register(fullName: string, email: string, password: string) {
        await api("/api/auth/register", {
            method: "POST",
            body: JSON.stringify({ fullName, email, password }),
        });
        await login(email, password);
    }

    function logout() {
        saveSession(null);
        setSession(null);
    }

    return (
        <AuthContext.Provider value={{ user: session?.user ?? null, login, register, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

const BASE_URL = import.meta.env.VITE_API_BASE_URL as string;
const SESSION_KEY = "rms.session";

export type Role = "ADMIN" | "WAITER" | "KITCHEN" | "CASHIER" | "INVENTORY_MANAGER" | "CUSTOMER";

export interface User {
    id: number;
    fullName: string;
    email: string;
    role: Role;
}

export interface Session {
    token: string;
    user: User;
}

export interface PageResponse<T> {
    content: T[];
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
}

export class ApiError extends Error {
    status: number;
    constructor(message: string, status: number) {
        super(message);
        this.status = status;
    }
}

export function loadSession(): Session | null {
    try {
        const raw = sessionStorage.getItem(SESSION_KEY);
        return raw ? (JSON.parse(raw) as Session) : null;
    } catch {
        return null;
    }
}

export function saveSession(session: Session | null): void {
    try {
        if (session) sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
        else sessionStorage.removeItem(SESSION_KEY);
    } catch {
        /* storage unavailable: the user simply has to log in again */
    }
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
    const session = loadSession();
    const headers = new Headers(options.headers);
    if (options.body) headers.set("Content-Type", "application/json");
    if (session) headers.set("Authorization", `Bearer ${session.token}`);

    let response: Response;
    try {
        response = await fetch(`${BASE_URL}${path}`, { ...options, headers });
    } catch {
        throw new ApiError("Cannot reach the server. Is the gateway running?", 0);
    }

    if (!response.ok) {
        let message = `Request failed (${response.status})`;
        try {
            const problem = await response.json();
            message = problem.detail ?? problem.message ?? message;
        } catch {
            /* the body was not JSON */
        }
        if (response.status === 401 && session) {
            saveSession(null);
            window.location.href = "/login";
        }
        throw new ApiError(message, response.status);
    }
    if (response.status === 204) return undefined as T;
    return (await response.json()) as T;
}

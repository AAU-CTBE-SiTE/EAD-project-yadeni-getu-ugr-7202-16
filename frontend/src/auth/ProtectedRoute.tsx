import { Navigate } from "react-router-dom";
import type { ReactNode } from "react";
import { useAuth } from "./auth-context";
import type { Role } from "../api/client";

export default function ProtectedRoute({ roles, children }: { roles?: Role[]; children: ReactNode }) {
    const { user } = useAuth();
    if (!user) return <Navigate to="/login" replace />;
    if (roles && !roles.includes(user.role)) {
        return <p className="error">You do not have access to this page.</p>;
    }
    return <>{children}</>;
}

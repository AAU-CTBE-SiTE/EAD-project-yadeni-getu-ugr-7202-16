import { useState } from "react";
import type { FormEvent } from "react";
import { api } from "../api/client";
import type { Role, User } from "../api/client";

const ROLES: Role[] = ["WAITER", "KITCHEN", "CASHIER", "INVENTORY_MANAGER", "ADMIN"];

export default function StaffPage() {
    const [fullName, setFullName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [role, setRole] = useState<Role>("WAITER");
    const [message, setMessage] = useState<string | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    async function handleSubmit(event: FormEvent) {
        event.preventDefault();
        setMessage(null);
        setError(null);
        setLoading(true);
        try {
            const created = await api<User>("/api/users", {
                method: "POST",
                body: JSON.stringify({ fullName, email, password, role }),
            });
            setMessage(`Created ${created.fullName} (${created.role})`);
            setFullName("");
            setEmail("");
            setPassword("");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Could not create the account");
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="card narrow">
            <h1>Create staff account</h1>
            <form onSubmit={handleSubmit}>
                <label>
                    Full name
                    <input value={fullName} onChange={(e) => setFullName(e.target.value)} required />
                </label>
                <label>
                    Email
                    <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
                </label>
                <label>
                    Password
                    <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={8} />
                </label>
                <label>
                    Role
                    <select value={role} onChange={(e) => setRole(e.target.value as Role)}>
                        {ROLES.map((r) => (
                            <option key={r} value={r}>
                                {r}
                            </option>
                        ))}
                    </select>
                </label>
                {message && <p className="success">{message}</p>}
                {error && <p className="error">{error}</p>}
                <button type="submit" disabled={loading}>
                    {loading ? "Creating..." : "Create account"}
                </button>
            </form>
        </div>
    );
}

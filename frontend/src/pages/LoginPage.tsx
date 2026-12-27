import { useState } from "react";
import type { FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/auth-context";

export default function LoginPage() {
    const { login, register } = useAuth();
    const navigate = useNavigate();
    const [mode, setMode] = useState<"login" | "register">("login");
    const [fullName, setFullName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    async function handleSubmit(event: FormEvent) {
        event.preventDefault();
        setError(null);
        setLoading(true);
        try {
            if (mode === "login") await login(email, password);
            else await register(fullName, email, password);
            navigate("/dashboard");
        } catch (err) {
            setError(err instanceof Error ? err.message : "Something went wrong");
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-screen">
            <section className="auth-story">
                <div className="auth-brand"><span className="auth-brand-mark">✦</span><span>Gather & Grain</span></div>
                <div className="auth-story-content">
                    <div className="eyebrow">A BETTER WAY TO HOSPITALITY</div>
                    <h1>Good food.<br />Great moments.<br /><em>Seamlessly served.</em></h1>
                    <p>One thoughtful workspace to bring your restaurant team, menu and service together.</p>
                </div>
                <div className="auth-story-foot">CRAFTED FOR THE ART OF HOSPITALITY</div>
            </section>
            <section className="auth-form-side">
                <div className="auth-form-wrap">
                    <div className="auth-mobile-brand">Gather & Grain</div>
                    <div className="eyebrow">{mode === "login" ? "WELCOME BACK" : "GET STARTED"}</div>
                    <h2>{mode === "login" ? "Sign in to your workspace" : "Create your account"}</h2>
                    <p className="muted">{mode === "login" ? "Enter your details below to continue." : "Set up your account to get started."}</p>
                    <form onSubmit={handleSubmit}>
                        {mode === "register" && (
                            <label>
                                Full name
                                <input value={fullName} onChange={(e) => setFullName(e.target.value)} required />
                            </label>
                        )}
                        <label>
                            Email
                            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
                        </label>
                        <label>
                            Password
                            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={8} />
                        </label>
                        {error && <p className="error">{error}</p>}
                        <button type="submit" disabled={loading}>
                            {loading ? "Please wait..." : mode === "login" ? "Log in" : "Register"}
                        </button>
                    </form>
                    <div className="auth-switch">
                        {mode === "login" ? "New to Gather & Grain?" : "Already have an account?"}
                        <button className="link" onClick={() => setMode(mode === "login" ? "register" : "login")}>
                            {mode === "login" ? "Create account" : "Sign in"}
                        </button>
                    </div>
                    <p className="auth-legal">By continuing, you agree to use this workspace responsibly.</p>
                </div>
            </section>
        </div>
    );
}

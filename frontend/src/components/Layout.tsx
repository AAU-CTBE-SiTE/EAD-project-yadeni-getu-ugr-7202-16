import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/auth-context";
import type { Role } from "../api/client";
import {
    LayoutDashboard, UtensilsCrossed, ClipboardList, Sparkles, Users,
    LogOut, ChevronDown, ChefHat
} from "lucide-react";

interface NavItem {
    to: string;
    label: string;
    roles?: Role[];
    icon: typeof LayoutDashboard;
}

const NAV: NavItem[] = [
    { to: "/dashboard", label: "Dashboard", icon: LayoutDashboard },
    { to: "/menu", label: "Menu", icon: UtensilsCrossed },
    { to: "/orders", label: "Orders", roles: ["ADMIN", "WAITER", "KITCHEN", "CASHIER", "CUSTOMER"], icon: ClipboardList },
    { to: "/assistant", label: "AI Assistant", icon: Sparkles },
    { to: "/staff", label: "Staff", roles: ["ADMIN"], icon: Users },
];

export default function Layout() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    function handleLogout() {
        logout();
        navigate("/login");
    }

    return (
        <div className="app-shell">
            <aside className="sidebar">
                <div className="brand">
                    <div className="brand-mark"><ChefHat size={23} strokeWidth={2.2} /></div>
                    <div><strong>Gather & Grain</strong><span>RESTAURANT OS</span></div>
                </div>
                <div className="nav-caption">WORKSPACE</div>
                <nav className="side-nav">
                    {NAV.filter((item) => !item.roles || (user && item.roles.includes(user.role))).map((item) => {
                        const Icon = item.icon;
                        return (
                            <NavLink key={item.to} to={item.to} className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}>
                                <Icon size={19} strokeWidth={1.9} /><span>{item.label}</span>
                            </NavLink>
                        );
                    })}
                </nav>
                <div className="sidebar-bottom">
                    <div className="help-card">
                        <div className="help-icon"><Sparkles size={17} /></div>
                        <strong>Need a hand?</strong>
                        <p>Your AI assistant is ready to help with orders and menu questions.</p>
                        <NavLink to="/assistant">Ask assistant <span>↗</span></NavLink>
                    </div>
                    <button className="logout-button" onClick={handleLogout}><LogOut size={18} /> Sign out</button>
                </div>
            </aside>

            <div className="main-shell">
                <header className="topbar">
                    <div className="breadcrumb"><span>Workspace</span><b>/</b><strong>{NAV.find((n) => n.to === window.location.pathname)?.label ?? "Restaurant"}</strong></div>
                    <div className="topbar-actions">
                        <div className="profile-chip">
                            <div className="avatar">{user?.fullName?.charAt(0).toUpperCase() ?? "U"}</div>
                            <div className="profile-copy"><strong>{user?.fullName}</strong><span>{user?.role?.replaceAll("_", " ")}</span></div>
                            <ChevronDown size={15} className="profile-chevron" />
                        </div>
                    </div>
                </header>
                <main className="page-content"><Outlet /></main>
                <footer className="app-footer"><span>© {new Date().getFullYear()} Gather & Grain</span><span>Made for great hospitality <span className="footer-heart">♥</span></span></footer>
            </div>
        </div>
    );
}

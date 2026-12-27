import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import type { PageResponse, Role } from "../api/client";
import type { Order, OrderStatus } from "../api/types";
import { useAuth } from "../auth/auth-context";
import StatusBadge from "../components/StatusBadge";
import { ArrowUpRight, Clock3, Plus, UtensilsCrossed } from "lucide-react";

interface Queue {
    title: string;
    status?: OrderStatus;
}

const QUEUES: Record<Role, Queue[]> = {
    ADMIN: [
        { title: "Pending", status: "PENDING" },
        { title: "Preparing", status: "PREPARING" },
        { title: "Ready", status: "READY" },
        { title: "Served, awaiting payment", status: "SERVED" },
        { title: "Paid", status: "PAID" },
    ],
    WAITER: [
        { title: "Waiting for confirmation", status: "PENDING" },
        { title: "Ready to serve", status: "READY" },
    ],
    KITCHEN: [
        { title: "To prepare", status: "CONFIRMED" },
        { title: "In preparation", status: "PREPARING" },
    ],
    CASHIER: [{ title: "Ready for payment", status: "SERVED" }],
    INVENTORY_MANAGER: [],
    CUSTOMER: [{ title: "My latest orders" }],
};

function QueueCard({ title, status }: Queue) {
    const [data, setData] = useState<PageResponse<Order> | null>(null);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        let active = true;
        async function load() {
            try {
                const params = new URLSearchParams({ size: "5" });
                if (status) params.set("status", status);
                const result = await api<PageResponse<Order>>(`/api/orders?${params.toString()}`);
                if (active) {
                    setData(result);
                    setError(null);
                }
            } catch (err) {
                if (active) setError(err instanceof Error ? err.message : "Could not load orders");
            }
        }
        load();
        const timer = setInterval(load, 15000);
        return () => {
            active = false;
            clearInterval(timer);
        };
    }, [status]);

    return (
        <div className="card queue-card">
            <div className="row">
                <h3>{title}</h3>
                {data && <span className="badge">{data.totalElements}</span>}
            </div>
            {!data && !error && <p className="muted">Loading...</p>}
            {error && <p className="error">{error}</p>}
            {data && data.content.length === 0 && <p className="muted">Nothing here right now.</p>}
            {data?.content.map((order) => (
                <div key={order.id} className="queue-item">
                    <Link to={`/orders/${order.id}`}>
                        #{order.id}
                        {order.tableNumber ? ` - table ${order.tableNumber}` : ""}
                    </Link>
                    <span>{order.total} ETB</span>
                    <StatusBadge status={order.status} />
                </div>
            ))}
        </div>
    );
}

export default function DashboardPage() {
    const { user } = useAuth();
    if (!user) return null;
    const queues = QUEUES[user.role];

    return (
        <div className="dashboard-page">
            <section className="welcome-panel">
                <div>
                    <div className="eyebrow">YOUR RESTAURANT AT A GLANCE</div>
                    <h1>Good day, {user.fullName.split(" ")[0]} <span className="wave">✦</span></h1>
                    <p>Here’s what’s happening in your restaurant today.</p>
                    <div className="welcome-actions">
                        <Link className="button" to="/orders"><Plus size={16} /> Manage orders</Link>
                        <Link className="text-action" to="/menu">Explore menu <ArrowUpRight size={15} /></Link>
                    </div>
                </div>
                <div className="welcome-art"><div className="art-circle"><UtensilsCrossed size={45} /></div><span className="art-spark spark-one">✦</span><span className="art-spark spark-two">✧</span></div>
            </section>
            <div className="section-heading"><div><h2>Live order activity</h2><p className="muted">Signed in as {user.role.replaceAll("_", " ")} · Refreshes automatically</p></div><div className="live-label"><span /> LIVE UPDATES</div></div>
            {queues.length === 0 && <p className="muted">Inventory screens are not part of this version. You can still browse the menu.</p>}
            <div className="grid dashboard-grid">
                {queues.map((queue) => (
                    <QueueCard key={queue.title} title={queue.title} status={queue.status} />
                ))}
            </div>
            <div className="dashboard-note"><Clock3 size={16} /><span>Order information refreshes automatically every 15 seconds.</span></div>
        </div>
    );
}

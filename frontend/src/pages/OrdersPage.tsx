import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import type { PageResponse } from "../api/client";
import type { Order, OrderStatus } from "../api/types";
import { useAuth } from "../auth/auth-context";
import StatusBadge from "../components/StatusBadge";

const STATUSES: OrderStatus[] = ["PENDING", "CONFIRMED", "PREPARING", "READY", "SERVED", "PAID", "CANCELLED"];

export default function OrdersPage() {
    const { user } = useAuth();
    const [orders, setOrders] = useState<PageResponse<Order> | null>(null);
    const [status, setStatus] = useState("");
    const [page, setPage] = useState(0);
    const [error, setError] = useState<string | null>(null);

    const canCreate = user && ["ADMIN", "WAITER", "CUSTOMER"].includes(user.role);

    useEffect(() => {
        let active = true;
        const params = new URLSearchParams({ page: String(page), size: "8" });
        if (status) params.set("status", status);
        api<PageResponse<Order>>(`/api/orders?${params.toString()}`)
            .then((result) => {
                if (active) {
                    setOrders(result);
                    setError(null);
                }
            })
            .catch((err: Error) => {
                if (active) setError(err.message);
            });
        return () => {
            active = false;
        };
    }, [status, page]);

    return (
        <div>
            <div className="row">
                <h1>Orders</h1>
                {canCreate && (
                    <Link className="button" to="/orders/new">
                        New order
                    </Link>
                )}
            </div>
            <div className="filters">
                <select
                    value={status}
                    onChange={(e) => {
                        setStatus(e.target.value);
                        setPage(0);
                    }}
                >
                    <option value="">All statuses</option>
                    {STATUSES.map((s) => (
                        <option key={s} value={s}>
                            {s}
                        </option>
                    ))}
                </select>
            </div>

            {!orders && !error && <p>Loading...</p>}
            {error && <p className="error">{error}</p>}
            {orders && orders.content.length === 0 && <p>No orders found.</p>}

            {orders && orders.content.length > 0 && (
                <table>
                    <thead>
                    <tr>
                        <th>#</th>
                        <th>Table</th>
                        <th>Status</th>
                        <th>Total</th>
                        <th>Created</th>
                    </tr>
                    </thead>
                    <tbody>
                    {orders.content.map((o) => (
                        <tr key={o.id}>
                            <td>
                                <Link to={`/orders/${o.id}`}>#{o.id}</Link>
                            </td>
                            <td>{o.tableNumber ?? "-"}</td>
                            <td>
                                <StatusBadge status={o.status} />
                            </td>
                            <td>{o.total} ETB</td>
                            <td>{new Date(o.createdAt).toLocaleString()}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}

            {orders && orders.totalPages > 1 && (
                <div className="pager">
                    <button disabled={page === 0} onClick={() => setPage(page - 1)}>
                        Previous
                    </button>
                    <span>
            Page {orders.page + 1} of {orders.totalPages}
          </span>
                    <button disabled={page + 1 >= orders.totalPages} onClick={() => setPage(page + 1)}>
                        Next
                    </button>
                </div>
            )}
        </div>
    );
}

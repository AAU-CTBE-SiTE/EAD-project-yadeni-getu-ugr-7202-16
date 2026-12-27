import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../api/client";
import type { Role } from "../api/client";
import type { Order, OrderStatus, Payment } from "../api/types";
import { useAuth } from "../auth/auth-context";
import StatusBadge from "../components/StatusBadge";

interface Action {
    label: string;
    path: string;
    roles: Role[];
    from: OrderStatus[];
    danger?: boolean;
}

const ACTIONS: Action[] = [
    { label: "Confirm", path: "confirm", roles: ["ADMIN", "WAITER"], from: ["PENDING"] },
    { label: "Start preparing", path: "prepare", roles: ["ADMIN", "KITCHEN"], from: ["CONFIRMED"] },
    { label: "Mark ready", path: "ready", roles: ["ADMIN", "KITCHEN"], from: ["PREPARING"] },
    { label: "Mark served", path: "serve", roles: ["ADMIN", "WAITER"], from: ["READY"] },
    {
        label: "Cancel order",
        path: "cancel",
        roles: ["ADMIN", "WAITER", "CUSTOMER"],
        from: ["PENDING", "CONFIRMED"],
        danger: true,
    },
];

export default function OrderDetailPage() {
    const { id } = useParams();
    const { user } = useAuth();
    const [order, setOrder] = useState<Order | null>(null);
    const [payment, setPayment] = useState<Payment | null>(null);
    const [loaded, setLoaded] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [actionError, setActionError] = useState<string | null>(null);
    const [method, setMethod] = useState("CASH");
    const [discount, setDiscount] = useState("0");

    const [reloadKey, setReloadKey] = useState(0);

    useEffect(() => {
        let active = true;
        api<Order>(`/api/orders/${id}`)
            .then(async (result) => {
                const receipt = result.status === "PAID" ? await api<Payment>(`/api/orders/${id}/payment`) : null;
                if (active) {
                    setOrder(result);
                    setPayment(receipt);
                    setError(null);
                    setLoaded(true);
                }
            })
            .catch((err: Error) => {
                if (active) {
                    setError(err.message);
                    setLoaded(true);
                }
            });
        return () => {
            active = false;
        };
    }, [id, reloadKey]);

    async function runAction(path: string) {
        setActionError(null);
        try {
            setOrder(await api<Order>(`/api/orders/${id}/${path}`, { method: "POST" }));
        } catch (err) {
            setActionError(err instanceof Error ? err.message : "Action failed");
        }
    }

    async function pay(event: FormEvent) {
        event.preventDefault();
        setActionError(null);
        try {
            await api<Payment>(`/api/orders/${id}/pay`, {
                method: "POST",
                body: JSON.stringify({ method, discount: Number(discount) || 0 }),
            });
            setReloadKey((k) => k + 1);
        } catch (err) {
            setActionError(err instanceof Error ? err.message : "Payment failed");
        }
    }

    if (!loaded) return <p>Loading...</p>;
    if (error || !order || !user) return <p className="error">{error ?? "Order not found"}</p>;

    const visibleActions = ACTIONS.filter(
        (a) =>
            a.roles.includes(user.role) &&
            a.from.includes(order.status) &&
            !(user.role === "CUSTOMER" && a.path === "cancel" && order.status !== "PENDING"),
    );
    const canPay = order.status === "SERVED" && (user.role === "ADMIN" || user.role === "CASHIER");

    return (
        <div>
            <p>
                <Link to="/orders">Back to orders</Link>
            </p>
            <h1>
                Order #{order.id} <StatusBadge status={order.status} />
            </h1>
            <p className="muted">
                Table: {order.tableNumber ?? "none"} | Created: {new Date(order.createdAt).toLocaleString()}
            </p>

            <table>
                <thead>
                <tr>
                    <th>Food</th>
                    <th>Unit price</th>
                    <th>Quantity</th>
                    <th>Subtotal</th>
                </tr>
                </thead>
                <tbody>
                {order.items.map((item) => (
                    <tr key={item.foodId}>
                        <td>{item.foodName}</td>
                        <td>{item.unitPrice} ETB</td>
                        <td>{item.quantity}</td>
                        <td>{item.subtotal} ETB</td>
                    </tr>
                ))}
                </tbody>
                <tfoot>
                <tr>
                    <td colSpan={3}>
                        <strong>Total</strong>
                    </td>
                    <td>
                        <strong>{order.total} ETB</strong>
                    </td>
                </tr>
                </tfoot>
            </table>

            {actionError && <p className="error">{actionError}</p>}

            {visibleActions.length > 0 && (
                <div className="actions">
                    {visibleActions.map((a) => (
                        <button key={a.path} className={a.danger ? "danger" : ""} onClick={() => runAction(a.path)}>
                            {a.label}
                        </button>
                    ))}
                </div>
            )}

            {canPay && (
                <form className="card pay" onSubmit={pay}>
                    <h3>Record payment</h3>
                    <label>
                        Method
                        <select value={method} onChange={(e) => setMethod(e.target.value)}>
                            <option value="CASH">Cash</option>
                            <option value="MOBILE_MONEY">Mobile money</option>
                            <option value="CARD">Card</option>
                        </select>
                    </label>
                    <label>
                        Discount (ETB)
                        <input type="number" min={0} value={discount} onChange={(e) => setDiscount(e.target.value)} />
                    </label>
                    <button type="submit">Pay</button>
                </form>
            )}

            {payment && (
                <div className="card pay">
                    <h3>Receipt</h3>
                    <p>Subtotal: {payment.subtotal} ETB</p>
                    <p>Discount: {payment.discount} ETB</p>
                    <p>Tax: {payment.tax} ETB</p>
                    <p>
                        <strong>Final amount: {payment.finalAmount} ETB</strong> ({payment.method})
                    </p>
                    <p className="muted">Paid: {new Date(payment.paidAt).toLocaleString()}</p>
                </div>
            )}
        </div>
    );
}

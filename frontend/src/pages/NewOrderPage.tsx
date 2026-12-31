import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { api } from "../api/client";
import type { PageResponse } from "../api/client";
import type { Food, Order, TableInfo } from "../api/types";
import { useAuth } from "../auth/auth-context";

export default function NewOrderPage() {
    const { user } = useAuth();
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const foodIdFromUrl = Number(searchParams.get("foodId"));
    const isStaff = user?.role === "ADMIN" || user?.role === "WAITER";

    const [foods, setFoods] = useState<Food[] | null>(null);
    const [tables, setTables] = useState<TableInfo[]>([]);
    const [quantities, setQuantities] = useState<Record<number, number>>({});
    const [tableId, setTableId] = useState("");
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        api<PageResponse<Food>>("/api/foods?available=true&size=100")
            .then((result) => {
                setFoods(result.content);

                const selectedFood = result.content.find(
                    (food) => food.id === foodIdFromUrl
                );

                if (selectedFood) {
                    setQuantities((previous) => ({
                        ...previous,
                        [selectedFood.id]: 1,
                    }));
                }
            })
            .catch((err: Error) => setError(err.message));

        if (isStaff) {
            api<TableInfo[]>("/api/tables")
                .then(setTables)
                .catch((err: Error) => setError(err.message));
        }
    }, [isStaff, foodIdFromUrl]);

    const selected = (foods ?? []).filter((f) => (quantities[f.id] ?? 0) > 0);
    const previewTotal = selected.reduce((sum, f) => sum + f.price * quantities[f.id], 0);

    function setQuantity(id: number, value: number) {
        setQuantities({ ...quantities, [id]: Math.max(0, value) });
    }

    async function submit() {
        setError(null);
        setSubmitting(true);
        try {
            const order = await api<Order>("/api/orders", {
                method: "POST",
                body: JSON.stringify({
                    tableId: tableId ? Number(tableId) : null,
                    items: selected.map((f) => ({ foodId: f.id, quantity: quantities[f.id] })),
                }),
            });
            navigate(`/orders/${order.id}`);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Could not create the order");
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <div>
            <h1>New order</h1>
            {!foods && !error && <p>Loading menu...</p>}
            {error && <p className="error">{error}</p>}

            {isStaff && (
                <label className="inline">
                    Table
                    <select value={tableId} onChange={(e) => setTableId(e.target.value)}>
                        <option value="">No table (take-away)</option>
                        {tables
                            .filter((t) => t.status === "AVAILABLE" || t.status === "OCCUPIED")
                            .map((t) => (
                                <option key={t.id} value={t.id}>
                                    Table {t.number} ({t.capacity} seats, {t.status})
                                </option>
                            ))}
                    </select>
                </label>
            )}

            {foods && foods.length === 0 && <p>No foods are available right now.</p>}
            {foods && foods.length > 0 && (
                <table>
                    <thead>
                    <tr>
                        <th>Food</th>
                        <th>Price</th>
                        <th>Quantity</th>
                    </tr>
                    </thead>
                    <tbody>
                    {foods.map((f) => (
                        <tr key={f.id}>
                            <td>{f.name}</td>
                            <td>{f.price} ETB</td>
                            <td>
                                <input
                                    type="number"
                                    min={0}
                                    value={quantities[f.id] ?? 0}
                                    onChange={(e) => setQuantity(f.id, Number(e.target.value))}
                                />
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}

            <p>
                <strong>Estimated total: {previewTotal} ETB</strong>{" "}
                <span className="muted">(the server calculates the final total)</span>
            </p>
            <button disabled={selected.length === 0 || submitting} onClick={submit}>
                {submitting ? "Placing order..." : "Place order"}
            </button>
        </div>
    );
}
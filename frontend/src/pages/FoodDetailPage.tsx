
import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { ArrowLeft, Utensils } from "lucide-react";
import { api } from "../api/client";
import type { Food } from "../api/types";
import { useAuth } from "../auth/auth-context";

export default function FoodDetailPage() {
    const { id } = useParams();
    const navigate = useNavigate();
    const { user } = useAuth();

    const [food, setFood] = useState<Food | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        let active = true;

        api<Food>(`/api/foods/${id}`)
            .then((result) => {
                if (active) setFood(result);
            })
            .catch((err: Error) => {
                if (active) setError(err.message);
            })
            .finally(() => {
                if (active) setLoading(false);
            });

        return () => {
            active = false;
        };
    }, [id]);

    const canOrder =
        user?.role === "ADMIN" ||
        user?.role === "WAITER" ||
        user?.role === "CUSTOMER";

    if (loading) return <p>Loading food details...</p>;
    if (error || !food) {
        return <p className="error">{error ?? "Food not found."}</p>;
    }

    return (
        <div>
            <Link to="/menu" className="food-back">
                <ArrowLeft size={16} /> Back to menu
            </Link>

            <div className="food-detail card">
                <div className="food-detail-art">
                    <Utensils size={65} />
                </div>

                <div className="food-detail-info">
                    <span className="food-category">{food.categoryName}</span>

                    <h1>{food.name}</h1>

                    <p className="muted">
                        {food.description || "Freshly prepared in our kitchen."}
                    </p>

                    <div className="food-detail-price">
                        {food.price} <small>ETB</small>
                    </div>

                    <p>
                        Availability:{" "}
                        <span className={`badge ${food.available ? "on" : "off"}`}>
                            {food.available ? "Available" : "Currently unavailable"}
                        </span>
                    </p>

                    {canOrder && (
                        <button
                            disabled={!food.available}
                            onClick={() =>
                                navigate(`/orders/new?foodId=${food.id}`)
                            }
                        >
                            {food.available ? "Order this food" : "Currently unavailable"}
                        </button>
                    )}
                </div>
            </div>
        </div>
    );
}

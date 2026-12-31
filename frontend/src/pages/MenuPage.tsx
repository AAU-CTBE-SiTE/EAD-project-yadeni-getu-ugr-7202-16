import { useEffect, useState } from "react";
import { api } from "../api/client";
import type { PageResponse } from "../api/client";
import type { Food } from "../api/types";
import { Search, Utensils } from "lucide-react";
import { Link } from "react-router-dom";

interface Category {
    id: number;
    name: string;
}

export default function MenuPage() {
    const [foods, setFoods] = useState<PageResponse<Food> | null>(null);
    const [categories, setCategories] = useState<Category[]>([]);
    const [name, setName] = useState("");
    const [categoryId, setCategoryId] = useState("");
    const [page, setPage] = useState(0);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        api<Category[]>("/api/categories").then(setCategories).catch(() => setCategories([]));
    }, []);

    useEffect(() => {
        let active = true;
        const params = new URLSearchParams({ page: String(page), size: "6" });
        if (name.trim()) params.set("name", name.trim());
        if (categoryId) params.set("categoryId", categoryId);
        api<PageResponse<Food>>(`/api/foods?${params.toString()}`)
            .then((result) => {
                if (active) {
                    setFoods(result);
                    setError(null);
                }
            })
            .catch((err: Error) => {
                if (active) setError(err.message);
            });
        return () => {
            active = false;
        };
    }, [name, categoryId, page]);

    return (
        <div>
            <div className="page-heading">
                <div>
                    <div className="eyebrow">FRESH FROM THE KITCHEN</div>
                    <h1>Our menu</h1>
                    <p className="muted">Discover dishes and manage what’s available to your guests.</p>
                </div>
                <div className="menu-count">
                    {foods?.totalElements ?? "—"} <span>menu items</span>
                </div>
            </div>

            <div className="filters menu-filters">
                <div className="search-field">
                    <Search size={17} />
                    <input
                        placeholder="Search dishes..."
                        value={name}
                        onChange={(e) => {
                            setName(e.target.value);
                            setPage(0);
                        }}
                    />
                </div>
                <select
                    value={categoryId}
                    onChange={(e) => {
                        setCategoryId(e.target.value);
                        setPage(0);
                    }}
                >
                    <option value="">All categories</option>
                    {categories.map((c) => (
                        <option key={c.id} value={c.id}>
                            {c.name}
                        </option>
                    ))}
                </select>
            </div>

            {!foods && !error && <p>Loading...</p>}
            {error && <p className="error">{error}</p>}
            {foods && foods.content.length === 0 && <p>No foods found.</p>}

            <div className="grid">
                {foods?.content.map((food) => (
                    <Link
                        to={`/menu/${food.id}`}
                        className="card food-card food-card-link"
                        key={food.id}
                    >
                        <div className="food-art">
                            <div className="food-art-icon">
                                <Utensils size={28} />
                            </div>
                            <span>{food.categoryName}</span>
                        </div>

                        <div className="food-card-body">
                            <div className="row">
                                <span className="food-category">{food.categoryName}</span>
                                {!food.available && (
                                    <span className="badge off">Unavailable</span>
                                )}
                            </div>

                            <h3>{food.name}</h3>

                            <p className="muted food-description">
                                {food.description || "Prepared fresh in our kitchen."}
                            </p>

                            <div className="food-price">
                                {food.price} <small>ETB</small>
                            </div>

                            <span className="food-view-details">View details →</span>
                        </div>
                    </Link>
                ))}
            </div>

            {foods && foods.totalPages > 1 && (
                <div className="pager">
                    <button disabled={page === 0} onClick={() => setPage(page - 1)}>
                        Previous
                    </button>
                    <span>
                        Page {foods.page + 1} of {foods.totalPages}
                    </span>
                    <button disabled={page + 1 >= foods.totalPages} onClick={() => setPage(page + 1)}>
                        Next
                    </button>
                </div>
            )}
        </div>
    );
}
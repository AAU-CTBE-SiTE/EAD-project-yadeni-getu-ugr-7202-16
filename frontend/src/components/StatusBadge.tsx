import type { OrderStatus } from "../api/types";

export default function StatusBadge({ status }: { status: OrderStatus }) {
    return <span className={`status ${status.toLowerCase()}`}>{status}</span>;
}

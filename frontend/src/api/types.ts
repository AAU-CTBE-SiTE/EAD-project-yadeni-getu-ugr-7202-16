export type OrderStatus = "PENDING" | "CONFIRMED" | "PREPARING" | "READY" | "SERVED" | "PAID" | "CANCELLED";

export interface OrderItem {
    foodId: number;
    foodName: string;
    unitPrice: number;
    quantity: number;
    subtotal: number;
}

export interface Order {
    id: number;
    status: OrderStatus;
    tableId: number | null;
    tableNumber: number | null;
    customerId: number | null;
    createdBy: number;
    total: number;
    createdAt: string;
    items: OrderItem[];
}

export interface Payment {
    orderId: number;
    subtotal: number;
    discount: number;
    tax: number;
    finalAmount: number;
    method: string;
    paidAt: string;
}

export interface TableInfo {
    id: number;
    number: number;
    capacity: number;
    status: string;
}

export interface Food {
    id: number;
    name: string;
    description: string;
    price: number;
    available: boolean;
    categoryId: number;
    categoryName: string;
}

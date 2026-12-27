package com.restaurant.aiservice.tool;

import com.restaurant.aiservice.client.ServiceClient;
import com.restaurant.aiservice.dto.ToolCallLog;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class RestaurantTools {

    private static final String MENU = "menu-inventory-service";
    private static final String ORDERS = "order-service";

    private final ServiceClient client;

    public RestaurantTools(ServiceClient client) { this.client = client; }

    @Tool(description = "Search the restaurant menu. Returns foods with id, name, description, price in ETB, "
            + "availability and category. Leave the name empty to list all foods.")
    public String searchMenu(@ToolParam(description = "Part of the food name, for example 'pizza'", required = false) String name,
                             ToolContext context) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("name", name);
        query.put("size", 20);
        return call(context, "searchMenu", "name=" + name, MENU, "/api/foods", query);
    }

    @Tool(description = "List the most recent orders the signed-in user is allowed to see. Customers only see their "
            + "own orders. Optionally filter by status: PENDING, CONFIRMED, PREPARING, READY, SERVED, PAID, CANCELLED.")
    public String getOrders(@ToolParam(description = "Order status filter", required = false) String status,
                            ToolContext context) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("status", status);
        query.put("size", 10);
        return call(context, "getOrders", "status=" + status, ORDERS, "/api/orders", query);
    }

    @Tool(description = "Get the full details of one order by its numeric id, including items and total in ETB.")
    public String getOrder(@ToolParam(description = "The order id") Long orderId, ToolContext context) {
        return call(context, "getOrder", "orderId=" + orderId, ORDERS, "/api/orders/" + orderId, Map.of());
    }

    @Tool(description = "Get the payment of one paid order by its id: subtotal, discount, tax and final amount in ETB.")
    public String getOrderPayment(@ToolParam(description = "The order id") Long orderId, ToolContext context) {
        return call(context, "getOrderPayment", "orderId=" + orderId, ORDERS,
                "/api/orders/" + orderId + "/payment", Map.of());
    }

    @SuppressWarnings("unchecked")
    private String call(ToolContext context, String tool, String arguments,
                        String service, String path, Map<String, Object> query) {
        String token = (String) context.getContext().get("token");
        List<ToolCallLog> calls = (List<ToolCallLog>) context.getContext().get("calls");
        long start = System.currentTimeMillis();
        String body = client.get(service, path, query, token);
        boolean success = body != null && !body.startsWith("{\"error\"");
        calls.add(new ToolCallLog(tool, arguments, success, System.currentTimeMillis() - start));
        return body;
    }
}
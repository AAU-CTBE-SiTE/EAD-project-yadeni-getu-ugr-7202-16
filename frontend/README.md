# Restaurant Management - Frontend

React 19 + Vite + TypeScript client for the Restaurant Management microservices system.

## Run locally
```bash
cp .env.example .env      # VITE_API_BASE_URL points at the API Gateway
npm install
npm run dev               # http://localhost:5173
```

## Checks
```bash
npm run build             # type-check and production build
npm run lint
```

## Rules this client follows
- All requests go through the API Gateway; the base URL comes from `VITE_API_BASE_URL`.
- The JWT is kept in `sessionStorage` (cleared when the tab closes, never sent automatically).
- Routes are protected, and the UI hides actions the user's role cannot perform. The backend enforces the same rules.
- Every screen shows loading, empty and error states with the backend's own message.

## Screens
| Route | Roles |
|---|---|
| /login | everyone |
| /dashboard | all roles (role-specific order queues) |
| /menu | all roles (search, category filter, pagination) |
| /orders, /orders/:id | ADMIN, WAITER, KITCHEN, CASHIER, CUSTOMER |
| /orders/new | ADMIN, WAITER, CUSTOMER |
| /assistant | all roles (AI assistant with visible tool calls) |
| /staff | ADMIN |

## Docker
`Dockerfile` builds the app and serves it with unprivileged nginx on port 8080
(published as 5173 by the root `docker-compose.yml`).

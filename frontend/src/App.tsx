import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import AuthProvider from './auth/AuthProvider';
import ProtectedRoute from './auth/ProtectedRoute';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import MenuPage from './pages/MenuPage';
import FoodDetailPage from './pages/FoodDetailPage';
import OrdersPage from './pages/OrdersPage';
import NewOrderPage from './pages/NewOrderPage';
import OrderDetailPage from './pages/OrderDetailPage';
import AssistantPage from './pages/AssistantPage';
import StaffPage from './pages/StaffPage';

export default function App() {
    return (
        <AuthProvider>
            <BrowserRouter>
                <Routes>
                    <Route path="/login" element={<LoginPage />} />

                    <Route
                        element={
                            <ProtectedRoute>
                                <Layout />
                            </ProtectedRoute>
                        }
                    >
                        <Route path="/dashboard" element={<DashboardPage />} />
                        <Route path="/menu" element={<MenuPage />} />
                        <Route path="/menu/:id" element={<FoodDetailPage />} />
                        <Route path="/orders" element={<OrdersPage />} />
                        <Route
                            path="/orders/new"
                            element={
                                <ProtectedRoute roles={['ADMIN', 'WAITER', 'CUSTOMER']}>
                                    <NewOrderPage />
                                </ProtectedRoute>
                            }
                        />
                        <Route path="/orders/:id" element={<OrderDetailPage />} />
                        <Route path="/assistant" element={<AssistantPage />} />
                        <Route
                            path="/staff"
                            element={
                                <ProtectedRoute roles={['ADMIN']}>
                                    <StaffPage />
                                </ProtectedRoute>
                            }
                        />
                    </Route>

                    <Route path="*" element={<Navigate to="/dashboard" replace />} />
                </Routes>
            </BrowserRouter>
        </AuthProvider>
    );
}
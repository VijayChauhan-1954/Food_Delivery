import { Navigate, Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import ProtectedRoute from "./components/ProtectedRoute";
import Home from "./pages/Home";
import Restaurants from "./pages/Restaurants";
import Cart from "./pages/Cart";
import Checkout from "./pages/Checkout";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Profile from "./pages/Profile";
import OrderDetails from "./pages/OrderDetails";
import OrderTracking from "./pages/OrderTracking";
import NotFound from "./pages/NotFound";
import Orders from "./pages/Orders";
import RestaurantDetails from "./pages/RestaurantDetails";
import AdminRoute from "./components/AdminRoute";
import AdminDashboard from "./pages/AdminDashboard";
import RestaurantOwnerDashboard from "./pages/RestaurantOwnerDashboard";
import { useAuth } from "./context/AuthContext";

function RestaurantOwnerRoute({ children }) {
  const { user, isAuthenticated } = useAuth();

  if (!isAuthenticated) {
    return <NavigateToLogin />;
  }

  if (user?.role !== "RESTAURANT_OWNER") {
    return <NavigateToHome />;
  }

  return children;
}

function NavigateToLogin() {
  return <Navigate to="/login" replace />;
}

function NavigateToHome() {
  return <Navigate to="/" replace />;
}

export default function App() {
  return (
    <>
      <Navbar />

      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/restaurants" element={<Restaurants />} />
          <Route path="/restaurants/:id" element={<RestaurantDetails />} />

          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route path="/orders" element={<Orders />} />
          <Route path="/cart" element={<Cart />} />

          <Route
            path="/checkout"
            element={
              <ProtectedRoute>
                <Checkout />
              </ProtectedRoute>
            }
          />

          <Route
            path="/orders/:id"
            element={
              <ProtectedRoute>
                <OrderDetails />
              </ProtectedRoute>
            }
          />

          <Route
            path="/orders/:id/tracking"
            element={
              <ProtectedRoute>
                <OrderTracking />
              </ProtectedRoute>
            }
          />

          <Route
            path="/profile"
            element={
              <ProtectedRoute>
                <Profile />
              </ProtectedRoute>
            }
          />

          <Route
            path="/admin"
            element={
              <AdminRoute>
                <AdminDashboard />
              </AdminRoute>
            }
          />

          <Route
            path="/restaurant-owner"
            element={
              <RestaurantOwnerRoute>
                <RestaurantOwnerDashboard />
              </RestaurantOwnerRoute>
            }
          />

          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>

      <footer>
        © 2026 QuickBite - Food ordering & delivery made simple.
      </footer>
    </>
  );
}
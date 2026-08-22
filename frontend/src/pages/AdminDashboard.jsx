import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { adminApi, getApiError } from "../services/api";

const initialDashboard = {
  totalUsers: 0,
  totalCustomers: 0,
  totalRestaurantOwners: 0,
  totalAdmins: 0,
  totalRestaurants: 0,
  pendingRestaurants: 0,
  approvedRestaurants: 0,
  totalOrders: 0,
  placedOrders: 0,
  preparingOrders: 0,
  deliveredOrders: 0,
  cancelledOrders: 0,
  totalRevenue: 0
};

export default function AdminDashboard() {
  const navigate = useNavigate();

  const [dashboard, setDashboard] = useState(initialDashboard);
  const [pendingRestaurants, setPendingRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);
  const [actionId, setActionId] = useState(null);
  const [error, setError] = useState("");

  async function loadDashboard() {
    try {
      setLoading(true);
      setError("");

      const [dashboardResponse, pendingResponse] = await Promise.all([
        adminApi.dashboard(),
        adminApi.pendingRestaurants()
      ]);

      setDashboard(dashboardResponse.data || initialDashboard);
      setPendingRestaurants(pendingResponse.data || []);
    } catch (err) {
      setError(getApiError(err, "Unable to load admin dashboard."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadDashboard();
  }, []);

  async function updateApproval(id, approved) {
    try {
      setActionId(id);
      setError("");

      await adminApi.approveRestaurant(id, approved);
      await loadDashboard();
    } catch (err) {
      setError(getApiError(err, "Unable to update restaurant approval."));
    } finally {
      setActionId(null);
    }
  }

  if (loading) {
    return (
      <section className="adminPage">
        <div className="adminContainer">
          <div className="adminLoading">Loading admin dashboard...</div>
        </div>
      </section>
    );
  }

  return (
    <section className="adminPage">
      <div className="adminContainer">
        <div className="adminHeader">
          <div>
            <span className="eyebrow">ADMIN PANEL</span>
            <h1>QuickBite Admin Dashboard</h1>
            <p>Manage restaurants, users and orders from one place.</p>
          </div>

          <button
            className="adminRefresh"
            onClick={loadDashboard}
            disabled={loading}
          >
            Refresh
          </button>
        </div>

        {error && <div className="adminError">{error}</div>}

        <div className="adminStats">
          <div className="adminStatCard">
            <span>Total Users</span>
            <strong>{dashboard.totalUsers}</strong>
          </div>

          <div className="adminStatCard">
            <span>Customers</span>
            <strong>{dashboard.totalCustomers}</strong>
          </div>

          <div className="adminStatCard">
            <span>Restaurant Owners</span>
            <strong>{dashboard.totalRestaurantOwners}</strong>
          </div>

          <div className="adminStatCard">
            <span>Restaurants</span>
            <strong>{dashboard.totalRestaurants}</strong>
          </div>

          <div className="adminStatCard warning">
            <span>Pending Restaurants</span>
            <strong>{dashboard.pendingRestaurants}</strong>
          </div>

          <div className="adminStatCard success">
            <span>Approved Restaurants</span>
            <strong>{dashboard.approvedRestaurants}</strong>
          </div>

          <div className="adminStatCard">
            <span>Total Orders</span>
            <strong>{dashboard.totalOrders}</strong>
          </div>

          <div className="adminStatCard revenue">
            <span>Total Revenue</span>
            <strong>
              ₹{Number(dashboard.totalRevenue || 0).toLocaleString("en-IN")}
            </strong>
          </div>
        </div>

        <div className="adminOrderSection">
          <div className="adminSectionHeader">
            <div>
              <h2>Order Overview</h2>
              <p>Current order status across QuickBite.</p>
            </div>
          </div>

          <div className="orderStats">
            <div>
              <span>Placed</span>
              <strong>{dashboard.placedOrders}</strong>
            </div>

            <div>
              <span>Preparing</span>
              <strong>{dashboard.preparingOrders}</strong>
            </div>

            <div>
              <span>Delivered</span>
              <strong>{dashboard.deliveredOrders}</strong>
            </div>

            <div>
              <span>Cancelled</span>
              <strong>{dashboard.cancelledOrders}</strong>
            </div>
          </div>
        </div>

        <div className="adminSection">
          <div className="adminSectionHeader">
            <div>
              <h2>Pending Restaurant Approvals</h2>
              <p>Review restaurants waiting for admin approval.</p>
            </div>

            <span className="pendingCount">
              {pendingRestaurants.length} Pending
            </span>
          </div>

          {pendingRestaurants.length === 0 ? (
            <div className="adminEmpty">
              <h3>No pending restaurants</h3>
              <p>All restaurant applications have been reviewed.</p>
            </div>
          ) : (
            <div className="pendingRestaurantList">
              {pendingRestaurants.map((restaurant) => (
                <div className="pendingRestaurantCard" key={restaurant.id}>
                  <div className="pendingRestaurantInfo">
                    <div className="pendingRestaurantImage">
                      {restaurant.imageUrl ? (
                        <img
                          src={restaurant.imageUrl}
                          alt={restaurant.name}
                        />
                      ) : (
                        <span>🍽️</span>
                      )}
                    </div>

                    <div>
                      <h3>{restaurant.name}</h3>

                      <p>
                        {restaurant.cuisine || "Food Restaurant"}
                      </p>

                      <small>
                        Delivery:{" "}
                        {restaurant.averageDeliveryTime || "-"} mins
                        {" · "}
                        Fee: ₹
                        {Number(
                          restaurant.deliveryFee || 0
                        ).toFixed(0)}
                      </small>
                    </div>
                  </div>

                  <div className="pendingActions">
                    <button
                      className="approveButton"
                      disabled={actionId === restaurant.id}
                      onClick={() =>
                        updateApproval(restaurant.id, true)
                      }
                    >
                      {actionId === restaurant.id
                        ? "Updating..."
                        : "Approve"}
                    </button>

                    <button
                      className="rejectButton"
                      disabled={actionId === restaurant.id}
                      onClick={() =>
                        updateApproval(restaurant.id, false)
                      }
                    >
                      Reject
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="adminQuickLinks">
          <button onClick={() => navigate("/")}>
            Back to Website
          </button>

          <button onClick={() => navigate("/restaurants")}>
            View Restaurants
          </button>
        </div>
      </div>
    </section>
  );
}
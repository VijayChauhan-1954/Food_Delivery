import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Clock3, PackageCheck } from "lucide-react";
import { orderApi, getApiError } from "../services/api";
import { useAuth } from "../context/AuthContext";

export default function Orders() {
  const { isAuthenticated } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(Boolean(isAuthenticated));
  const [error, setError] = useState("");

  useEffect(() => {
    if (!isAuthenticated) {
      setLoading(false);
      return;
    }
    orderApi.mine()
      .then(({ data }) => setOrders(Array.isArray(data) ? data : data?.content || data?.orders || []))
      .catch((err) => setError(getApiError(err, "Unable to load your orders.")))
      .finally(() => setLoading(false));
  }, [isAuthenticated]);

  if (!isAuthenticated) {
    return <section className="container narrow"><div className="empty"><PackageCheck size={44} /><h1>Your orders</h1><p>Sign in to see your order history and track deliveries.</p><Link to="/login" className="primary">Login</Link></div></section>;
  }

  return (
    <section className="container">
      <div className="sectionHead"><div><span className="eyebrow">ORDER HISTORY</span><h1>Your Orders</h1></div></div>
      {loading ? <div className="state">Loading orders...</div> : error ? <div className="state error">{error}</div> : orders.length ? (
        <div className="ordersList">
          {orders.map((order) => (
            <Link className="orderRow" key={order.id} to={`/orders/${order.id}`}>
              <div><b>Order #{order.id}</b><span><Clock3 size={14} /> {order.status || "Placed"}</span></div>
              <strong>₹{Number(order.totalAmount ?? order.total ?? 0).toFixed(2)}</strong>
            </Link>
          ))}
        </div>
      ) : <div className="empty"><PackageCheck size={44} /><h2>No orders yet</h2><p>Your next delicious order can start here.</p><Link to="/restaurants" className="primary">Browse restaurants</Link></div>}
    </section>
  );
}
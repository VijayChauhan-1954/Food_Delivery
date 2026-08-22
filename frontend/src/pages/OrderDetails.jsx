import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getApiError, orderApi } from "../services/api";

export default function OrderDetails() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    orderApi.byId(id)
      .then((response) => active && setOrder(response.data))
      .catch((errorResponse) => active && setError(getApiError(errorResponse, "Unable to load this order.")));
    return () => { active = false; };
  }, [id]);

  if (error) return <div className="state error">{error}</div>;
  if (!order) return <div className="state">Loading order...</div>;

  return (
    <section className="container narrow">
      <span className="eyebrow">ORDER CONFIRMED</span>
      <h1>Order #{order.orderNumber || order.id}</h1>
      <div className="empty">
        <h2>{order.status || "PLACED"}</h2>
        <p>{order.restaurant?.name || order.restaurantName || "QuickBite restaurant"}</p>
        <Link className="primary" to={`/orders/${order.id}/tracking`}>Track order</Link>
      </div>
    </section>
  );
}
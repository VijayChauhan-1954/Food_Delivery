import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getApiError, orderApi } from "../services/api";

const steps = ["PLACED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED"];

const statusMap = {
  CONFIRMED: "PREPARING",
  READY_FOR_PICKUP: "OUT_FOR_DELIVERY"
};

export default function OrderTracking() {
  const { id } = useParams();
  const [tracking, setTracking] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    orderApi
      .track(id)
      .then((response) => active && setTracking(response.data))
      .catch((errorResponse) =>
        active &&
        setError(
          getApiError(
            errorResponse,
            "Unable to load tracking information."
          )
        )
      );

    return () => {
      active = false;
    };
  }, [id]);

  if (error) return <div className="state error">{error}</div>;
  if (!tracking) return <div className="state">Loading order status...</div>;

  const rawStatus = tracking.currentStatus || tracking.status || "PLACED";
  const current = statusMap[rawStatus] || rawStatus;
  const currentIndex = steps.indexOf(current);

  return (
    <section className="container narrow">
      <span className="eyebrow">ORDER STATUS</span>
      <h1>{tracking.restaurantName || "QuickBite order"}</h1>

      <div className="trackingCard">
        {steps.map((step, index) => (
          <div
            className={`trackingStep ${
              index <= currentIndex ? "done" : ""
            }`}
            key={step}
          >
            <span>{index + 1}</span>
            <b>{step.replaceAll("_", " ")}</b>
          </div>
        ))}

        {tracking.cancelled && (
          <div className="formError">This order has been cancelled.</div>
        )}

        <Link className="primary" to={`/orders/${id}`}>
          Order details
        </Link>
      </div>
    </section>
  );
}
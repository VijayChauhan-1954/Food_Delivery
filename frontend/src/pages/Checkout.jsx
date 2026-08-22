import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { orderApi, getApiError } from "../services/api";

export default function Checkout() {
  const { items, subtotal, deliveryFee, discount, grandTotal, clearCart } =
    useCart();

  const navigate = useNavigate();

  const [paymentMethod, setPaymentMethod] = useState("CASH_ON_DELIVERY");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  if (!items.length) {
    return (
      <section className="container narrow state">
        <h1>Your cart is empty</h1>

        <Link className="primary" to="/restaurants">
          Browse restaurants
        </Link>
      </section>
    );
  }

  async function placeOrder(event) {
    event.preventDefault();

    setLoading(true);
    setError("");

    try {
      const response = await orderApi.create({
        paymentMethod,
      });

      await clearCart();

      const orderId = response.data?.id || response.data?.orderId;

      navigate(orderId ? `/orders/${orderId}` : "/orders");
    } catch (errorResponse) {
      setError(
        getApiError(
          errorResponse,
          "Unable to place the order. Check that the Spring Boot order endpoint is running.",
        ),
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="container checkoutPage">
      <div>
        <span className="eyebrow">CHECKOUT</span>

        <h1>Checkout</h1>

        {error && <div className="formError">{error}</div>}

        <form className="checkoutForm" onSubmit={placeOrder}>
          {/* Order bill */}
          <div className="checkoutSummary">
            <div>
              <span>Item total</span>

              <strong>₹{subtotal.toFixed(2)}</strong>
            </div>

            <div>
              <span>Delivery fee</span>

              <strong>₹{deliveryFee.toFixed(2)}</strong>
            </div>

            {discount > 0 && (
              <div>
                <span>Discount</span>

                <strong>-₹{discount.toFixed(2)}</strong>
              </div>
            )}

            <hr />

            <div>
              <strong>Total</strong>

              <strong>₹{grandTotal.toFixed(2)}</strong>
            </div>
          </div>

          <label>
            Payment method
            <select
              value={paymentMethod}
              onChange={(event) => setPaymentMethod(event.target.value)}
            >
              <option value="CASH_ON_DELIVERY">Cash on Delivery</option>

              <option value="CARD">Card</option>

              <option value="UPI">UPI</option>

              <option value="NET_BANKING">Net Banking</option>

              <option value="WALLET">Wallet</option>
            </select>
          </label>

          <button className="primary" disabled={loading}>
            {loading
              ? "Placing order..."
              : `Place order · ₹${grandTotal.toFixed(2)}`}
          </button>
        </form>
      </div>
    </section>
  );
}
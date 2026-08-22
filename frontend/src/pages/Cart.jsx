import { Link } from "react-router-dom";
import { Minus, Plus, Trash2 } from "lucide-react";
import { useCart } from "../context/CartContext";
import { resolveImageUrl, withImageFallback } from "../utils/image";

const FALLBACK = "/images/foods/food-placeholder.jpg";

export default function Cart() {
  const {
    items,
    subtotal,
    deliveryFee,
    discount,
    grandTotal,
    count,
    syncing,
    updateItem,
    removeItem,
    clearCart,
  } = useCart();

  if (!items.length) {
    return (
      <section className="container narrow">
        <span className="eyebrow">YOUR ORDER</span>

        <h1>Cart</h1>

        <div className="empty">
          <h2>Your cart is waiting</h2>

          <p>Add delicious food from QuickBite restaurants to get started.</p>

          <Link to="/restaurants">Browse restaurants</Link>
        </div>
      </section>
    );
  }

  return (
    <section className="container cartPage">
      <div>
        <span className="eyebrow">YOUR ORDER</span>

        <h1>Cart</h1>

        {syncing && <p className="syncNotice">Syncing cart...</p>}

        <div className="cartList">
          {items.map((item) => (
            <div className="cartItem" key={item.cartItemId || item.id}>
              <img
                src={resolveImageUrl(item.imageUrl, FALLBACK)}
                alt={item.name}
                onError={(event) => withImageFallback(event, FALLBACK)}
              />

              <div className="cartInfo">
                <h3>{item.name}</h3>

                <b>₹{Number(item.price).toFixed(2)}</b>
              </div>

              <div className="quantity">
                <button
                  aria-label={`Decrease ${item.name}`}
                  onClick={() => updateItem(item.id, item.quantity - 1)}
                >
                  <Minus size={15} />
                </button>

                <span>{item.quantity}</span>

                <button
                  aria-label={`Increase ${item.name}`}
                  onClick={() => updateItem(item.id, item.quantity + 1)}
                >
                  <Plus size={15} />
                </button>
              </div>

              <button
                className="deleteButton"
                aria-label={`Remove ${item.name}`}
                onClick={() => removeItem(item.id)}
              >
                <Trash2 size={18} />
              </button>
            </div>
          ))}
        </div>

        <button className="clearButton" onClick={clearCart}>
          Clear cart
        </button>
      </div>

      <aside className="summary">
        <h2>Bill details</h2>

        <div>
          <span>Item total ({count})</span>

          <b>₹{subtotal.toFixed(2)}</b>
        </div>

        <div>
          <span>Delivery fee</span>

          <b>{deliveryFee > 0 ? `₹${deliveryFee.toFixed(2)}` : "₹0.00"}</b>
        </div>

        {discount > 0 && (
          <div>
            <span>Discount</span>

            <b>-₹{discount.toFixed(2)}</b>
          </div>
        )}

        <hr />

        <div className="grand">
          <span>Total</span>

          <b>₹{grandTotal.toFixed(2)}</b>
        </div>

        <Link className="primary checkoutButton" to="/checkout">
          Proceed to checkout
        </Link>
      </aside>
    </section>
  );
}
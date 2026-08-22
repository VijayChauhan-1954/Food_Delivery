import { useState } from "react";
import { useCart, cartErrorMessage } from "../context/CartContext";
import { resolveImageUrl, withImageFallback } from "../utils/image";
import { imageForCuisine } from "../utils/imageCatalog";

export default function FoodCard({ food }) {
  const { addItem } = useCart();
  const [message, setMessage] = useState("");
  const price = Number(food.discountPrice ?? food.price ?? 0);
  const fallback = imageForCuisine(food.categoryName || food.name, food.id || 0);

  async function add() {
    setMessage("");
    try {
      await addItem(food);
      setMessage("Added to cart");
    } catch (error) {
      setMessage(cartErrorMessage(error));
    }
  }

  return (
    <article className="foodCard">
      <img
        src={resolveImageUrl(food.imageUrl, fallback)}
        alt={food.name}
        onError={(event) => withImageFallback(event, fallback)}
      />
      <div>
        <h3>{food.name}</h3>
        <strong>₹{price.toFixed(2)}</strong>
        <button onClick={add} disabled={food.available === false}>Add</button>
        {message && <small className="cartMessage">{message}</small>}
      </div>
    </article>
  );
}
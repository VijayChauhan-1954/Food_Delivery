import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";
import { cartApi, getApiError } from "../services/api";
import { useAuth } from "./AuthContext";

const CartContext = createContext(null);

const CART_KEY = "quickbite_cart";
const RESTAURANT_KEY = "quickbite_cart_restaurant";

function readItems() {
  try {
    const value = JSON.parse(localStorage.getItem(CART_KEY) || "[]");
    return Array.isArray(value) ? value : [];
  } catch {
    return [];
  }
}

function normalizeServerCart(data) {
  const raw = Array.isArray(data)
    ? data
    : data?.items || data?.cartItems || data?.content || [];

  if (!Array.isArray(raw)) {
    return {
      items: [],
      restaurantId: null,
      subtotal: 0,
      deliveryFee: 0,
      discount: 0,
      totalAmount: 0,
    };
  }

  const serverRestaurantId = data?.restaurantId ?? null;

  const items = raw
    .map((item) => ({
      id: item.menuItemId ?? item.id,
      name: item.menuItemName || item.name || "Food item",
      price: Number(item.unitPrice ?? item.price ?? 0),
      imageUrl: item.imageUrl || "",
      restaurantId: item.restaurantId ?? serverRestaurantId,
      quantity: Number(item.quantity || 1),
      cartItemId: item.id ?? item.cartItemId,
    }))
    .filter((item) => item.id != null);

  return {
    items,
    restaurantId: serverRestaurantId,
    subtotal: Number(data?.subtotal ?? 0),
    deliveryFee: Number(data?.deliveryFee ?? 0),
    discount: Number(data?.discount ?? 0),
    totalAmount: Number(data?.totalAmount ?? 0),
  };
}

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth();

  const [items, setItems] = useState(readItems);

  const [restaurantId, setRestaurantId] = useState(
    () => localStorage.getItem(RESTAURANT_KEY) || null,
  );

  const [deliveryFee, setDeliveryFee] = useState(0);
  const [discount, setDiscount] = useState(0);

  const [syncing, setSyncing] = useState(false);

  useEffect(() => {
    localStorage.setItem(CART_KEY, JSON.stringify(items));

    if (restaurantId) {
      localStorage.setItem(RESTAURANT_KEY, restaurantId);
    } else {
      localStorage.removeItem(RESTAURANT_KEY);
    }
  }, [items, restaurantId]);

  const applyServerCart = useCallback((data) => {
    const normalized = normalizeServerCart(data);

    setItems(normalized.items);

    setRestaurantId(
      normalized.restaurantId != null
        ? String(normalized.restaurantId)
        : normalized.items[0]?.restaurantId != null
          ? String(normalized.items[0].restaurantId)
          : null,
    );

    setDeliveryFee(normalized.deliveryFee);
    setDiscount(normalized.discount);
  }, []);

  const refresh = useCallback(async () => {
    if (!isAuthenticated) return;

    setSyncing(true);

    try {
      const response = await cartApi.get();

      applyServerCart(response.data);
    } catch {

    } finally {
      setSyncing(false);
    }
  }, [isAuthenticated, applyServerCart]);

  useEffect(() => {
    if (isAuthenticated) {
      refresh();
    }
  }, [isAuthenticated, refresh]);

  const subtotal = useMemo(
    () =>
      items.reduce(
        (sum, item) =>
          sum + Number(item.price || 0) * Number(item.quantity || 0),
        0,
      ),
    [items],
  );

  const count = useMemo(
    () => items.reduce((sum, item) => sum + Number(item.quantity || 0), 0),
    [items],
  );

  const grandTotal = useMemo(() => {
    const value = subtotal + deliveryFee - discount;

    return Math.max(0, value);
  }, [subtotal, deliveryFee, discount]);

  const total = subtotal;

  async function addItem(food) {
    if (restaurantId && String(restaurantId) !== String(food.restaurantId)) {
      throw new Error(
        "QuickBite allows items from one restaurant per cart. Clear the cart before adding another restaurant's food.",
      );
    }

    const existing = items.find((item) => item.id === food.id);

    if (isAuthenticated) {
      try {
        const response = await cartApi.add({
          menuItemId: food.id,
          quantity: 1,
        });

        applyServerCart(response.data);

        return;
      } catch {

      }
    }

    setItems((current) =>
      existing
        ? current.map((item) =>
            item.id === food.id
              ? {
                  ...item,
                  quantity: item.quantity + 1,
                }
              : item,
          )
        : [
            ...current,
            {
              id: food.id,
              name: food.name,
              price: Number(food.discountPrice ?? food.price ?? 0),
              imageUrl: food.imageUrl || "",
              restaurantId: food.restaurantId,
              quantity: 1,
            },
          ],
    );

    setRestaurantId(String(food.restaurantId));

    if (food.restaurantDeliveryFee != null || food.deliveryFee != null) {
      setDeliveryFee(
        Number(food.restaurantDeliveryFee ?? food.deliveryFee ?? 0),
      );
    }
  }

  async function updateItem(id, quantity) {
    if (quantity <= 0) {
      return removeItem(id);
    }

    if (isAuthenticated) {
      try {
        const response = await cartApi.update(id, quantity);

        applyServerCart(response.data);

        return;
      } catch {

      }
    }

    setItems((current) =>
      current.map((item) =>
        item.id === id
          ? {
              ...item,
              quantity,
            }
          : item,
      ),
    );
  }

  async function removeItem(id) {
    const target = items.find((item) => item.id === id);

    if (isAuthenticated && target) {
      try {
        const response = await cartApi.remove(target.id);

        applyServerCart(response.data);

        return;
      } catch {

      }
    }

    setItems((current) => current.filter((item) => item.id !== id));

    if (items.length <= 1) {
      setRestaurantId(null);
      setDeliveryFee(0);
      setDiscount(0);
    }
  }

  async function clearCart() {
    if (isAuthenticated) {
      try {
        await cartApi.clear();
      } catch {

      }
    }

    setItems([]);
    setRestaurantId(null);
    setDeliveryFee(0);
    setDiscount(0);
  }

  const value = useMemo(
    () => ({
      items,
      total,
      subtotal,
      deliveryFee,
      discount,
      grandTotal,

      count,
      restaurantId,
      syncing,

      refresh,
      addItem,
      updateItem,
      removeItem,
      clearCart,
    }),
    [
      items,
      total,
      subtotal,
      deliveryFee,
      discount,
      grandTotal,
      count,
      restaurantId,
      syncing,
      refresh,
    ],
  );

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart() {
  const value = useContext(CartContext);

  if (!value) {
    throw new Error("useCart must be used inside CartProvider");
  }

  return value;
}

export function cartErrorMessage(error) {
  return error?.message || getApiError(error, "Unable to update cart.");
}
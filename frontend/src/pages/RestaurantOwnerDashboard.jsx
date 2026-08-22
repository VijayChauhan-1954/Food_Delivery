import { useEffect, useMemo, useRef, useState } from "react";
import toast from "react-hot-toast";
import { useAuth } from "../context/AuthContext";
import { getApiError, restaurantOwnerApi } from "../services/api";
import { CATEGORY_IMAGES, FOOD_IMAGE_GROUPS } from "../utils/imageCatalog";

const emptyRestaurant = {
  name: "",
  description: "",
  cuisine: "",
  imageUrl: "",
  averageDeliveryTime: "",
  deliveryFee: "",
};

const emptyFood = {
  name: "",
  price: "",
  foodType: "VEG",
  imageUrl: "",
};

function RestaurantOwnerDashboard() {
  const { user } = useAuth();

  const [restaurants, setRestaurants] = useState([]);
  const [selectedRestaurantId, setSelectedRestaurantId] = useState("");

  const [menuItems, setMenuItems] = useState([]);
  const [restaurantOrders, setRestaurantOrders] = useState([]);
  const [updatingOrderId, setUpdatingOrderId] = useState(null);

  const [restaurantForm, setRestaurantForm] = useState(emptyRestaurant);

  const [foodForm, setFoodForm] = useState(emptyFood);

  const [loadingRestaurants, setLoadingRestaurants] = useState(true);

  const [loadingData, setLoadingData] = useState(false);

  const [savingRestaurant, setSavingRestaurant] = useState(false);

  const [savingFood, setSavingFood] = useState(false);

  const [restaurantImageDropdownOpen, setRestaurantImageDropdownOpen] =
    useState(false);

  const restaurantImageDropdownRef = useRef(null);

  const selectedRestaurant = restaurants.find(
    (restaurant) => String(restaurant.id) === String(selectedRestaurantId),
  );

  const categoryImageOptions = Object.entries(CATEGORY_IMAGES);

  const foodImageOptions = useMemo(() => {
    return FOOD_IMAGE_GROUPS.flatMap((group) =>
      group.images.map((image) => ({
        label: `${group.folder} / ${image.name}`,
        value: image.url,
      })),
    );
  }, []);

  async function loadRestaurants() {
    setLoadingRestaurants(true);

    try {
      const response = await restaurantOwnerApi.restaurants();

      const data = Array.isArray(response.data) ? response.data : [];

      setRestaurants(data);

      if (!data.length) {
        setSelectedRestaurantId("");
        setMenuItems([]);
        return;
      }

      const selectedStillExists = data.some(
        (restaurant) => String(restaurant.id) === String(selectedRestaurantId),
      );

      if (!selectedStillExists) {
        setSelectedRestaurantId(String(data[0].id));
      }
    } catch (error) {
      toast.error(getApiError(error, "Unable to load your restaurants."));
    } finally {
      setLoadingRestaurants(false);
    }
  }

  async function loadRestaurantData(restaurantId) {
    if (!restaurantId) {
      setMenuItems([]);
      setRestaurantOrders([]);
      return;
    }

    setLoadingData(true);

    try {
      const [menuResponse, ordersResponse] = await Promise.all([
        restaurantOwnerApi.menu(restaurantId),
        restaurantOwnerApi.orders(restaurantId),
      ]);

      setMenuItems(Array.isArray(menuResponse.data) ? menuResponse.data : []);
      setRestaurantOrders(
        Array.isArray(ordersResponse.data) ? ordersResponse.data : [],
      );
    } catch (error) {
      toast.error(getApiError(error, "Unable to load restaurant data."));
    } finally {
      setLoadingData(false);
    }
  }

  useEffect(() => {
    loadRestaurants();
  }, []);

  useEffect(() => {
    loadRestaurantData(selectedRestaurantId);
  }, [selectedRestaurantId]);

  useEffect(() => {
    function handleOutsideClick(event) {
      if (
        restaurantImageDropdownRef.current &&
        !restaurantImageDropdownRef.current.contains(event.target)
      ) {
        setRestaurantImageDropdownOpen(false);
      }
    }

    document.addEventListener("mousedown", handleOutsideClick);

    return () => {
      document.removeEventListener("mousedown", handleOutsideClick);
    };
  }, []);

  function updateRestaurant(field, value) {
    setRestaurantForm((current) => ({
      ...current,
      [field]: value,
    }));
  }

  function updateFood(field, value) {
    setFoodForm((current) => ({
      ...current,
      [field]: value,
    }));
  }

  async function submitRestaurant(event) {
    event.preventDefault();

    if (restaurants.length > 0) {
      toast.error("You have already created a restaurant.");
      return;
    }

    if (!restaurantForm.name.trim()) {
      toast.error("Restaurant name is required.");
      return;
    }

    if (!restaurantForm.cuisine.trim()) {
      toast.error("Cuisine is required.");
      return;
    }

    if (restaurantForm.averageDeliveryTime === "") {
      toast.error("Average delivery time is required.");
      return;
    }

    const averageDeliveryTime = Number(restaurantForm.averageDeliveryTime);

    if (
      !Number.isFinite(averageDeliveryTime) ||
      averageDeliveryTime < 5 ||
      averageDeliveryTime > 180
    ) {
      toast.error("Enter a delivery time between 5 and 180 minutes.");
      return;
    }

    if (restaurantForm.deliveryFee === "") {
      toast.error("Delivery fee is required.");
      return;
    }

    const deliveryFee = Number(restaurantForm.deliveryFee);

    if (!Number.isFinite(deliveryFee) || deliveryFee < 0) {
      toast.error("Enter a valid delivery fee.");
      return;
    }

    setSavingRestaurant(true);

    try {
      const response = await restaurantOwnerApi.createRestaurant({
        name: restaurantForm.name.trim(),
        description: restaurantForm.description.trim() || null,
        cuisine: restaurantForm.cuisine.trim(),
        imageUrl: restaurantForm.imageUrl || null,
        averageDeliveryTime,
        deliveryFee,
      });

      toast.success("Restaurant created successfully.");

      setRestaurantForm(emptyRestaurant);

      await loadRestaurants();

      if (response.data?.id) {
        setSelectedRestaurantId(String(response.data.id));
      }
    } catch (error) {
      toast.error(getApiError(error, "Unable to create restaurant."));
    } finally {
      setSavingRestaurant(false);
    }
  }

  async function submitFood(event) {
    event.preventDefault();

    if (!selectedRestaurantId) {
      toast.error("Select a restaurant first.");
      return;
    }

    if (!foodForm.name.trim()) {
      toast.error("Food name is required.");
      return;
    }

    if (!foodForm.price || Number(foodForm.price) <= 0) {
      toast.error("Enter a valid food price.");
      return;
    }

    if (!foodForm.imageUrl) {
      toast.error("Please select a food image.");
      return;
    }

    setSavingFood(true);

    try {
      await restaurantOwnerApi.createMenuItem(selectedRestaurantId, {
        name: foodForm.name.trim(),
        description: null,
        price: Number(foodForm.price),
        discountPrice: null,
        foodType: foodForm.foodType,
        imageUrl: foodForm.imageUrl,
        preparationTimeMinutes: 20,
        available: true,
        popular: false,
        categoryId: null,
      });

      toast.success("Food item added successfully.");

      setFoodForm(emptyFood);

      await loadRestaurantData(selectedRestaurantId);
    } catch (error) {
      toast.error(getApiError(error, "Unable to add food item."));
    } finally {
      setSavingFood(false);
    }
  }

  async function updateOrderStatus(orderId, status) {
    setUpdatingOrderId(orderId);

    try {
      const response = await restaurantOwnerApi.updateOrderStatus(
        orderId,
        status,
      );

      setRestaurantOrders((current) =>
        current.map((order) => (order.id === orderId ? response.data : order)),
      );

      toast.success(`Order status changed to ${status.replaceAll("_", " ")}.`);
    } catch (error) {
      toast.error(getApiError(error, "Unable to update order status."));
      await loadRestaurantData(selectedRestaurantId);
    } finally {
      setUpdatingOrderId(null);
    }
  }

  function orderActions(status) {
    if (status === "PLACED") {
      return [
        { label: "Start Preparing", status: "PREPARING" },
        { label: "Cancel Order", status: "CANCELLED", danger: true },
      ];
    }

    if (status === "PREPARING") {
      return [
        { label: "Out for Delivery", status: "OUT_FOR_DELIVERY" },
        { label: "Cancel Order", status: "CANCELLED", danger: true },
      ];
    }

    if (status === "OUT_FOR_DELIVERY") {
      return [{ label: "Mark Delivered", status: "DELIVERED" }];
    }

    return [];
  }

  async function removeRestaurant(restaurant) {
    if (!window.confirm(`Remove "${restaurant.name}" from your restaurants?`)) {
      return;
    }

    try {
      await restaurantOwnerApi.deleteRestaurant(restaurant.id);

      toast.success("Restaurant removed successfully.");

      setSelectedRestaurantId("");

      await loadRestaurants();
    } catch (error) {
      toast.error(getApiError(error, "Unable to remove restaurant."));
    }
  }

  async function removeFood(food) {
    if (!window.confirm(`Delete "${food.name}"?`)) {
      return;
    }

    try {
      await restaurantOwnerApi.deleteMenuItem(food.id);

      toast.success("Food item deleted successfully.");

      await loadRestaurantData(selectedRestaurantId);
    } catch (error) {
      toast.error(getApiError(error, "Unable to delete food item."));
    }
  }

  if (loadingRestaurants) {
    return (
      <section className="ownerPage">
        <div className="ownerContainer ownerState">
          Loading restaurant owner dashboard...
        </div>
      </section>
    );
  }

  const restaurantAlreadyCreated = restaurants.length > 0;

  return (
    <section className="ownerPage">
      <div className="ownerContainer">
        <header className="ownerHeader">
          <div>
            <p className="ownerEyebrow">RESTAURANT OWNER</p>

            <h1>Restaurant Dashboard</h1>

            <p>Welcome, {user?.name || user?.email || "Restaurant Owner"}.</p>
          </div>

          <button
            type="button"
            className="ownerSecondaryButton"
            onClick={loadRestaurants}
          >
            Refresh
          </button>
        </header>

        <section
          className={
            restaurantAlreadyCreated
              ? "ownerPanel ownerPanelDisabled"
              : "ownerPanel"
          }
        >
          <div className="ownerPanelHeader">
            <div>
              <h2>Create Restaurant</h2>

              <p>
                {restaurantAlreadyCreated
                  ? "Your restaurant has already been created."
                  : "Add your restaurant details."}
              </p>
            </div>

            {restaurantAlreadyCreated && (
              <span className="ownerCreatedBadge">Restaurant Created</span>
            )}
          </div>

          {restaurantAlreadyCreated ? (
            <div className="ownerDisabledMessage">
              <strong>Restaurant creation is disabled.</strong>

              <p>
                You already have a restaurant. You can manage your food items
                below.
              </p>
            </div>
          ) : (
            <form onSubmit={submitRestaurant}>
              <div className="ownerFormGrid">
                <label className="ownerField">
                  <span>Restaurant Name *</span>

                  <input
                    value={restaurantForm.name}
                    onChange={(e) => updateRestaurant("name", e.target.value)}
                    maxLength={150}
                  />
                </label>

                <label className="ownerField">
                  <span>Cuisine *</span>

                  <input
                    value={restaurantForm.cuisine}
                    onChange={(e) =>
                      updateRestaurant("cuisine", e.target.value)
                    }
                    maxLength={150}
                  />
                </label>

                <label className="ownerField">
                  <span>Average Delivery Time (minutes) *</span>

                  <input
                    type="number"
                    min="5"
                    max="180"
                    value={restaurantForm.averageDeliveryTime}
                    onChange={(e) =>
                      updateRestaurant("averageDeliveryTime", e.target.value)
                    }
                  />
                </label>

                <label className="ownerField">
                  <span>Delivery Fee (₹) *</span>

                  <input
                    type="number"
                    min="0"
                    step="0.01"
                    value={restaurantForm.deliveryFee}
                    onChange={(e) =>
                      updateRestaurant("deliveryFee", e.target.value)
                    }
                  />
                </label>

                <label className="ownerField">
                  <span>Restaurant Image</span>

                  <div
                    className="restaurantImageDropdown"
                    ref={restaurantImageDropdownRef}
                    style={{
                      position: "relative",
                      width: "100%",
                    }}
                  >
                    <button
                      type="button"
                      className="restaurantImageDropdownButton"
                      onClick={() =>
                        setRestaurantImageDropdownOpen((current) => !current)
                      }
                      aria-haspopup="listbox"
                      aria-expanded={restaurantImageDropdownOpen}
                      style={{
                        width: "100%",
                        minHeight: "44px",
                        display: "flex",
                        alignItems: "center",
                        justifyContent: "space-between",
                        gap: "10px",
                        padding: "8px 12px",
                        border: "1px solid #b9aeae",
                        borderRadius: "9px",
                        background: "#fff",
                        color: "#202428",
                        font: "inherit",
                        cursor: "pointer",
                        textAlign: "left",
                        boxSizing: "border-box",
                      }}
                    >
                      <span
                        style={{
                          display: "flex",
                          alignItems: "center",
                          gap: "10px",
                          minWidth: 0,
                        }}
                      >
                        {restaurantForm.imageUrl ? (
                          <img
                            src={restaurantForm.imageUrl}
                            alt=""
                            style={{
                              width: "32px",
                              height: "32px",
                              objectFit: "cover",
                              borderRadius: "6px",
                              flexShrink: 0,
                            }}
                          />
                        ) : (
                          <span
                            style={{
                              width: "32px",
                              height: "32px",
                              display: "grid",
                              placeItems: "center",
                              borderRadius: "6px",
                              background: "#f1f3f5",
                              flexShrink: 0,
                              fontSize: "16px",
                            }}
                          >
                            🍽️
                          </span>
                        )}

                        <span>
                          {restaurantForm.imageUrl
                            ? categoryImageOptions.find(
                                ([, url]) => url === restaurantForm.imageUrl,
                              )?.[0] || "Selected image"
                            : "No image"}
                        </span>
                      </span>

                      <span
                        aria-hidden="true"
                        style={{
                          fontSize: "16px",
                          transform: restaurantImageDropdownOpen
                            ? "rotate(180deg)"
                            : "rotate(0deg)",
                          transition: "transform 0.15s ease",
                        }}
                      >
                        ▾
                      </span>
                    </button>

                    {restaurantImageDropdownOpen && (
                      <div
                        role="listbox"
                        aria-label="Restaurant image"
                        style={{
                          position: "absolute",
                          zIndex: 1000,
                          top: "calc(100% + 5px)",
                          left: 0,
                          right: 0,
                          maxHeight: "310px",
                          overflowY: "auto",
                          padding: "6px",
                          border: "1px solid #b9aeae",
                          borderRadius: "9px",
                          background: "#fff",
                          boxShadow: "0 8px 24px rgba(0, 0, 0, 0.12)",
                        }}
                      >
                        <button
                          type="button"
                          role="option"
                          aria-selected={!restaurantForm.imageUrl}
                          onClick={() => {
                            updateRestaurant("imageUrl", "");
                            setRestaurantImageDropdownOpen(false);
                          }}
                          style={{
                            width: "100%",
                            display: "flex",
                            alignItems: "center",
                            gap: "10px",
                            padding: "8px",
                            border: 0,
                            borderRadius: "7px",
                            background: !restaurantForm.imageUrl
                              ? "#fff0ea"
                              : "#fff",
                            color: "#202428",
                            font: "inherit",
                            cursor: "pointer",
                            textAlign: "left",
                          }}
                        >
                          <span
                            style={{
                              width: "42px",
                              height: "42px",
                              display: "grid",
                              placeItems: "center",
                              borderRadius: "7px",
                              background: "#f1f3f5",
                              flexShrink: 0,
                              fontSize: "18px",
                            }}
                          >
                            🍽️
                          </span>
                          <span>No image</span>
                        </button>

                        {categoryImageOptions.map(([name, url]) => (
                          <button
                            key={url}
                            type="button"
                            role="option"
                            aria-selected={restaurantForm.imageUrl === url}
                            onClick={() => {
                              updateRestaurant("imageUrl", url);
                              setRestaurantImageDropdownOpen(false);
                            }}
                            style={{
                              width: "100%",
                              display: "flex",
                              alignItems: "center",
                              gap: "10px",
                              padding: "8px",
                              border: 0,
                              borderRadius: "7px",
                              background:
                                restaurantForm.imageUrl === url
                                  ? "#fff0ea"
                                  : "#fff",
                              color: "#202428",
                              font: "inherit",
                              cursor: "pointer",
                              textAlign: "left",
                            }}
                          >
                            <img
                              src={url}
                              alt={name}
                              style={{
                                width: "42px",
                                height: "42px",
                                objectFit: "cover",
                                borderRadius: "7px",
                                flexShrink: 0,
                              }}
                            />
                            <span>{name}</span>
                          </button>
                        ))}
                      </div>
                    )}
                  </div>
                </label>
              </div>

              <label className="ownerField ownerFullField">
                <span>Description</span>

                <textarea
                  value={restaurantForm.description}
                  onChange={(e) =>
                    updateRestaurant("description", e.target.value)
                  }
                  placeholder="Describe your restaurant..."
                  maxLength={1000}
                />
              </label>

              <button
                type="submit"
                className="ownerPrimaryButton"
                disabled={savingRestaurant}
              >
                {savingRestaurant ? "Creating..." : "Create Restaurant"}
              </button>
            </form>
          )}
        </section>

        <section className="ownerPanel">
          <div className="ownerPanelHeader">
            <div>
              <h2>My Restaurants</h2>
            </div>
          </div>

          {restaurants.length === 0 ? (
            <div className="ownerEmpty">
              <h3>No restaurant yet</h3>

              <p>Create your restaurant using the form above.</p>
            </div>
          ) : (
            <div className="ownerRestaurantGrid">
              {restaurants.map((restaurant) => (
                <article
                  key={restaurant.id}
                  className={
                    String(restaurant.id) === String(selectedRestaurantId)
                      ? "ownerRestaurantCard selected"
                      : "ownerRestaurantCard"
                  }
                >
                  <div className="ownerRestaurantImage">
                    {restaurant.imageUrl ? (
                      <img src={restaurant.imageUrl} alt={restaurant.name} />
                    ) : (
                      <span>🍽️</span>
                    )}
                  </div>

                  <div className="ownerRestaurantBody">
                    <h3>{restaurant.name}</h3>

                    <p>{restaurant.cuisine}</p>

                    {restaurant.description && (
                      <p className="ownerRestaurantDescription">
                        {restaurant.description}
                      </p>
                    )}

                    <div className="ownerMeta">
                      <span>{restaurant.averageDeliveryTime} min delivery</span>

                      <span>₹{restaurant.deliveryFee} delivery</span>
                    </div>

                    <span
                      className={
                        restaurant.approved
                          ? "ownerStatus approved"
                          : "ownerStatus pending"
                      }
                    >
                      {restaurant.approved
                        ? "Approved"
                        : "Pending Admin Approval"}
                    </span>

                    <div className="ownerCardActions">
                      <button
                        type="button"
                        className="ownerPrimarySmall"
                        onClick={() =>
                          setSelectedRestaurantId(String(restaurant.id))
                        }
                      >
                        Manage
                      </button>

                      <button
                        type="button"
                        className="ownerDangerSmall"
                        onClick={() => removeRestaurant(restaurant)}
                      >
                        Remove
                      </button>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>

        {selectedRestaurant && (
          <>
            <section className="ownerSelectedRestaurant">
              <div>
                <h2>{selectedRestaurant.name}</h2>
              </div>

              <div className="ownerSelectedStats">
                <span>
                  Delivery: {selectedRestaurant.averageDeliveryTime} min
                </span>
              </div>
            </section>

            <section className="ownerPanel">
              <div className="ownerPanelHeader">
                <div>
                  <h2>Add Food Item</h2>
                </div>
              </div>

              <form onSubmit={submitFood}>
                <div className="ownerFoodFormGrid">
                  <label className="ownerField">
                    <span>Food Name *</span>

                    <input
                      value={foodForm.name}
                      onChange={(e) => updateFood("name", e.target.value)}
                      maxLength={150}
                    />
                  </label>

                  <label className="ownerField">
                    <span>Price (₹) *</span>

                    <input
                      type="number"
                      min="0.01"
                      step="0.01"
                      value={foodForm.price}
                      onChange={(e) => updateFood("price", e.target.value)}
                    />
                  </label>

                  <label className="ownerField">
                    <span>Food Type *</span>

                    <select
                      value={foodForm.foodType}
                      onChange={(e) => updateFood("foodType", e.target.value)}
                    >
                      <option value="VEG">VEG</option>

                      <option value="NON_VEG">NON-VEG</option>
                    </select>
                  </label>

                  <label className="ownerField">
                    <span>Food Image *</span>

                    <select
                      className="foodImageSelect"
                      value={foodForm.imageUrl}
                      onChange={(e) => updateFood("imageUrl", e.target.value)}
                    >
                      <option value="">Select food image</option>

                      {foodImageOptions.map((image) => (
                        <option key={image.value} value={image.value}>
                          {image.label}
                        </option>
                      ))}
                    </select>

                    {foodForm.imageUrl && (
                      <div className="selected-food-image-preview">
                        <img
                          src={foodForm.imageUrl}
                          alt={foodForm.name || "Selected food"}
                        />
                      </div>
                    )}
                  </label>
                </div>

                <button
                  type="submit"
                  className="ownerPrimaryButton"
                  disabled={savingFood}
                >
                  {savingFood ? "Adding..." : "Add Food Item"}
                </button>
              </form>
            </section>

            <section className="ownerPanel">
              <div className="ownerPanelHeader">
                <div>
                  <h2>Food Items</h2>

                  <p>Food items of {selectedRestaurant.name}.</p>
                </div>

                {loadingData && <span className="ownerMuted">Loading...</span>}
              </div>

              {menuItems.length === 0 ? (
                <div className="ownerEmpty">
                  <h3>No food items yet</h3>

                  <p>Add your first food item above.</p>
                </div>
              ) : (
                <div className="ownerFoodGrid">
                  {menuItems.map((food) => (
                    <article className="ownerFoodCard" key={food.id}>
                      <div className="ownerFoodImage">
                        {food.imageUrl ? (
                          <img src={food.imageUrl} alt={food.name} />
                        ) : (
                          <span>🍽️</span>
                        )}
                      </div>

                      <div className="ownerFoodBody">
                        <div className="ownerFoodTop">
                          <h3>{food.name}</h3>

                          <span
                            className={
                              food.foodType === "NON_VEG"
                                ? "foodTypeBadge nonVeg"
                                : "foodTypeBadge veg"
                            }
                          >
                            {food.foodType === "NON_VEG" ? "NON-VEG" : "VEG"}
                          </span>
                        </div>

                        <div className="ownerFoodPrice">
                          <strong>₹{food.price}</strong>
                        </div>

                        <button
                          type="button"
                          className="ownerDangerButton"
                          onClick={() => removeFood(food)}
                        >
                          Delete Food Item
                        </button>
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </section>

            <section className="ownerPanel">
              <div className="ownerPanelHeader">
                <div>
                  <h2>Restaurant Orders</h2>
                  <p>
                    Manage incoming orders and update their delivery status.
                  </p>
                </div>
                {loadingData && <span className="ownerMuted">Loading...</span>}
              </div>

              {restaurantOrders.length === 0 ? (
                <div className="ownerEmpty">
                  <h3>No orders yet</h3>
                  <p>New customer orders will appear here.</p>
                </div>
              ) : (
                <div className="ownerOrderList">
                  {restaurantOrders.map((order) => {
                    const actions = orderActions(order.status);

                    return (
                      <article className="ownerOrderCard" key={order.id}>
                        <div className="ownerOrderInfo">
                          <div>
                            <h3>Order #{order.orderNumber || order.id}</h3>
                            <p>
                              {order.customerName
                                ? `${order.customerName} · `
                                : ""}
                              {order.customerEmail}
                            </p>
                          </div>

                          <div className="ownerOrderMeta">
                            <span
                              className={`ownerOrderStatus ${String(order.status || "PLACED").toLowerCase()}`}
                            >
                              {String(order.status || "PLACED").replaceAll(
                                "_",
                                " ",
                              )}
                            </span>
                            <strong>
                              ₹{Number(order.totalAmount || 0).toFixed(2)}
                            </strong>
                          </div>
                        </div>

                        {Array.isArray(order.items) &&
                          order.items.length > 0 && (
                            <ul className="ownerOrderItems">
                              {order.items.map((item) => (
                                <li key={item.id}>
                                  <span className="ownerOrderItemName">
                                    {item.itemName}{" "}
                                    <span className="ownerOrderItemQty">
                                      × {item.quantity}
                                    </span>
                                  </span>
                                  <span className="ownerOrderItemPrice">
                                    ₹{Number(item.totalPrice || 0).toFixed(2)}
                                  </span>
                                </li>
                              ))}
                            </ul>
                          )}

                        {actions.length > 0 && (
                          <div className="ownerOrderActions">
                            {actions.map((action) => (
                              <button
                                key={action.status}
                                type="button"
                                className={
                                  action.danger
                                    ? "ownerDangerSmall"
                                    : "ownerPrimarySmall"
                                }
                                disabled={updatingOrderId === order.id}
                                onClick={() =>
                                  updateOrderStatus(order.id, action.status)
                                }
                              >
                                {updatingOrderId === order.id
                                  ? "Updating..."
                                  : action.label}
                              </button>
                            ))}
                          </div>
                        )}
                      </article>
                    );
                  })}
                </div>
              )}
            </section>
          </>
        )}
      </div>
    </section>
  );
}

export default RestaurantOwnerDashboard;
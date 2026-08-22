import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { restaurantApi, getApiError } from "../services/api";
import FoodCard from "../components/FoodCard";
import { resolveImageUrl, withImageFallback } from "../utils/image";
import { imageForCuisine } from "../utils/imageCatalog";

export default function RestaurantDetails() {
  const { id } = useParams();
  const [restaurant, setRestaurant] = useState(null);
  const [menu, setMenu] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    setLoading(true);
    Promise.all([restaurantApi.get(id), restaurantApi.menu(id)])
      .then(([restaurantResponse, menuResponse]) => {
        if (!active) return;
        setRestaurant(restaurantResponse.data);
        setMenu(
          Array.isArray(menuResponse.data)
            ? menuResponse.data
            : menuResponse.data?.content || [],
        );
      })
      .catch((errorResponse) => {
        if (active)
          setError(getApiError(errorResponse, "Unable to load restaurant."));
      })
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, [id]);

  if (loading) return <div className="state">Loading restaurant...</div>;
  if (error) return <div className="state error">{error}</div>;
  if (!restaurant)
    return <div className="state error">Restaurant not found.</div>;

  return (
    <section className="container">
      <div className="restaurantHero">
        <img
          src={resolveImageUrl(
            restaurant.imageUrl,
            imageForCuisine(restaurant.cuisine, Number(id) || 0),
          )}
          alt={restaurant.name}
          onError={(event) =>
            withImageFallback(
              event,
              imageForCuisine(restaurant.cuisine, Number(id) || 0),
            )
          }
        />
        <div>
          <span className="eyebrow">{restaurant.cuisine || "RESTAURANT"}</span>
          <h1>{restaurant.name}</h1>
          <p>{restaurant.description}</p>
          <b>{restaurant.averageDeliveryTime ?? "--"} min delivery time</b>
        </div>
      </div>

      {menu.length ? (
        <div className="menuGrid">
          {menu.map((food) => (
            <FoodCard
              key={food.id}
              food={{
                ...food,
                restaurantDeliveryFee: restaurant.deliveryFee ?? 0,
              }}
            />
          ))}
        </div>
      ) : (
        <div className="state">No menu items are currently available.</div>
      )}
    </section>
  );
}
import { Clock3 } from "lucide-react";
import { Link } from "react-router-dom";
import { imageForCuisine } from "../utils/imageCatalog";
import { resolveImageUrl, withImageFallback } from "../utils/image";

export default function RestaurantCard({ restaurant }) {
  const time = restaurant.averageDeliveryTime
    ? `${Math.max(10, restaurant.averageDeliveryTime - 5)}–${restaurant.averageDeliveryTime} mins`
    : "30–40 mins";

  const image = resolveImageUrl(
    restaurant.imageUrl,
    imageForCuisine(restaurant.cuisine, Number(restaurant.id) || 0)
  );

  return (
    <Link
      className="card restaurantListCard"
      to={`/restaurants/${restaurant.id}`}
    >
      <div className="listCardImage">
        <img
          src={image}
          alt={restaurant.name}
          onError={(event) =>
            withImageFallback(
              event,
              imageForCuisine(
                restaurant.cuisine,
                Number(restaurant.id) || 0
              )
            )
          }
        />
      </div>

      <div className="restaurantBody">
        <div className="restaurantNameRow">
          <h3>{restaurant.name}</h3>
        </div>

        <p>{restaurant.cuisine || "Restaurant"}</p>

        <div className="restaurantMeta">
          <span>
            <Clock3 size={14} /> {time}
          </span>
        </div>
      </div>
    </Link>
  );
}
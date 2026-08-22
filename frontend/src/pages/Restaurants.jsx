import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { restaurantApi, getApiError } from "../services/api";
import RestaurantCard from "../components/RestaurantCard";

function unwrap(data) {
  return Array.isArray(data) ? data : data?.content || [];
}

export default function Restaurants() {
  const [searchParams, setSearchParams] = useSearchParams();

  const initialQuery = searchParams.get("keyword") || "";
  const initialCuisine = searchParams.get("cuisine") || "";

  const [items, setItems] = useState([]);
  const [q, setQ] = useState(initialQuery || initialCuisine);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function load(keyword = "") {
    setLoading(true);
    setError("");

    try {
      const response = keyword
        ? await restaurantApi.search(keyword)
        : await restaurantApi.all();

      setItems(unwrap(response.data));
    } catch (errorResponse) {
      setError(
        getApiError(
          errorResponse,
          "Could not connect to the QuickBite backend on port 8080.",
        ),
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load(initialQuery || initialCuisine);
  }, [initialQuery, initialCuisine]);

  function submit(event) {
    event.preventDefault();

    const value = q.trim();

    if (value) {
      setSearchParams({ keyword: value });
    } else {
      setSearchParams({});
    }
  }

  return (
    <section className="container">
      <div className="sectionHead">
        <div>
          <span className="eyebrow">DISCOVER</span>
          <h1>Restaurants near you</h1>
        </div>

        <form onSubmit={submit}>
          <input
            value={q}
            onChange={(event) => setQ(event.target.value)}
            placeholder="Search restaurant or cuisine"
          />

          <button type="submit">Search</button>
        </form>
      </div>

      {loading ? (
        <div className="state">Loading restaurants...</div>
      ) : error ? (
        <div className="state error">{error}</div>
      ) : items.length ? (
        <div className="grid">
          {items.map((restaurant, index) => (
            <RestaurantCard
              key={restaurant.id}
              restaurant={restaurant}
              index={index}
            />
          ))}
        </div>
      ) : (
        <div className="state">No restaurants found.</div>
      )}
    </section>
  );
}
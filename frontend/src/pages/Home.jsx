import { Link } from "react-router-dom";
import { Clock3, Headphones, Percent, ShieldCheck, ShoppingBag } from "lucide-react";
import { useCart } from "../context/CartContext";
import { CATEGORY_IMAGES, imageForCuisine } from "../utils/imageCatalog";

const HERO = "/images/Banner/home-hero.jpg";

const categories = [
  ["Pizza", "Pizza"],
  ["Burger", "Burger"],
  ["Biryani", "Biryani"],
  ["Chinese", "Chinese"],
  ["South Indian", "South Indian"],
  ["Desserts", "Desserts"],
  ["Juice", "Drinks"],
  ["Healthy", "Healthy"]
];

const restaurants = [
  { name: "Pizza Palace", cuisine: "Pizza, Cheesy Delight, Fast Food", time: "30–40 mins", offer: "30% OFF", image: imageForCuisine("Pizza", 2), price: "₹299" },
  { name: "Burger House", cuisine: "Burgers, Juicy Grilled", time: "25–35 mins", offer: "20% OFF", image: imageForCuisine("Burger", 1), price: "₹159" },
  { name: "Biryani Junction", cuisine: "Biryani, Aromatic Spiced", time: "35–45 mins", offer: "15% OFF", image: imageForCuisine("Biryani", 0), price: "₹249" },
  { name: "South Indian Spice", cuisine: "South Indian", time: "20–30 mins", offer: "", image: imageForCuisine("South Indian", 1), price: "₹129" }
];

export default function Home() {
  const { count } = useCart();

  return (
    <div className="homePage">
      <section className="homeHero">
        <img className="homeHeroImage" src={HERO} alt="" />
        <div className="heroOverlay" />
        <div className="heroCopy">
          <h1>Order Delicious Food<br />From Your Favorite Restaurants</h1>
          <p>Your favorite meals, delivered fast to your<br className="desktopOnly" /> doorstep. Order now!</p>
          <Link className="heroCta" to="/restaurants">Order Now</Link>
        </div>
      </section>

      <section className="contentSection categorySection">
        <div className="sectionTitleRow">
          <h2>Top Categories</h2>
          <Link to="/restaurants">View all</Link>
        </div>
        <div className="categoryGrid">
          {categories.map(([label, key]) => (
            <Link className="categoryCard" key={label} to={`/restaurants?cuisine=${encodeURIComponent(label)}`}>
              <div className="categoryImageWrap">
                <img src={CATEGORY_IMAGES[key]} alt={label} />
              </div>
              <strong>{label}</strong>
            </Link>
          ))}
        </div>
      </section>

      <section className="contentSection restaurantSection">
        <div className="sectionTitleRow">
          <h2>Popular Restaurants</h2>
          <Link to="/restaurants">View all</Link>
        </div>
        <div className="restaurantGrid">
          {restaurants.map((restaurant) => (
            <Link
              className="restaurantCard"
              key={restaurant.name}
              to={`/restaurants?keyword=${encodeURIComponent(restaurant.name)}`}
            >
              <div className="restaurantImageWrap">
                <img src={restaurant.image} alt={restaurant.name} />
                {restaurant.offer && <span className="offerBadge">{restaurant.offer}</span>}
              </div>
              <div className="restaurantBody">
                <div className="restaurantNameRow">
                  <h3>{restaurant.name}</h3>
                </div>
                <p>{restaurant.cuisine}</p>
                <div className="restaurantMeta">
                  <span><Clock3 size={14} /> {restaurant.time}</span>
                  <i />
                  <span className="priceMeta">{restaurant.price}</span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      </section>

      <section className="serviceStrip">
        <div><ShoppingBag /><div><b>Fast Delivery</b><span>Quick delivery at<br />your doorstep</span></div></div>
        <div><ShieldCheck /><div><b>Safe Payment</b><span>100% secure payment<br />methods</span></div></div>
        <div><Percent /><div><b>Best Offers</b><span>Great offers & discounts<br />on every order</span></div></div>
        <div><Headphones /><div><b>24/7 Support</b><span>Customer support<br />whenever you need</span></div></div>
      </section>

      <span className="srOnly">Cart contains {count} item{count === 1 ? "" : "s"}.</span>
    </div>
  );
}
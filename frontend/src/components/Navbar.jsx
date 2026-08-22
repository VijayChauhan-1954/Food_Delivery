import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import {
  ChevronDown,
  Home as HomeIcon,
  LogOut,
  Search,
  ShoppingBag,
  ShoppingCart,
  User,
  UserCircle,
  Store,
} from "lucide-react";

import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

export default function Navbar() {
  const { isAuthenticated, user, logout } = useAuth();
  const { count } = useCart();

  const location = useLocation();
  const navigate = useNavigate();

  const [query, setQuery] = useState("");
  const [menuOpen, setMenuOpen] = useState(false);

  const displayName = user?.name || user?.fullName || "My Account";

  const homeActive = location.pathname === "/";
  const restaurantsActive = location.pathname.startsWith("/restaurants");
  const ordersActive = location.pathname.startsWith("/orders");

  const restaurantOwnerActive =
    location.pathname.startsWith("/restaurant-owner");

  function submitSearch(event) {
    event.preventDefault();

    const value = query.trim();

    navigate(
      value
        ? `/restaurants?keyword=${encodeURIComponent(value)}`
        : "/restaurants",
    );
  }

  function handleLogout() {
    setMenuOpen(false);

    logout();

    navigate("/");
  }

  return (
    <header className="siteHeader">
      <div className="navInner">

        <Link className="brandLockup" to="/" aria-label="QuickBite home">
          <span className="brandText">
            Quick<span className="brandAccent">Bite</span>
          </span>
        </Link>

        <form className="globalSearch" onSubmit={submitSearch}>
          <Search size={19} />

          <input
            type="text"
            placeholder="Search for restaurants, cuisines or dishes..."
            value={query}
            onChange={(event) => setQuery(event.target.value)}
          />
        </form>

        <nav className="mainNav" aria-label="Main navigation">

          <Link className={homeActive ? "active" : ""} to="/">
            <HomeIcon size={18} />
            <span>Home</span>
          </Link>

          <Link className={restaurantsActive ? "active" : ""} to="/restaurants">
            <Search size={18} />
            <span>Restaurants</span>
          </Link>

          <Link className={ordersActive ? "active" : ""} to="/orders">
            <ShoppingBag size={18} />
            <span>Orders</span>
          </Link>

          <Link className="navCart" to="/cart">
            <ShoppingCart size={20} />
            <span>Cart</span>

            {count > 0 && <b>{count}</b>}
          </Link>

          <div className={`accountMenu ${menuOpen ? "open" : ""}`}>
            <button
              type="button"
              className="accountLink"
              onClick={() => setMenuOpen((open) => !open)}
              onBlur={() => setTimeout(() => setMenuOpen(false), 150)}
              aria-haspopup="true"
              aria-expanded={menuOpen}
            >
              <UserCircle size={30} />

              <span>{isAuthenticated ? displayName : "Sign in"}</span>

              <ChevronDown size={15} />
            </button>

            {menuOpen && (
              <div className="accountDropdown">
                {isAuthenticated ? (
                  <>

                    {user?.role === "RESTAURANT_OWNER" && (
                      <Link
                        to="/restaurant-owner"
                        onClick={() => setMenuOpen(false)}
                      >
                        <Store size={36} />
                        Restaurant Owner Dashboard
                      </Link>
                    )}

                    {user?.role === "ADMIN" && (
                      <Link to="/admin" onClick={() => setMenuOpen(false)}>
                        <Store size={21} />
                        Admin Dashboard
                      </Link>
                    )}

                    <Link to="/profile" onClick={() => setMenuOpen(false)}>
                      <User size={21} />
                      My Profile
                    </Link>

                    <Link to="/orders" onClick={() => setMenuOpen(false)}>
                      <ShoppingBag size={21} />
                      My Orders
                    </Link>

                    <button type="button" onClick={handleLogout}>
                      <LogOut size={21} />
                      Logout
                    </button>
                  </>
                ) : (
                  <>

                    <Link to="/login" onClick={() => setMenuOpen(false)}>
                      Login
                    </Link>

                    <Link to="/register" onClick={() => setMenuOpen(false)}>
                      Create account
                    </Link>
                  </>
                )}
              </div>
            )}
          </div>
        </nav>
      </div>
    </header>
  );
}
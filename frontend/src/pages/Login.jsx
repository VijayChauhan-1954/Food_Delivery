import { useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Login() {
  const { login } = useAuth();

  const navigate = useNavigate();
  const location = useLocation();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [showPassword, setShowPassword] = useState(false);

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function submit(e) {
    e.preventDefault();

    setError("");
    setLoading(true);

    try {
      const data = await login(email, password);

      const role = data?.user?.role;

      if (role === "ADMIN") {
        navigate("/admin", {
          replace: true,
        });
      } else if (role === "RESTAURANT_OWNER") {
        navigate("/restaurant-owner", {
          replace: true,
        });
      } else {
        navigate(location.state?.from || "/", {
          replace: true,
        });
      }
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          err?.response?.data?.error ||
          err?.message ||
          "Login failed.",
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="auth">
      <form onSubmit={submit}>
        <span className="eyebrow">WELCOME BACK</span>

        <h1>Sign in to QuickBite</h1>

        {location.state?.message && (
          <div className="formSuccess">{location.state.message}</div>
        )}

        {error && <div className="formError">{error}</div>}

        <input
          type="email"
          required
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />

        <div className="passwordField">
          <input
            type={showPassword ? "text" : "password"}
            required
            placeholder="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />

          <button
            type="button"
            className="passwordToggle"
            onClick={() => setShowPassword((value) => !value)}
            aria-label={showPassword ? "Hide password" : "Show password"}
            title={showPassword ? "Hide password" : "Show password"}
          >
            {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
          </button>
        </div>

        <button className="primary" type="submit" disabled={loading}>
          {loading ? "Signing in..." : "Sign in"}
        </button>

        <small>
          New to QuickBite? <Link to="/register">Create an account</Link>
        </small>
      </form>
    </section>
  );
}
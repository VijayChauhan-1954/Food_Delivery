import { useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    role: "CUSTOMER",
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  function change(e) {
    setForm((current) => ({
      ...current,
      [e.target.name]: e.target.value,
    }));
  }

  async function submit(e) {
    e.preventDefault();

    setError("");
    setLoading(true);

    try {
      await register({
        name: form.name.trim(),
        email: form.email.trim().toLowerCase(),
        password: form.password,
        role: form.role,
      });

      navigate("/login", {
        replace: true,
        state: {
          message:
            form.role === "RESTAURANT_OWNER"
              ? "Restaurant owner account created. Please sign in."
              : "Account created. Please sign in.",
        },
      });
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          err?.response?.data?.error ||
          err?.message ||
          "Registration failed.",
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="auth">
      <form onSubmit={submit}>
        <span className="eyebrow">JOIN QUICKBITE</span>

        <h1>Create account</h1>

        {error && <div className="formError">{error}</div>}

        <input
          name="name"
          required
          placeholder="Full name"
          value={form.name}
          onChange={change}
        />

        <input
          name="email"
          type="email"
          required
          placeholder="Email"
          value={form.email}
          onChange={change}
        />

        <div className="passwordField">
          <input
            name="password"
            type={showPassword ? "text" : "password"}
            required
            minLength="6"
            placeholder="Password"
            value={form.password}
            onChange={change}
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

        <select name="role" value={form.role} onChange={change} required>
          <option value="CUSTOMER">Customer</option>

          <option value="RESTAURANT_OWNER">Restaurant Owner</option>
        </select>

        <button className="primary" type="submit" disabled={loading}>
          {loading ? "Creating..." : "Create account"}
        </button>

        <small>
          Already have an account? <Link to="/login">Sign in</Link>
        </small>
      </form>
    </section>
  );
}
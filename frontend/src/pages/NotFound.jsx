import { Link } from "react-router-dom";

export default function NotFound() {
  return (
    <section className="container narrow state">
      <span className="eyebrow">404</span>
      <h1>Page not found</h1>
      <p>The QuickBite page you're looking for doesn't exist.</p>
      <Link className="primary" to="/">Back to home</Link>
    </section>
  );
}
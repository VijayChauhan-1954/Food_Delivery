import { useAuth } from "../context/AuthContext";

export default function Profile() {
  const { user } = useAuth();

  return (
    <section className="container narrow">
      <span className="eyebrow">ACCOUNT</span>
      <h1>My Profile</h1>
      <div className="profileCard">
        <h2>{user?.name || "QuickBite Customer"}</h2>
        <p>{user?.email || "Email not available"}</p>
      </div>
    </section>
  );
}
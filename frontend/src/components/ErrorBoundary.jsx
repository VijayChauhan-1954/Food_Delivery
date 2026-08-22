import { Component } from "react";

export default class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, message: "" };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, message: error?.message || "Unexpected application error." };
  }

  componentDidCatch(error) {
    console.error("QuickBite UI error:", error);
  }

  render() {
    if (!this.state.hasError) return this.props.children;
    return (
      <section className="state error">
        <h2>QuickBite hit an unexpected error</h2>
        <p>{this.state.message}</p>
        <button className="primary" onClick={() => window.location.reload()}>Reload QuickBite</button>
      </section>
    );
  }
}
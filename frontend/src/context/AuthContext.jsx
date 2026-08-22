import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";

import { authApi, getApiError } from "../services/api";

const AuthContext = createContext(null);

function readUser() {
  try {
    const saved = localStorage.getItem("quickbite_user");

    return saved ? JSON.parse(saved) : null;
  } catch {
    localStorage.removeItem("quickbite_user");

    return null;
  }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() =>
    localStorage.getItem("quickbite_token"),
  );

  const [user, setUser] = useState(readUser);

  useEffect(() => {
    if (token) {
      localStorage.setItem(
        "quickbite_token",
        token,
      );
    } else {
      localStorage.removeItem(
        "quickbite_token",
      );
    }
  }, [token]);

  useEffect(() => {
    if (user) {
      localStorage.setItem(
        "quickbite_user",
        JSON.stringify(user),
      );
    } else {
      localStorage.removeItem(
        "quickbite_user",
      );
    }
  }, [user]);

  async function login(
    email,
    password,
  ) {
    try {
      const { data } =
        await authApi.login({
          email: email
            .trim()
            .toLowerCase(),
          password,
        });

      const receivedToken =
        data?.token ||
        data?.accessToken ||
        data?.jwt ||
        data?.access_token;

      if (!receivedToken) {
        throw new Error(
          "Login succeeded but the backend did not return a JWT token.",
        );
      }

      const authenticatedUser =
        data?.user ||
        data?.customer ||
        null;

      if (!authenticatedUser) {
        throw new Error(
          "Login succeeded but the backend did not return user details.",
        );
      }

      setToken(receivedToken);
      setUser(authenticatedUser);

      return data;
    } catch (error) {
      throw new Error(
        getApiError(
          error,
          "Login failed.",
        ),
      );
    }
  }

  async function register(
    payload,
  ) {
    try {
      const { data } =
        await authApi.register(
          payload,
        );

      return data;
    } catch (error) {
      throw new Error(
        getApiError(
          error,
          "Registration failed.",
        ),
      );
    }
  }

  function logout() {
    setToken(null);
    setUser(null);
  }

  const value = useMemo(
    () => ({
      token,
      user,
      isAuthenticated:
        Boolean(token),
      login,
      register,
      logout,
    }),
    [token, user],
  );

  return (
    <AuthContext.Provider
      value={value}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const value =
    useContext(AuthContext);

  if (!value) {
    throw new Error(
      "useAuth must be used inside AuthProvider",
    );
  }

  return value;
}
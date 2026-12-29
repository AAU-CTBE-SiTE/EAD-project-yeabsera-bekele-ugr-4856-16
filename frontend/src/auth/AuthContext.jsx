import { createContext, useContext, useState } from "react";
import api from "../api/api";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem("user");
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const [token, setToken] = useState(
    () => localStorage.getItem("token")
  );

  const login = async (credentials) => {
    const response = await api.post("/api/auth/login", credentials);

    const receivedToken = response.data.token;

    if (!receivedToken) {
      throw new Error("Backend did not return a JWT token.");
    }

    const payload = JSON.parse(
      atob(receivedToken.split(".")[1])
    );

    const currentUser = {
      id: response.data.id,
      email: response.data.email || payload.sub,
      role: response.data.role || payload.role,
      name: response.data.fullName || payload.name || "Mendly User",
    };

    localStorage.setItem("token", receivedToken);
    localStorage.setItem("user", JSON.stringify(currentUser));

    setToken(receivedToken);
    setUser(currentUser);

    return currentUser;
  };

  const register = async (userData) => {
    return api.post("/api/auth/register", userData);
  };

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{ user, token, login, register, logout }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
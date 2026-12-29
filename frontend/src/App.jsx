import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import { AuthProvider } from "./auth/AuthContext";
import ProtectedRoute from "./auth/ProtectedRoute";

import Login from "./pages/Login";
import Register from "./pages/Register";
import CustomerDashboard from "./pages/CustomerDashboard";
import RepairRequest from "./pages/RepairRequest";
import TechnicianDashboard from "./pages/TechnicianDashboard";

import CustomerLayout from "./layouts/CustomerLayout";
import TechnicianLayout from "./layouts/TechnicianLayout";
import AssistantPage from "./pages/AssistantPage";

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

            <Route element={<ProtectedRoute allowedRoles={["CUSTOMER", "TECHNICIAN"]} />}>
              <Route path="/assistant" element={<AssistantPage />} />
            </Route>
          <Route element={<ProtectedRoute allowedRoles={["CUSTOMER"]} />}>
            <Route element={<CustomerLayout />}>
              <Route path="/customer" element={<CustomerDashboard />} />
              <Route path="/customer/request" element={<RepairRequest />} />
            </Route>
          </Route>

          <Route element={<ProtectedRoute allowedRoles={["TECHNICIAN"]} />}>
            <Route element={<TechnicianLayout />}>
              <Route path="/technician" element={<TechnicianDashboard />} />
            </Route>
          </Route>

          <Route path="/" element={<Navigate to="/login" replace />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
import { ReactNode } from "react";
import { observer } from "mobx-react-lite";
import { Navigate, useLocation } from "react-router-dom";
import { authStore, type AuthUser } from "../../store/auth";

type ProtectedRouteProps = {
  children: ReactNode;
  requiredRole?: AuthUser["role"];
};

export const ProtectedRoute = observer(
  ({ children, requiredRole }: ProtectedRouteProps) => {
    const location = useLocation();

    if (!authStore.initialized) return null;

    if (requiredRole === "ADMIN" && authStore.user?.role !== "ADMIN")
      return (
        <Navigate
          to="/admin/login"
          state={{
            returnTo: location.pathname + location.search + location.hash,
          }}
          replace
        />
      );

    if (!authStore.isAuthenticated)
      return <Navigate to="/" replace />;

    if (requiredRole && authStore.user?.role !== requiredRole)
      return <Navigate to="/" replace />;

    return children;
  },
);

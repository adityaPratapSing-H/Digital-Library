import { Navigate } from 'react-router-dom';
import { useSelector } from 'react-redux';

// Redirects unauthenticated users to the login page.
export default function ProtectedRoute({ children }) {
  const token = useSelector((state) => state.auth.token);
  if (!token) {
    return <Navigate to="/login" replace />;
  }
  return children;
}

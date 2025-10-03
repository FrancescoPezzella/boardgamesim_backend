import Home from "./pages/Home";
import { AuthProvider } from "./contexts/AuthContext";

const LandingPage = () => {
  return (
    <AuthProvider>
      <div>
        <Home />
      </div>
    </AuthProvider>
  );
};

export default LandingPage;

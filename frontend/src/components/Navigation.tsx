import { Accessibility } from "lucide-react";
import { Link } from "react-router-dom";
import Button from "./Button";
import { useState } from "react";
import { CreateAccountModal } from "./modals/CreateAccountModal";
import { LoginModal } from "./modals/LoginModal";
import { useAuth } from "../contexts/AuthContext";

const Navigation = () => {
  const { user, isAuthenticated, logout } = useAuth();
  const [showCreateAccount, setShowCreateAccount] = useState(false);
  const [showLogIn, setShowLogin] = useState(false);

  const handleLogout = () => {
    // Client-side logout - just clear localStorage and state
    logout();
  };

  return (
    <>
      <nav
        className="flex justify-between items-center p-6 text-white 
      bg-gradient-to-br from-slate-900 to-indigo-900"
      >
        <Link to="/" className="flex items-center space-x-2 hover:opacity-80 transition-opacity cursor-pointer">
          <Accessibility size={32} className="text-blue-400" />
          <span className="text-2xl font-bold">BoardGameSimulator</span>
        </Link>

        <div className="space-x-4">
          {isAuthenticated ? (
            <>
              <span className="relative text-lg font-semibold text-white">
                <span className="absolute inset-0 blur-md bg-gradient-to-r from-fuchsia-500 to-cyan-500 opacity-70 animate-pulse"></span>
                <span className="relative">Welcome, {user?.username}!</span>
              </span>
              <Button design="navBtn" onClick={handleLogout}>
                Log Out
              </Button>
            </>
          ) : (
            <>
              <Button
                design="navBtn"
                onClick={() => setShowCreateAccount(true)}
              >
                Create Account
              </Button>
              <Button design="navBtn" onClick={() => setShowLogin(true)}>
                Log In
              </Button>
            </>
          )}
        </div>
      </nav>

      <CreateAccountModal
        isOpen={showCreateAccount}
        onClose={() => setShowCreateAccount(false)}
      />
      <LoginModal isOpen={showLogIn} onClose={() => setShowLogin(false)} />
    </>
  );
};

export default Navigation;

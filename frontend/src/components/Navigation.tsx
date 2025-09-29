import { Accessibility } from "lucide-react";
import Button from "./Button";
import { useState } from "react";
import { CreateAccountModal } from "./CreateAccountModal";

const Navigation = () => {
  const [showCreateAccount, setShowCreateAccount] = useState(false);

  return (
    <>
      <nav
        className="flex justify-between items-center p-6 text-white 
      bg-gradient-to-br from-slate-900 to-indigo-900"
      >
        <div className="flex items-center space-x-2">
          <Accessibility size={32} className="text-blue-400" />
          <span className="text-2xl font-bold">BoardGameSimulator</span>
        </div>
        <div className="space-x-4">
          <Button design="navBtn" onClick={() => setShowCreateAccount(true)}>
            Create Account
          </Button>
          <Button design="navBtn">Log In</Button>
        </div>
      </nav>

      <CreateAccountModal
        isOpen={showCreateAccount}
        onClose={() => setShowCreateAccount(false)}
      />
    </>
  );
};

export default Navigation;

import { Accessibility } from "lucide-react";
import { Link } from "react-router-dom";

const Footer = () => {
  return (
    <footer className="bg-gray-900 text-white">
      <div className="px-6 py-4 flex items-center">
        {/* Branding */}
        <Link to="/" className="flex items-center space-x-2 hover:opacity-80 transition-opacity cursor-pointer">
          <Accessibility size={28} className="text-blue-400" />
          <span className="text-lg font-semibold">BoardGameSimulator</span>
        </Link>
      </div>
    </footer>
  );
};

export default Footer;

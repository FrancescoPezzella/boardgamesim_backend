import { Accessibility } from "lucide-react";

const Footer = () => {
  return (
    <footer className="bg-gray-900 text-white">
      <div className="max-w-6xl mx-auto px-6 py-4 flex flex-col sm:flex-row items-center justify-between">
        {/* Branding */}
        <div className="flex items-center space-x-2 mb-3 sm:mb-0">
          <Accessibility size={28} className="text-blue-400" />
          <span className="text-lg font-semibold">BoardGameSimulator</span>
        </div>
      </div>
    </footer>
  );
};

export default Footer;


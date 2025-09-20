import { Settings, Dice6, Users } from "lucide-react";

const HowItWorks = () => {
  return (
    <div className="bg-white py-20">
      <div className="max-w-6xl mx-auto px-6">
        <h2 className="text-4xl font-bold text-center text-gray-800 mb-16">
          How It Works
        </h2>
        <div className="grid md:grid-cols-3 gap-8">
          <div className="text-center p-6">
            <div className="bg-purple-100 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
              <Settings size={32} className="text-purple-600" />
            </div>
            <h3 className="text-xl font-semibold mb-3 text-gray-800">
              Choose Your Tiles
            </h3>
            <p className="text-gray-600">
              Select from 8* different tile types - move forward, skip turns,
              draw cards, and more!
            </p>
          </div>
          <div className="text-center p-6">
            <div className="bg-blue-100 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
              <Dice6 size={32} className="text-blue-600" />
            </div>
            <h3 className="text-xl font-semibold mb-3 text-gray-800">
              Set Your Rules
            </h3>
            <p className="text-gray-600">
              Create a 20-30* tile linear path with custom events and win
              conditions.
            </p>
          </div>
          <div className="text-center p-6">
            <div className="bg-green-100 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
              <Users size={32} className="text-green-600" />
            </div>
            <h3 className="text-xl font-semibold mb-3 text-gray-800">
              Play & Chat
            </h3>
            <p className="text-gray-600">
              Share your custom board games with friends and enjoy playing
              together.
            </p>
          </div>
          <div className="col-span-full text-center text-gray-500">
            *Numbers are subject to change.
          </div>
        </div>
      </div>
    </div>
  );
};

export default HowItWorks;


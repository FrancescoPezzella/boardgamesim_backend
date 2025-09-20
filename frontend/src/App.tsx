import {
  Play,
  Users,
  Settings,
  ArrowRight,
  Gamepad2,
  Dice6,
} from "lucide-react";

const LandingPage = () => {
  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-600 via-blue-600 to-indigo-800">
      {/* Navigation */}
      <nav className="flex justify-between items-center p-6 text-white">
        <div className="flex items-center space-x-2">
          <Gamepad2 size={32} className="text-yellow-300" />
          <span className="text-2xl font-bold">BoardCraft</span>
        </div>
        <div className="space-x-4">
          <button className="px-4 py-2 text-white hover:text-yellow-300 transition-colors">
            About
          </button>
          <button className="px-6 py-2 bg-white text-purple-600 rounded-lg font-semibold hover:bg-gray-100 transition-colors">
            Log In
          </button>
        </div>
      </nav>

      {/* Hero Section */}
      <div className="flex flex-col items-center justify-center px-6 py-20 text-center text-white">
        <div className="max-w-4xl">
          <h1 className="text-6xl font-bold mb-6 leading-tight">
            Build Your Dream
            <span className="text-yellow-300"> Board Game</span>
          </h1>
          <p className="text-xl mb-8 text-gray-200 max-w-2xl mx-auto">
            Create custom Game of Life style games in minutes. Choose your
            tiles, set your rules, and play with friends!
          </p>

          <div className="flex flex-col sm:flex-row gap-4 justify-center">
            <button className="px-8 py-4 bg-yellow-400 text-purple-800 rounded-xl font-bold text-lg hover:bg-yellow-300 transition-all transform hover:scale-105 flex items-center justify-center space-x-2">
              <Play size={24} />
              <span>Start Creating</span>
              <ArrowRight size={20} />
            </button>
            <button className="px-8 py-4 border-2 border-white text-white rounded-xl font-semibold text-lg hover:bg-white hover:text-purple-600 transition-all">
              See Examples
            </button>
          </div>
        </div>
      </div>

      {/* How It Works */}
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
                Select from 8 different tile types - move forward, skip turns,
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
                Create a 20-30 tile linear path with your custom events and win
                conditions.
              </p>
            </div>
            <div className="text-center p-6">
              <div className="bg-green-100 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                <Users size={32} className="text-green-600" />
              </div>
              <h3 className="text-xl font-semibold mb-3 text-gray-800">
                Play & Share
              </h3>
              <p className="text-gray-600">
                Invite 2-4 friends to play your custom board game together on
                any device.
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Game Preview */}
      <div className="bg-gray-50 py-20">
        <div className="max-w-6xl mx-auto px-6 text-center">
          <h2 className="text-4xl font-bold text-gray-800 mb-8">
            See It In Action
          </h2>
          <div className="bg-white rounded-2xl shadow-xl p-8 max-w-4xl mx-auto">
            {/* Simple Board Preview */}
            <div className="grid grid-cols-10 gap-2 mb-6">
              {[...Array(20)].map((_, i) => (
                <div
                  key={i}
                  className={`aspect-square rounded-lg flex items-center justify-center text-sm font-semibold ${
                    i === 0
                      ? "bg-green-200 text-green-800"
                      : i === 19
                      ? "bg-red-200 text-red-800"
                      : i % 4 === 1
                      ? "bg-blue-100 text-blue-600"
                      : i % 4 === 2
                      ? "bg-yellow-100 text-yellow-600"
                      : i % 4 === 3
                      ? "bg-purple-100 text-purple-600"
                      : "bg-gray-100 text-gray-600"
                  }`}
                >
                  {i === 0
                    ? "🏁"
                    : i === 19
                    ? "🎯"
                    : i % 4 === 1
                    ? "⬆️"
                    : i % 4 === 2
                    ? "🎴"
                    : i % 4 === 3
                    ? "⏭️"
                    : "→"}
                </div>
              ))}
            </div>
            <p className="text-gray-600 mb-6">
              Example board: Start → Move tiles → Event cards → Skip turns →
              Finish
            </p>
            <button className="px-6 py-3 bg-purple-600 text-white rounded-lg font-semibold hover:bg-purple-700 transition-colors">
              Try Building This
            </button>
          </div>
        </div>
      </div>

      {/* Call to Action */}
      <div className="bg-gradient-to-r from-purple-600 to-blue-600 py-20">
        <div className="max-w-4xl mx-auto text-center px-6">
          <h2 className="text-4xl font-bold text-white mb-6">
            Ready to Create Your First Game?
          </h2>
          <p className="text-xl text-gray-200 mb-8">
            Join thousands of players creating custom board games every day.
          </p>
          <button className="px-10 py-4 bg-yellow-400 text-purple-800 rounded-xl font-bold text-xl hover:bg-yellow-300 transition-all transform hover:scale-105">
            Get Started - It's Free!
          </button>
        </div>
      </div>

      {/* Footer */}
      <footer className="bg-gray-900 text-white py-8">
        <div className="max-w-6xl mx-auto px-6 text-center">
          <div className="flex items-center justify-center space-x-2 mb-4">
            <Gamepad2 size={24} className="text-yellow-300" />
            <span className="text-xl font-semibold">BoardCraft</span>
          </div>
          <p className="text-gray-400">
            Making board game creation simple and fun.
          </p>
        </div>
      </footer>
    </div>
  );
};

export default LandingPage;

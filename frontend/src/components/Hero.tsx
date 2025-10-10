import { useState } from "react";
import { Dices } from "lucide-react";
import Button from "./Button";
import { CreateGameModal } from "./modals/CreateGameModal";
import { BrowseSessionsModal } from "./modals/BrowseSessionsModal";

const Hero = () => {
  const [showGame, setShowGame] = useState(false);
  const [showBrowseSessions, setShowBrowseSessions] = useState(false);

  return (
    <>
      <div
        className="flex flex-col items-center justify-center px-6 py-20 text-center
    bg-gradient-to-br from-slate-800 to-indigo-800"
      >
        <div className="max-w-4xl">
          <h1 className="text-6xl font-semibold mb-6 leading-tight text-white">
            Build Your Own
            <span className="text-blue-200"> Board Game</span>
          </h1>
          <p className="text-xl mb-8 text-gray-200 max-w-2xl mx-auto">
            Board Game Simulator allows you to customize a board game accoridng
            your taste. Choose your tiles, set your rules, and play with friends
          </p>

          <div className="flex flex-col sm:flex-row gap-4 justify-center">
            <Button design="whiteBtn" onClick={() => setShowGame(true)}>
              <span>Start Creating</span>
              <Dices size={20} />
            </Button>
            <Button design="whiteBtn" onClick={() => setShowBrowseSessions(true)}>
              View Sessions
            </Button>
          </div>
        </div>
      </div>
      <CreateGameModal isOpen={showGame} onClose={() => setShowGame(false)} />
      <BrowseSessionsModal
        isOpen={showBrowseSessions}
        onClose={() => setShowBrowseSessions(false)}
      />
    </>
  );
};

export default Hero;

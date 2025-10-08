import { useState } from "react";
import Button from "./Button";
import { CreateGameModal } from "./modals/CreateGameModal";
import type { BoardTile } from "./modals/CreateGameModal";
import type { TileActionType } from "../types/api";
import { apiClient } from "../config/api";

const GamePreview = () => {
  const [showModal, setShowModal] = useState(false);
  const [presetTiles, setPresetTiles] = useState<BoardTile[]>([]);
  const [presetGameName, setPresetGameName] = useState<string>("YourVeryFirstGame1");

  // Generate 20 random tiles for the preset game
  const generateRandomTiles = (): BoardTile[] => {
    const tileActions: TileActionType[] = [
      "DEFAULT",
      "MOVE_FORWARD",
      "MOVE_BACK",
      "SKIP_TURN",
      "DRAW_CARD",
      "ROLL_AGAIN",
      "TELEPORT",
      "BACK_TO_BEGINNING"
    ];

    return Array.from({ length: 20 }, (_, i) => {
      // Randomly select an action type
      const randomAction = tileActions[Math.floor(Math.random() * tileActions.length)];

      // Determine if the action needs a value
      let actionValue: number | undefined;
      if (randomAction === "MOVE_FORWARD" || randomAction === "MOVE_BACK") {
        actionValue = Math.floor(Math.random() * 5) + 1; // Random value between 1 and 5
      } else if (randomAction === "TELEPORT") {
        actionValue = Math.floor(Math.random() * 20); // Random position between 0 and 19
      }

      return {
        id: `preset-tile-${i}`,
        position: i,
        actionType: randomAction,
        actionValue
      };
    });
  };

  // Find the next available game name by checking existing games
  const findAvailableGameName = async (): Promise<string> => {
    try {
      const allGamesResponse = await apiClient.getAllGames();
      const existingNames = allGamesResponse.games.map(game =>
        game.gameName.toLowerCase()
      );

      const baseName = "YourVeryFirstGame";
      let counter = 1;
      let candidateName = `${baseName}${counter}`;

      // Keep incrementing until we find an available name
      while (existingNames.includes(candidateName.toLowerCase())) {
        counter++;
        candidateName = `${baseName}${counter}`;
      }

      return candidateName;
    } catch (error) {
      console.error("Error fetching games:", error);
      // Fallback to a default name if API call fails
      return "YourVeryFirstGame1";
    }
  };

  const handleTryBuilding = async () => {
    // Find the next available game name
    const availableName = await findAvailableGameName();
    setPresetGameName(availableName);

    // Generate new random tiles each time the button is clicked
    setPresetTiles(generateRandomTiles());
    setShowModal(true);
  };

  return (
    <>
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
                  className={`aspect-square rounded-lg flex items-center justify-center text-sm font-semibold ${i === 0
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
            <Button onClick={handleTryBuilding}>Try Building This</Button>
          </div>
        </div>
      </div>

      <CreateGameModal
        isOpen={showModal}
        onClose={() => setShowModal(false)}
        initialGameName={presetGameName}
        initialDescription="This is a description"
        initialTiles={presetTiles}
      />
    </>
  );
};

export default GamePreview;


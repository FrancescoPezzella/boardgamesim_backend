import { Dialog } from "@headlessui/react";
import { useState, useEffect } from "react";
import {
  Egg,
  Plus,
  Trash2,
  ArrowRight,
  ArrowLeft,
  SkipForward,
  Shuffle,
  Frown,
  Shell,
  Target,
  Save,
  X,
} from "lucide-react";
import { apiClient } from "../../config/api";
import { useAuth } from "../../contexts/AuthContext";
import type { TileActionType, GameTileDTO, CreateGameRequest } from "../../types/api";

interface CreateGameModalProps {
  isOpen: boolean;
  onClose: () => void;
  initialGameName?: string;
  initialDescription?: string;
  initialTiles?: BoardTile[];
}

// Define the possible actions
const TILE_ACTIONS = [
  {
    id: "DEFAULT" as TileActionType,
    name: "Default",
    icon: Egg,
    color: "bg-orange-500",
    description: "Default tile, no effect",
    needsValue: false,
  },
  {
    id: "MOVE_FORWARD" as TileActionType,
    name: "Move Forward",
    icon: ArrowRight,
    color: "bg-green-500",
    description: "Move player forward by specified spaces",
    needsValue: true,
  },
  {
    id: "MOVE_BACK" as TileActionType,
    name: "Move Back",
    icon: ArrowLeft,
    color: "bg-red-500",
    description: "Move player backward by specified spaces",
    needsValue: true,
  },
  {
    id: "SKIP_TURN" as TileActionType,
    name: "Skip Turn",
    icon: SkipForward,
    color: "bg-yellow-500",
    description: "Skip the next turn",
    needsValue: false,
  },
  {
    id: "DRAW_CARD" as TileActionType,
    name: "Draw Event Card",
    icon: Shuffle,
    color: "bg-purple-500",
    description: "Draw a random event card",
    needsValue: false,
  },
  {
    id: "ROLL_AGAIN" as TileActionType,
    name: "Roll Again",
    icon: Shell,
    color: "bg-blue-500",
    description: "Roll Again",
    needsValue: false,
  },
  {
    id: "TELEPORT" as TileActionType,
    name: "Teleport",
    icon: Target,
    color: "bg-pink-500",
    description: "Teleport to a specific tile",
    needsValue: true,
  },
  {
    id: "BACK_TO_BEGINNING" as TileActionType,
    name: "Beginning",
    icon: Frown,
    color: "bg-indigo-500",
    description: "Go back to the beginning",
    needsValue: false,
  },
];

export interface BoardTile {
  id: string;
  position: number;
  actionType: TileActionType;
  actionValue?: number;
}

export function CreateGameModal({
  isOpen,
  onClose,
  initialGameName,
  initialDescription,
  initialTiles
}: CreateGameModalProps) {
  const { user, isAuthenticated } = useAuth();
  const [gameName, setGameName] = useState("");
  const [description, setDescription] = useState("");
  const [boardTiles, setBoardTiles] = useState<BoardTile[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");
  const [mobileView, setMobileView] = useState<"form" | "board">("form");

  // Set initial values when modal opens with preset data
  useEffect(() => {
    if (isOpen && initialGameName) {
      setGameName(initialGameName);
    }
    if (isOpen && initialDescription) {
      setDescription(initialDescription);
    }
    if (isOpen && initialTiles && initialTiles.length > 0) {
      setBoardTiles(initialTiles);
    }
  }, [isOpen, initialGameName, initialDescription, initialTiles]);

  const addTile = (actionType: TileActionType) => {
    const actionConfig = TILE_ACTIONS.find((a) => a.id === actionType);

    const newTile: BoardTile = {
      id: `tile-${Date.now()}`,
      position: boardTiles.length,
      actionType,
      actionValue: actionConfig?.needsValue ? 1 : undefined,
    };
    setBoardTiles([...boardTiles, newTile]);
  };

  const removeTile = (tileId: string) => {
    setBoardTiles(boardTiles.filter((tile) => tile.id !== tileId));
  };

  const updateTileValue = (tileId: string, value: number) => {
    setBoardTiles(
      boardTiles.map((tile) => (tile.id === tileId ? { ...tile, actionValue: value } : tile))
    );
  };

  // Does a tile need a value?
  const tileNeedsValue = (actionType: TileActionType): boolean => {
    const actionConfig = TILE_ACTIONS.find((a) => a.id === actionType);
    return actionConfig?.needsValue || false;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");

    // Check if user is authenticated
    if (!isAuthenticated || !user) {
      setError("You must log in before creating a new game.");
      return;
    }

    if (!gameName.trim()) {
      setError("Game name is required");
      return;
    }

    if (boardTiles.length < 5) {
      setError("Board must have at least 5 tiles");
      return;
    }

    const invalidTeleports = boardTiles.filter(
      (tile) =>
        tile.actionType === "TELEPORT" &&
        tile.actionValue !== undefined &&
        tile.actionValue >= boardTiles.length
    );

    if (invalidTeleports.length > 0) {
      setError("Teleport tiles cannot target tiles beyond the board length");
      return;
    }

    setIsLoading(true);

    try {
      // Check for duplicate game names
      const allGamesResponse = await apiClient.getAllGames();
      const duplicateGame = allGamesResponse.games.find(
        (game) => game.gameName.toLowerCase() === gameName.trim().toLowerCase()
      );

      if (duplicateGame) {
        setError(`A game with the name "${gameName.trim()}" already exists. Please choose a different name.`);
        setIsLoading(false);
        return;
      }

      // Convert BoardTile to GameTileDTO
      const gameTiles: GameTileDTO[] = boardTiles.map(tile => ({
        position: tile.position,
        actionType: tile.actionType,
        actionValue: tile.actionValue
      }));

      const createGameRequest: CreateGameRequest = {
        gameName: gameName.trim(),
        gameDescription: description.trim(),
        creatorId: user.id, // Use actual logged-in user ID
        tiles: gameTiles
      };

      const response = await apiClient.createGame(createGameRequest);

      console.log("Game created successfully:", response);

      // Clear form
      setGameName("");
      setDescription("");
      setBoardTiles([]);
      onClose();

      alert(`Game "${response.gameName}" created successfully!`);
    } catch (err) {
      console.error("Game creation error:", err);
      setError(err instanceof Error ? err.message : "Failed to create game. Try again.");
    } finally {
      setIsLoading(false);
    }
  };

  const getActionIcon = (actionType: TileActionType) => {
    const action = TILE_ACTIONS.find((a) => a.id === actionType);
    return action ? action.icon : Plus;
  };

  const getActionColor = (actionType: TileActionType) => {
    const action = TILE_ACTIONS.find((a) => a.id === actionType);
    return action ? action.color : "bg-gray-500";
  };

  const getActionConfig = (actionType: TileActionType) => {
    return TILE_ACTIONS.find((a) => a.id === actionType);
  };

  return (
    <Dialog open={isOpen} onClose={onClose} className="relative z-50">
      {/* Backdrop */}
      <div className="fixed inset-0 bg-black/50" aria-hidden="true" />

      {/* Full-screen container */}
      <div className="fixed inset-0 flex items-center justify-center p-2 sm:p-4">
        <Dialog.Panel className="mx-auto w-full max-w-4xl lg:max-w-6xl bg-white rounded-lg shadow-xl max-h-[95vh] sm:max-h-[90vh] flex flex-col">
          {/* Mobile Header */}
          <div className="lg:hidden flex items-center justify-between p-4 border-b border-gray-200 flex-shrink-0">
            <Dialog.Title className="text-xl font-bold">
              Create Your Game
            </Dialog.Title>
            <div className="flex items-center space-x-2">
              <button
                type="button"
                onClick={() =>
                  setMobileView(mobileView === "form" ? "board" : "form")
                }
                className="p-2 rounded-lg border border-gray-300"
              >
                {mobileView === "form" ? "View Board" : "View Form"}
              </button>
              <button
                type="button"
                onClick={onClose}
                className="p-2 rounded-lg border border-gray-300"
              >
                <X size={16} />
              </button>
            </div>
          </div>

          <div className="flex flex-col lg:flex-row flex-1 min-h-0">
            {/* Left Panel - Game Info & Actions */}
            <div
              className={`
              ${mobileView === "form" ? "flex" : "hidden"} 
              lg:flex lg:w-1/3 flex-col p-4 sm:p-6 border-b lg:border-b-0 lg:border-r border-gray-200 overflow-y-auto
            `}
            >
              <Dialog.Title className="hidden lg:block text-2xl font-bold mb-6">
                Create Your Game
              </Dialog.Title>

              <form onSubmit={handleSubmit} className="space-y-6 flex-1">
                {/* Game Info */}
                <div className="space-y-4">
                  <div>
                    <label
                      htmlFor="gameName"
                      className="block text-sm font-medium mb-2"
                    >
                      Game Name
                    </label>
                    <input
                      id="gameName"
                      type="text"
                      value={gameName}
                      onChange={(e) => setGameName(e.target.value)}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm sm:text-base"
                      placeholder="My Awesome Game"
                      required
                      disabled={isLoading}
                    />
                  </div>

                  <div>
                    <label
                      htmlFor="description"
                      className="block text-sm font-medium mb-2"
                    >
                      Description
                    </label>
                    <textarea
                      id="description"
                      value={description}
                      onChange={(e) => setDescription(e.target.value)}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 h-20 resize-none text-sm sm:text-base"
                      placeholder="Describe your game..."
                      disabled={isLoading}
                    />
                  </div>
                </div>

                {/* Tile Actions */}
                <div>
                  <h3 className="text-lg font-semibold mb-3">Tile Actions</h3>
                  <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-2 gap-2">
                    {TILE_ACTIONS.map((action) => {
                      const IconComponent = action.icon;
                      return (
                        <button
                          key={action.id}
                          type="button"
                          onClick={() => addTile(action.id)}
                          className="p-2 sm:p-3 rounded-lg border-2 border-transparent hover:border-gray-300 transition-all text-left"
                          disabled={isLoading}
                        >
                          <div className="flex items-center space-x-2">
                            <div
                              className={`w-5 h-5 sm:w-6 sm:h-6 rounded ${action.color} flex items-center justify-center flex-shrink-0`}
                            >
                              <IconComponent size={12} className="text-white" />
                            </div>
                            <span className="text-xs sm:text-sm font-medium truncate">
                              {action.name}
                            </span>
                          </div>
                        </button>
                      );
                    })}
                  </div>
                </div>

                {/* Win Condition */}
                <div className="flex-1">
                  <h3 className="text-lg font-semibold mb-3">Win Condition</h3>
                  <div className="p-3 bg-green-50 border border-green-200 rounded-lg">
                    <div className="flex items-center space-x-2">
                      <Target className="text-green-600" size={18} />
                      <span className="text-sm font-medium">Reach the End</span>
                    </div>
                    <p className="text-xs text-gray-600 mt-1">
                      First player to reach the final tile wins
                    </p>
                  </div>
                </div>

                {error && (
                  <div className="p-3 bg-red-100 text-red-700 rounded-lg text-sm">
                    {error}
                  </div>
                )}

                {/* Buttons */}
                <div className="flex flex-col sm:flex-row gap-2 sm:gap-3 pt-4">
                  <button
                    type="submit"
                    disabled={isLoading || boardTiles.length < 5}
                    className="flex-1 bg-blue-600 text-white py-2 px-4 rounded-lg hover:bg-blue-700 disabled:bg-gray-400 disabled:cursor-not-allowed font-medium flex items-center justify-center space-x-2 text-sm sm:text-base"
                  >
                    <Save size={16} />
                    <span>{isLoading ? "Creating..." : "Create Game"}</span>
                  </button>

                  <button
                    type="button"
                    onClick={onClose}
                    disabled={isLoading}
                    className="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 text-sm sm:text-base"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>

            {/* Right Panel - Board Editor */}
            <div
              className={`
              ${mobileView === "board" ? "flex" : "hidden"} 
              lg:flex lg:w-2/3 flex-col bg-gray-50 flex-1
            `}
            >
              <div className="p-4 border-b border-gray-200 flex-shrink-0">
                <div className="flex items-center justify-between">
                  <h3 className="text-lg font-semibold">Board Editor</h3>
                  <div className="text-sm text-gray-600">
                    {boardTiles.length} tiles
                  </div>
                </div>
              </div>

              {/* Scrollable content area */}
              <div className="flex-1 min-h-0 p-2 sm:p-4">
                <div className="bg-white rounded-lg border-2 border-dashed border-gray-300 p-3 sm:p-4 h-full overflow-y-auto">
                  {boardTiles.length === 0 ? (
                    <div className="flex items-center justify-center h-full text-gray-500">
                      <div className="text-center">
                        <Plus
                          size={32}
                          className="mx-auto mb-2 opacity-50 sm:hidden"
                        />
                        <Plus
                          size={48}
                          className="mx-auto mb-2 opacity-50 hidden sm:block"
                        />
                        <p className="text-sm sm:text-base">
                          Add tiles to start building your board
                        </p>
                        <p className="text-xs text-gray-600 mt-1">
                          {window.innerWidth < 1024
                            ? "Switch to form view to add tiles"
                            : "Click on tile actions to add them"}
                        </p>
                      </div>
                    </div>
                  ) : (
                    <div className="flex flex-wrap gap-1 sm:gap-2 justify-center">
                      {boardTiles.map((tile) => {
                        const IconComponent = getActionIcon(tile.actionType);
                        const colorClass = getActionColor(tile.actionType);
                        const actionConfig = getActionConfig(tile.actionType);
                        const needsValue = tileNeedsValue(tile.actionType);

                        return (
                          <div
                            key={tile.id}
                            className="relative group"
                            style={{ minHeight: "80px", minWidth: "70px" }}
                          >
                            <div
                              className={`${colorClass} text-white p-2 sm:p-3 rounded-lg shadow-md hover:shadow-lg transition-all cursor-pointer h-full flex flex-col justify-between`}
                            >
                              <div className="flex flex-col items-center space-y-1">
                                <IconComponent
                                  size={16}
                                  className="sm:size-5"
                                />
                                <span className="text-xs font-medium text-center leading-tight">
                                  {actionConfig?.name.split(" ")[0] || "Tile"}
                                </span>
                              </div>

                              {/* Value input for numeric actions */}
                              {needsValue && (
                                <div className="flex flex-col items-center mt-1 sm:mt-2">
                                  <label className="text-xs text-white/80 mb-1 whitespace-nowrap">
                                    {tile.actionType === "TELEPORT"
                                      ? "Target"
                                      : "Spaces"}
                                  </label>
                                  <input
                                    type="number"
                                    value={tile.actionValue || 1}
                                    onChange={(e) =>
                                      updateTileValue(
                                        tile.id,
                                        parseInt(e.target.value) || 1
                                      )
                                    }
                                    className="w-10 h-5 sm:w-12 sm:h-6 text-xs text-center border border-white/30 bg-white/20 text-white rounded focus:outline-none focus:border-white/50"
                                    min="1"
                                    max={
                                      tile.actionType === "TELEPORT"
                                        ? boardTiles.length - 1
                                        : "10"
                                    }
                                    title={
                                      tile.actionType === "TELEPORT"
                                        ? `Target tile number (0-${boardTiles.length - 1})`
                                        : "Number of spaces"
                                    }
                                  />
                                </div>
                              )}
                            </div>

                            {/* Remove button */}
                            <button
                              onClick={() => removeTile(tile.id)}
                              className="absolute -top-1 -right-1 sm:-top-2 sm:-right-2 bg-red-500 text-white rounded-full p-1 opacity-100 lg:opacity-0 lg:group-hover:opacity-100 transition-opacity"
                            >
                              <Trash2 size={10} className="sm:size-3" />
                            </button>
                          </div>
                        );
                      })}
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </Dialog.Panel>
      </div>
    </Dialog>
  );
}

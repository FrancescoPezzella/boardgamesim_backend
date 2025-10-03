import { Dialog } from "@headlessui/react";
import { useState, useRef } from "react";
import {
    Plus,
    Trash2,
    ArrowRight,
    ArrowLeft,
    SkipForward,
    Shuffle,
    Star,
    Minus,
    Target,
    Save,
    Play
} from "lucide-react";

interface CreateGameModalProps {
    isOpen: boolean;
    onClose: () => void;
}

// Define the 8 tile actions
const TILE_ACTIONS = [
    { id: 'move-forward', name: 'Move Forward', icon: ArrowRight, color: 'bg-green-500', description: 'Move player forward by specified spaces' },
    { id: 'move-back', name: 'Move Back', icon: ArrowLeft, color: 'bg-red-500', description: 'Move player backward by specified spaces' },
    { id: 'skip-turn', name: 'Skip Turn', icon: SkipForward, color: 'bg-yellow-500', description: 'Skip the next turn' },
    { id: 'draw-card', name: 'Draw Event Card', icon: Shuffle, color: 'bg-purple-500', description: 'Draw a random event card' },
    { id: 'gain-points', name: 'Gain Points', icon: Star, color: 'bg-blue-500', description: 'Gain points' },
    { id: 'lose-points', name: 'Lose Points', icon: Minus, color: 'bg-orange-500', description: 'Lose points' },
    { id: 'teleport', name: 'Teleport', icon: Target, color: 'bg-pink-500', description: 'Teleport to a specific tile' },
    { id: 'special', name: 'Special Action', icon: Star, color: 'bg-indigo-500', description: 'Custom special action' }
];

interface BoardTile {
    id: string;
    position: number;
    action: string;
    value?: number;
}

export function CreateGameModal({ isOpen, onClose }: CreateGameModalProps) {
    const [gameName, setGameName] = useState("");
    const [description, setDescription] = useState("");
    const [boardTiles, setBoardTiles] = useState<BoardTile[]>([]);
    const [selectedAction, setSelectedAction] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState("");
    const boardRef = useRef<HTMLDivElement>(null);

    const addTile = (action: string) => {
        const newTile: BoardTile = {
            id: `tile-${Date.now()}`,
            position: boardTiles.length,
            action,
            value: action.includes('move') || action.includes('points') ? 1 : undefined
        };
        setBoardTiles([...boardTiles, newTile]);
    };

    const removeTile = (tileId: string) => {
        setBoardTiles(boardTiles.filter(tile => tile.id !== tileId));
    };

    const updateTileValue = (tileId: string, value: number) => {
        setBoardTiles(boardTiles.map(tile =>
            tile.id === tileId ? { ...tile, value } : tile
        ));
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setError("");

        if (!gameName.trim()) {
            setError("Game name is required");
            return;
        }

        if (boardTiles.length < 5) {
            setError("Board must have at least 5 tiles");
            return;
        }

        setIsLoading(true);

        try {
            // TODO: Implement API call to save game
            console.log("Creating game:", {
                name: gameName,
                description,
                tiles: boardTiles
            });

            // Clear form
            setGameName("");
            setDescription("");
            setBoardTiles([]);
            onClose();

            alert("Game created successfully!");
        } catch (err) {
            console.error("Game creation error:", err);
            setError("Failed to create game. Try again.");
        } finally {
            setIsLoading(false);
        }
    };

    const getActionIcon = (actionId: string) => {
        const action = TILE_ACTIONS.find(a => a.id === actionId);
        return action ? action.icon : Plus;
    };

    const getActionColor = (actionId: string) => {
        const action = TILE_ACTIONS.find(a => a.id === actionId);
        return action ? action.color : 'bg-gray-500';
    };

    return (
        <Dialog open={isOpen} onClose={onClose} className="relative z-50">
            {/* Backdrop */}
            <div className="fixed inset-0 bg-black/50" aria-hidden="true" />

            {/* Full-screen container */}
            <div className="fixed inset-0 flex items-center justify-center p-4">
                <Dialog.Panel className="mx-auto max-w-6xl w-full bg-white rounded-lg shadow-xl max-h-[90vh] overflow-hidden">
                    <div className="flex h-full">
                        {/* Left Panel - Game Info & Actions */}
                        <div className="w-1/3 p-6 border-r border-gray-200 overflow-y-auto">
                            <Dialog.Title className="text-2xl font-bold mb-6">
                                Create Your Game
                            </Dialog.Title>

                            <form onSubmit={handleSubmit} className="space-y-6">
                                {/* Game Info */}
                                <div>
                                    <label htmlFor="gameName" className="block text-sm font-medium mb-2">
                                        Game Name
                                    </label>
                                    <input
                                        id="gameName"
                                        type="text"
                                        value={gameName}
                                        onChange={(e) => setGameName(e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        placeholder="My Awesome Game"
                                        required
                                        disabled={isLoading}
                                    />
                                </div>

                                <div>
                                    <label htmlFor="description" className="block text-sm font-medium mb-2">
                                        Description
                                    </label>
                                    <textarea
                                        id="description"
                                        value={description}
                                        onChange={(e) => setDescription(e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 h-20 resize-none"
                                        placeholder="Describe your game..."
                                        disabled={isLoading}
                                    />
                                </div>

                                {/* Tile Actions */}
                                <div>
                                    <h3 className="text-lg font-semibold mb-3">Tile Actions</h3>
                                    <div className="grid grid-cols-2 gap-2">
                                        {TILE_ACTIONS.map((action) => {
                                            const IconComponent = action.icon;
                                            return (
                                                <button
                                                    key={action.id}
                                                    type="button"
                                                    onClick={() => addTile(action.id)}
                                                    className={`p-3 rounded-lg border-2 border-transparent hover:border-gray-300 transition-all text-left ${selectedAction === action.id ? 'border-blue-500 bg-blue-50' : ''}`}
                                                    disabled={isLoading}
                                                >
                                                    <div className="flex items-center space-x-2">
                                                        <div className={`w-6 h-6 rounded ${action.color} flex items-center justify-center`}>
                                                            <IconComponent size={14} className="text-white" />
                                                        </div>
                                                        <span className="text-sm font-medium">{action.name}</span>
                                                    </div>
                                                </button>
                                            );
                                        })}
                                    </div>
                                </div>

                                {/* Win Condition */}
                                <div>
                                    <h3 className="text-lg font-semibold mb-3">Win Condition</h3>
                                    <div className="p-3 bg-green-50 border border-green-200 rounded-lg">
                                        <div className="flex items-center space-x-2">
                                            <Target className="text-green-600" size={20} />
                                            <span className="text-sm font-medium">Reach the End</span>
                                        </div>
                                        <p className="text-xs text-gray-600 mt-1">First player to reach the final tile wins</p>
                                    </div>
                                </div>

                                {error && (
                                    <div className="p-3 bg-red-100 text-red-700 rounded-lg text-sm">
                                        {error}
                                    </div>
                                )}

                                <div className="flex gap-3">
                                    <button
                                        type="submit"
                                        disabled={isLoading || boardTiles.length < 5}
                                        className="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 disabled:bg-gray-400 disabled:cursor-not-allowed font-medium flex items-center justify-center space-x-2"
                                    >
                                        <Save size={16} />
                                        <span>{isLoading ? "Creating..." : "Create Game"}</span>
                                    </button>

                                    <button
                                        type="button"
                                        onClick={onClose}
                                        disabled={isLoading}
                                        className="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50"
                                    >
                                        Cancel
                                    </button>
                                </div>
                            </form>
                        </div>

                        {/* Right Panel - Board Editor */}
                        <div className="w-2/3 p-6 bg-gray-50">
                            <div className="flex items-center justify-between mb-4">
                                <h3 className="text-lg font-semibold">Board Editor</h3>
                                <div className="text-sm text-gray-600">
                                    {boardTiles.length} tiles
                                </div>
                            </div>

                            <div
                                ref={boardRef}
                                className="bg-white rounded-lg border-2 border-dashed border-gray-300 p-4 min-h-[400px]"
                            >
                                {boardTiles.length === 0 ? (
                                    <div className="flex items-center justify-center h-full text-gray-500">
                                        <div className="text-center">
                                            <Plus size={48} className="mx-auto mb-2 opacity-50" />
                                            <p>Add tiles to start building your board</p>
                                            <p className="text-sm">Click on tile actions to add them</p>
                                        </div>
                                    </div>
                                ) : (
                                    <div className="flex flex-wrap gap-2">
                                        {boardTiles.map((tile, index) => {
                                            const IconComponent = getActionIcon(tile.action);
                                            const colorClass = getActionColor(tile.action);
                                            const action = TILE_ACTIONS.find(a => a.id === tile.action);

                                            return (
                                                <div
                                                    key={tile.id}
                                                    className="relative group"
                                                >
                                                    <div className={`${colorClass} text-white p-3 rounded-lg shadow-md hover:shadow-lg transition-all cursor-pointer min-w-[80px] text-center`}>
                                                        <div className="flex flex-col items-center space-y-1">
                                                            <IconComponent size={20} />
                                                            <span className="text-xs font-medium">
                                                                {action?.name.split(' ')[0] || 'Tile'}
                                                            </span>
                                                            {tile.value !== undefined && (
                                                                <span className="text-xs bg-white/20 px-1 rounded">
                                                                    {tile.value}
                                                                </span>
                                                            )}
                                                        </div>
                                                    </div>

                                                    {/* Remove button */}
                                                    <button
                                                        onClick={() => removeTile(tile.id)}
                                                        className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity"
                                                    >
                                                        <Trash2 size={12} />
                                                    </button>

                                                    {/* Value input for numeric actions */}
                                                    {(tile.action.includes('move') || tile.action.includes('points')) && (
                                                        <div className="absolute -bottom-8 left-1/2 transform -translate-x-1/2">
                                                            <input
                                                                type="number"
                                                                value={tile.value || 1}
                                                                onChange={(e) => updateTileValue(tile.id, parseInt(e.target.value) || 1)}
                                                                className="w-12 h-6 text-xs text-center border border-gray-300 rounded"
                                                                min="1"
                                                                max="10"
                                                            />
                                                        </div>
                                                    )}
                                                </div>
                                            );
                                        })}
                                    </div>
                                )}
                            </div>

                            {/* Board Preview */}
                            {boardTiles.length > 0 && (
                                <div className="mt-4">
                                    <h4 className="text-sm font-medium mb-2">Linear Board Preview</h4>
                                    <div className="flex overflow-x-auto space-x-1 p-2 bg-white rounded border">
                                        {boardTiles.map((tile, index) => {
                                            const IconComponent = getActionIcon(tile.action);
                                            const colorClass = getActionColor(tile.action);

                                            return (
                                                <div
                                                    key={tile.id}
                                                    className={`${colorClass} text-white p-2 rounded text-center min-w-[40px] flex flex-col items-center space-y-1`}
                                                >
                                                    <IconComponent size={12} />
                                                    <span className="text-xs">{index + 1}</span>
                                                </div>
                                            );
                                        })}
                                    </div>
                                </div>
                            )}
                        </div>
                    </div>
                </Dialog.Panel>
            </div>
        </Dialog>
    );
}


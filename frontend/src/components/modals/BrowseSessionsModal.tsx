import { Dialog } from "@headlessui/react";
import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { apiClient } from "../../config/api";
import type { SessionData, GameData } from "../../types/api";
import { useAuth } from "../../contexts/AuthContext";

interface BrowseSessionsModalProps {
    isOpen: boolean;
    onClose: () => void;
}

export function BrowseSessionsModal({ isOpen, onClose }: BrowseSessionsModalProps) {
    const navigate = useNavigate();
    const { user } = useAuth();
    const [sessions, setSessions] = useState<SessionData[]>([]);
    const [games, setGames] = useState<GameData[]>([]);
    const [selectedGameId, setSelectedGameId] = useState<number | undefined>(undefined);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState("");
    const [showCreateSession, setShowCreateSession] = useState(false);

    // Create session form state
    const [createSessionData, setCreateSessionData] = useState({
        gameId: "",
        sessionName: "",
        minPlayers: 2,
        maxPlayers: 4
    });
    const [createError, setCreateError] = useState("");
    const [isCreating, setIsCreating] = useState(false);

    // Fetch games for filter dropdown
    useEffect(() => {
        if (isOpen) {
            fetchGames();
            fetchSessions();
        }
    }, [isOpen]);

    // Refetch sessions when filter changes
    useEffect(() => {
        if (isOpen) {
            fetchSessions();
        }
    }, [selectedGameId]);

    const fetchGames = async () => {
        try {
            const data = await apiClient.getAllGames();
            setGames(data.games);
        } catch (err) {
            console.error("Failed to fetch games:", err);
        }
    };

    const fetchSessions = async () => {
        setIsLoading(true);
        setError("");
        try {
            const data = await apiClient.getAvailableSessions(selectedGameId);
            setSessions(data);
        } catch (err) {
            console.error("Failed to fetch sessions:", err);
            setError(err instanceof Error ? err.message : "Failed to load sessions");
        } finally {
            setIsLoading(false);
        }
    };

    const handleJoinSession = async (sessionId: number) => {
        try {
            await apiClient.joinSession(sessionId);
            onClose();
            navigate(`/lobby/${sessionId}`);
        } catch (err) {
            console.error("Failed to join session:", err);
            setError(err instanceof Error ? err.message : "Failed to join session");
        }
    };

    const handleViewSession = (sessionId: number) => {
        onClose();
        navigate(`/lobby/${sessionId}`);
    };

    const isUserInSession = (session: SessionData): boolean => {
        if (!user) return false;
        return session.players.some(player => player.userId === user.id);
    };

    const handleCreateSession = async (e: React.FormEvent) => {
        e.preventDefault();
        setCreateError("");

        // Validation
        if (!createSessionData.gameId) {
            setCreateError("Please select a board game");
            return;
        }
        if (!createSessionData.sessionName.trim()) {
            setCreateError("Please enter a session name");
            return;
        }
        if (createSessionData.minPlayers < 1) {
            setCreateError("Minimum players must be at least 1");
            return;
        }
        if (createSessionData.maxPlayers < createSessionData.minPlayers) {
            setCreateError("Maximum players must be greater than or equal to minimum players");
            return;
        }

        setIsCreating(true);

        try {
            const response = await apiClient.createSession({
                gameId: Number(createSessionData.gameId),
                sessionName: createSessionData.sessionName.trim(),
                minPlayers: createSessionData.minPlayers,
                maxPlayers: createSessionData.maxPlayers
            });

            // Reset form
            setCreateSessionData({
                gameId: "",
                sessionName: "",
                minPlayers: 2,
                maxPlayers: 4
            });
            setShowCreateSession(false);

            // Navigate to the newly created session lobby
            navigate(`/lobby/${response.sessionId}`);
            onClose();
        } catch (err) {
            console.error("Failed to create session:", err);
            setCreateError(err instanceof Error ? err.message : "Failed to create session");
        } finally {
            setIsCreating(false);
        }
    };

    return (
        <Dialog open={isOpen} onClose={onClose} className="relative z-50">
            <div className="fixed inset-0 bg-black/30" aria-hidden="true" />

            <div className="fixed inset-0 flex items-center justify-center p-4">
                <Dialog.Panel className="mx-auto max-w-3xl w-full rounded-lg bg-white p-6 shadow-xl">
                    <Dialog.Title className="text-2xl font-bold mb-4">
                        Browse Game Sessions
                    </Dialog.Title>

                    {/* Filter Section */}
                    <div className="mb-6">
                        <label htmlFor="gameFilter" className="block text-sm font-medium text-gray-700 mb-2">
                            Filter by Game
                        </label>
                        <select
                            id="gameFilter"
                            value={selectedGameId || ""}
                            onChange={(e) => setSelectedGameId(e.target.value ? Number(e.target.value) : undefined)}
                            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                        >
                            <option value="">All Games</option>
                            {games.map((game) => (
                                <option key={game.gameId} value={game.gameId}>
                                    {game.gameName}
                                </option>
                            ))}
                        </select>
                    </div>

                    {/* Error Message */}
                    {error && (
                        <div className="mb-4 p-3 bg-red-100 border border-red-400 text-red-700 rounded">
                            {error}
                        </div>
                    )}

                    {/* Sessions List */}
                    <div className="max-h-96 overflow-y-auto">
                        {isLoading ? (
                            <div className="text-center py-8 text-gray-500">Loading sessions...</div>
                        ) : sessions.length === 0 ? (
                            <div className="text-center py-8 text-gray-500">
                                No sessions available. Please adjust your filters or create one.
                            </div>
                        ) : (
                            <div className="space-y-3">
                                {sessions.map((session) => (
                                    <div
                                        key={session.sessionId}
                                        className="border border-gray-200 rounded-lg p-4 hover:bg-gray-50 transition-colors"
                                    >
                                        <div className="flex justify-between items-start">
                                            <div className="flex-1">
                                                <h3 className="text-lg font-semibold text-gray-900">
                                                    {session.sessionName}
                                                </h3>
                                                <p className="text-sm text-gray-600 mt-1">
                                                    {session.gameName}
                                                    <span className="mx-2">•</span>
                                                    Host: {session.hostUsername}
                                                    <span className="mx-2">•</span>
                                                    <span
                                                        className={
                                                            session.currentPlayerCount >= session.maxPlayers * 0.75
                                                                ? "text-yellow-600 font-medium"
                                                                : "text-gray-600"
                                                        }
                                                    >
                                                        {session.currentPlayerCount}/{session.maxPlayers} Players
                                                    </span>
                                                </p>
                                            </div>
                                            {isUserInSession(session) ? (
                                                <button
                                                    onClick={() => handleViewSession(session.sessionId)}
                                                    className="ml-4 px-6 py-2 rounded-md font-medium bg-indigo-600 text-white hover:bg-indigo-700 transition-colors"
                                                >
                                                    View
                                                </button>
                                            ) : (
                                                <button
                                                    onClick={() => handleJoinSession(session.sessionId)}
                                                    disabled={session.currentPlayerCount >= session.maxPlayers}
                                                    className={`ml-4 px-6 py-2 rounded-md font-medium transition-colors ${session.currentPlayerCount >= session.maxPlayers
                                                        ? "bg-gray-300 text-gray-500 cursor-not-allowed"
                                                        : "bg-blue-600 text-white hover:bg-blue-700"
                                                        }`}
                                                >
                                                    {session.currentPlayerCount >= session.maxPlayers ? "Full" : "Join"}
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                ))}
                            </div>
                        )}
                    </div>

                    {/* Action Buttons */}
                    <div className="mt-6 flex justify-between">
                        <button
                            onClick={onClose}
                            className="px-4 py-2 text-gray-700 hover:text-gray-900 font-medium"
                        >
                            Close
                        </button>
                        <button
                            onClick={() => setShowCreateSession(true)}
                            className="px-6 py-2 bg-green-600 text-white rounded-md font-medium hover:bg-green-700 transition-colors"
                        >
                            Create Session
                        </button>
                    </div>

                    {/* Create Session Modal/Form */}
                    {showCreateSession && (
                        <div className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4">
                            <div className="bg-white rounded-lg p-6 max-w-md w-full shadow-2xl">
                                <h3 className="text-xl font-bold mb-4">Create Game Session</h3>

                                <form onSubmit={handleCreateSession}>
                                    {/* Error Message */}
                                    {createError && (
                                        <div className="mb-4 p-3 bg-red-100 border border-red-400 text-red-700 rounded">
                                            {createError}
                                        </div>
                                    )}

                                    {/* Select Board Game */}
                                    <div className="mb-4">
                                        <label htmlFor="gameId" className="block text-sm font-medium text-gray-700 mb-2">
                                            Select Board Game *
                                        </label>
                                        <select
                                            id="gameId"
                                            value={createSessionData.gameId}
                                            onChange={(e) => setCreateSessionData({ ...createSessionData, gameId: e.target.value })}
                                            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-green-500"
                                            required
                                        >
                                            <option value="">-- Choose a game --</option>
                                            {games.map((game) => (
                                                <option key={game.gameId} value={game.gameId}>
                                                    {game.gameName}
                                                </option>
                                            ))}
                                        </select>
                                    </div>

                                    {/* Session Name */}
                                    <div className="mb-4">
                                        <label htmlFor="sessionName" className="block text-sm font-medium text-gray-700 mb-2">
                                            Session Name *
                                        </label>
                                        <input
                                            type="text"
                                            id="sessionName"
                                            value={createSessionData.sessionName}
                                            onChange={(e) => setCreateSessionData({ ...createSessionData, sessionName: e.target.value })}
                                            placeholder="e.g., Friday Night Game"
                                            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-green-500"
                                            required
                                        />
                                    </div>

                                    {/* Min/Max Players */}
                                    <div className="grid grid-cols-2 gap-4 mb-6">
                                        <div>
                                            <label htmlFor="minPlayers" className="block text-sm font-medium text-gray-700 mb-2">
                                                Min Players *
                                            </label>
                                            <input
                                                type="number"
                                                id="minPlayers"
                                                min="1"
                                                max="10"
                                                value={createSessionData.minPlayers}
                                                onChange={(e) => setCreateSessionData({ ...createSessionData, minPlayers: parseInt(e.target.value) || 1 })}
                                                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-green-500"
                                                required
                                            />
                                        </div>
                                        <div>
                                            <label htmlFor="maxPlayers" className="block text-sm font-medium text-gray-700 mb-2">
                                                Max Players *
                                            </label>
                                            <input
                                                type="number"
                                                id="maxPlayers"
                                                min="1"
                                                max="10"
                                                value={createSessionData.maxPlayers}
                                                onChange={(e) => setCreateSessionData({ ...createSessionData, maxPlayers: parseInt(e.target.value) || 1 })}
                                                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-green-500"
                                                required
                                            />
                                        </div>
                                    </div>

                                    {/* Action Buttons */}
                                    <div className="flex justify-end space-x-3">
                                        <button
                                            type="button"
                                            onClick={() => {
                                                setShowCreateSession(false);
                                                setCreateError("");
                                                setCreateSessionData({ gameId: "", sessionName: "", minPlayers: 2, maxPlayers: 4 });
                                            }}
                                            className="px-4 py-2 text-gray-700 hover:text-gray-900 font-medium"
                                            disabled={isCreating}
                                        >
                                            Cancel
                                        </button>
                                        <button
                                            type="submit"
                                            disabled={isCreating}
                                            className={`px-6 py-2 rounded-md font-medium transition-colors ${isCreating
                                                ? "bg-gray-400 text-gray-200 cursor-not-allowed"
                                                : "bg-green-600 text-white hover:bg-green-700"
                                                }`}
                                        >
                                            {isCreating ? "Creating..." : "Create Session"}
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    )}
                </Dialog.Panel>
            </div>
        </Dialog>
    );
}


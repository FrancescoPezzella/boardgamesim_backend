import { useParams } from "react-router-dom";
import Navigation from "../components/Navigation";
import Footer from "../components/Footer";

const LobbyPage = () => {
    const { sessionId } = useParams<{ sessionId: string }>();

    return (
        <div className="min-h-screen flex flex-col">
            <Navigation />

            <main className="flex-1 bg-gradient-to-br from-slate-100 to-indigo-100 py-12">
                <div className="max-w-6xl mx-auto px-6">
                    <div className="bg-white rounded-lg shadow-xl p-8">
                        <h1 className="text-3xl font-bold text-gray-800 mb-4">
                            Game Lobby
                        </h1>
                        <p className="text-gray-600 mb-6">
                            Session ID: {sessionId}
                        </p>

                        <div className="bg-blue-50 border border-blue-200 rounded-lg p-6">
                            <h2 className="text-xl font-semibold text-blue-800 mb-2">
                                🚧 Under Construction
                            </h2>
                            <p className="text-blue-700">
                                The lobby page is being built. Here you will be able to:
                            </p>
                            <ul className="mt-3 space-y-2 text-blue-700">
                                <li>• See all players in the session</li>
                                <li>• View player turn orders (if host has set them)</li>
                                <li>• Host: Set player orders and start the game</li>
                                <li>• Leave the session</li>
                                <li>• See session details (game name, player limits, etc.)</li>
                            </ul>
                        </div>
                    </div>
                </div>
            </main>

            <Footer />
        </div>
    );
};

export default LobbyPage;




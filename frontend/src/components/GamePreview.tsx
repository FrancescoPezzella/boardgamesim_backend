import Button from "./Button";

const GamePreview = () => {
  return (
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
          <Button>Try Building This</Button>
        </div>
      </div>
    </div>
  );
};

export default GamePreview;


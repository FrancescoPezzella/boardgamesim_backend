interface ButtonProps {
  children: React.ReactNode;
  className?: string;
  design?: "blackBtn" | "whiteBtn" | "navBtn";
  onClick?: () => void;
  type?: "button" | "submit" | "reset";
  disabled?: boolean;
}

const Button = ({
  children,
  className = "",
  design = "blackBtn",
  onClick,
  type = "button",
  disabled = false,
}: ButtonProps) => {
  const designs: Record<string, string> = {
    blackBtn:
      "px-8 py-4 border-2 border-black text-black rounded-xl font-semibold text-lg hover:bg-gray-100 transition-all transform hover:scale-105 flex items-center justify-center space-x-2 mx-auto",
    whiteBtn:
      "px-8 py-4 border-2 border-white text-white rounded-xl font-semibold text-lg hover:bg-indigo-700 transition-all transform hover:scale-105 flex items-center justify-center space-x-2",
    navBtn:
      "px-8 py-2 text-black bg-indigo-500 rounded-lg font-semibold hover:bg-indigo-300 transition-colors transform hover:scale-105",
  };

  const baseClass = designs[design] || designs["blackBtn"];

  return (
    <button
      className={`${baseClass} ${className} ${
        disabled ? "opacity-50 cursor-not-allowed" : ""
      }`}
      onClick={onClick}
      type={type}
      disabled={disabled}
    >
      {children}
    </button>
  );
};

export default Button;

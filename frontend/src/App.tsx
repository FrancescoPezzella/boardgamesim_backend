import Navigation from "./components/Navigation";
import Hero from "./components/Hero";
import HowItWorks from "./components/HowItWorks";
import GamePreview from "./components/GamePreview";
import Footer from "./components/Footer";
import { AuthProvider } from "./contexts/AuthContext";

const LandingPage = () => {
  return (
    <AuthProvider>
      <div>
        <Navigation />
        <Hero />
        <HowItWorks />
        <GamePreview />
        <Footer />
      </div>
    </AuthProvider>
  );
};

export default LandingPage;

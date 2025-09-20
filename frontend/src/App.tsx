import Navigation from "./components/Navigation";
import Hero from "./components/Hero";
import HowItWorks from "./components/HowItWorks";
import GamePreview from "./components/GamePreview";
import Footer from "./components/Footer";

const LandingPage = () => {
  return (
    <div>
      <Navigation />
      <Hero />
      <HowItWorks />
      <GamePreview />
      <Footer />
    </div>
  );
};

export default LandingPage;

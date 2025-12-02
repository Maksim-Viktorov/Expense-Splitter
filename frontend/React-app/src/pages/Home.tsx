import '../styles/Home.css';
import liveGraphicBefore from '../assets/live graphic before.png';
import liveGraphicAfter from '../assets/live graphic after.png';
import { useNavigate } from 'react-router-dom';
import { useUser, SignUp } from '@clerk/clerk-react';
import { useState, useEffect } from 'react';
import { API_BASE } from '../config';

function Home() {
  const navigate = useNavigate();
  const { isSignedIn, user} = useUser();
  const [showSignUp, setShowSignUp] = useState(false);
  
  // Create user in database after Clerk sign-in
  useEffect(() => {
    if (isSignedIn && user?.id) {
      const createUserInDB = async () => {
        try {
          await fetch(`${API_BASE}/api/bill-split/users`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: user.id }),
          });
        } catch (error) {
          console.error('Failed to create user in database:', error);
        }
      };
      
      createUserInDB();
    }
  }, [isSignedIn, user?.id]);
  
  const scrollToSection = (sectionId: string) => {
    document.getElementById(sectionId)?.scrollIntoView({ behavior: 'smooth' });
  };
  
  const handleGetStarted = () => {
    if (isSignedIn) {
      navigate('/dashboard');
    } else {
      setShowSignUp(true);
    }
  };

  return (
    <>
      <header className="home-header">
        <nav className="home-nav">
          <a href="#about" onClick={(e) => { e.preventDefault(); scrollToSection('about'); }}>About Us</a>
          <a href="#contact" onClick={(e) => { e.preventDefault(); scrollToSection('contact'); }}>Contact Us</a>
        </nav>
      </header>
      
      <div className="home-container">
        <div className="home-content">
          <h1 className="main-heading">
            Split<br />Share
          </h1>
          <p className="subtitle">
            Everyone pays their share
          </p>
          <button className="get-started-btn" onClick={handleGetStarted}>
            Get Started
          </button>
        </div>
        <div className="graphics-container">
          <img src={liveGraphicBefore} alt="App preview" className="graphic-before" />
          <img src={liveGraphicAfter} alt="App preview after" className="graphic-after" />
        </div>
      </div>

      <section id="about" className="about-section">
        <div className="section-content">
          <h2>About Us</h2>
          <p>Split Share makes traveling with friends easier by helping you manage group expenses efficiently. Upload receipts, split costs fairly, and settle up at the end of your trip.</p>
        </div>
      </section>

      <section id="contact" className="contact-section">
        <div className="section-content">
          <h2>Contact Us</h2>
          <p>Have questions? Get in touch with our team.</p>
          <p>Email: support@splitshare.com</p>
        </div>
      </section>
      
      {showSignUp && (
        <div className="auth-modal">
          <div className="auth-modal-content">
            <button className="close-modal" onClick={() => setShowSignUp(false)}>×</button>
            <SignUp 
              afterSignUpUrl="/dashboard"
              redirectUrl="/dashboard"
            />
          </div>
        </div>
      )}
    </>
  );
}

export default Home;

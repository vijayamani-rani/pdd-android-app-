import React, { useState, useEffect, useRef } from "react";
import { 
  onAuthStateChanged,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  updateProfile,
  signOut
} from "firebase/auth";
import type { User } from "firebase/auth";
import { doc, setDoc, serverTimestamp } from "firebase/firestore";
import { 
  auth, 
  db,
  defaultProfileDetails, 
  saveProfileDetails, 
  fetchProfileDetails, 
  saveLibraryState, 
  fetchLibraryState, 
  addHistoryEntry, 
  fetchHistory 
} from "./data/firebase";
import type { 
  UserProfileDetails, 
  TranslationHistoryEntry, 
  LibraryState 
} from "./data/firebase";
import { 
  signsList, 
  SignCategoryLabels, 
  DifficultyLabels 
} from "./data/signs";
import type { SignEntry } from "./data/signs";
import { FilesetResolver, GestureRecognizer } from "@mediapipe/tasks-vision";
import { 
  Mic, 
  Bookmark, 
  History, 
  User as UserIcon, 
  Home as HomeIcon, 
  Search, 
  Smartphone,
  LogOut
} from "lucide-react";

// Types
type Tab = "home" | "sign_ai" | "saved" | "history" | "profile";
type SignAiMode = "sign_to_speech" | "speech_to_sign";
type HologramPhase = 
  | "WELCOME" 
  | "CAMERA_READY" 
  | "WAITING" 
  | "HAND_DETECTED" 
  | "RECOGNIZING" 
  | "SUCCESS" 
  | "SPEAKING" 
  | "ERROR" 
  | "READY";

const scriptLines: Record<HologramPhase, { text: string; voice: string }> = {
  WELCOME: { text: "Hello! I am your Sign AI assistant.", voice: "Hello! I am your Sign AI assistant." },
  CAMERA_READY: { text: "Visual sensors online. Camera active.", voice: "Visual sensors online. Camera active." },
  WAITING: { text: "Awaiting visual sign or text...", voice: "" },
  HAND_DETECTED: { text: "Hand gesture detected.", voice: "Hand gesture detected." },
  RECOGNIZING: { text: "Analyzing hand landmarks...", voice: "Analyzing hand landmarks." },
  SUCCESS: { text: "Sign language gesture identified!", voice: "Sign language gesture identified!" },
  SPEAKING: { text: "", voice: "" },
  ERROR: { text: "Could not identify sign.", voice: "Could not identify sign." },
  READY: { text: "Ready for next input.", voice: "Ready for next input." }
};

export default function App() {
  const [showSplash, setShowSplash] = useState(true);
  const [user, setUser] = useState<User | null>(null);
  const [profileDetails, setProfileDetails] = useState<UserProfileDetails>(defaultProfileDetails);
  const [libraryState, setLibraryState] = useState<LibraryState>({ favorites: [], recent: [], usage: {} });
  const [currentTab, setCurrentTab] = useState<Tab>("home");
  
  // Load initial app delay
  useEffect(() => {
    const timer = setTimeout(() => setShowSplash(false), 1200);
    return () => clearTimeout(timer);
  }, []);

  // Listen to Auth State
  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, async (currentUser) => {
      setUser(currentUser);
      if (currentUser) {
        // Load Firestore Profile and Library sync states
        const details = await fetchProfileDetails(currentUser.uid);
        setProfileDetails(details);
        const lib = await fetchLibraryState(currentUser.uid);
        setLibraryState(lib);
      } else {
        setProfileDetails(defaultProfileDetails);
        setLibraryState({ favorites: [], recent: [], usage: {} });
      }
    });
    return () => unsubscribe();
  }, []);

  const handleLogout = async () => {
    await signOut(auth);
    setCurrentTab("home");
  };

  const handleToggleFavorite = async (signId: string) => {
    if (!user) return;
    const favorites = [...libraryState.favorites];
    const index = favorites.indexOf(signId);
    const added = index === -1;
    if (added) {
      favorites.push(signId);
    } else {
      favorites.splice(index, 1);
    }
    
    // Manage recents
    const recent = [...libraryState.recent].filter(id => id !== signId);
    if (added) {
      recent.unshift(signId);
    }
    const truncatedRecent = recent.slice(0, 30);

    const updated = {
      ...libraryState,
      favorites,
      recent: truncatedRecent
    };
    setLibraryState(updated);
    await saveLibraryState(user.uid, updated);
  };

  const handleRecordUse = async (signId: string) => {
    if (!user) return;
    const recent = [signId, ...libraryState.recent.filter(id => id !== signId)].slice(0, 30);
    const usage = { ...libraryState.usage };
    usage[signId] = (usage[signId] || 0) + 1;

    const updated = {
      ...libraryState,
      recent,
      usage
    };
    setLibraryState(updated);
    await saveLibraryState(user.uid, updated);
  };

  if (showSplash) {
    return <SignSpeakSplash />;
  }

  if (!user) {
    return <LoginScreen onSignInSuccess={() => {}} />;
  }

  return (
    <div className="app-container">
      {currentTab === "home" && (
        <HomeScreen 
          user={user} 
          onTabSelect={(tab) => setCurrentTab(tab)} 
        />
      )}
      
      {currentTab === "sign_ai" && (
        <SignAiScreen 
          user={user}
          onRecordUse={handleRecordUse}
          onProfileSelect={() => setCurrentTab("profile")}
        />
      )}

      {currentTab === "saved" && (
        <SavedSignsScreen 
          libraryState={libraryState}
          onToggleFavorite={handleToggleFavorite}
          onBrowseLibrary={() => setCurrentTab("home")}
        />
      )}

      {currentTab === "history" && (
        <HistoryScreen 
          user={user}
        />
      )}

      {currentTab === "profile" && (
        <ProfileScreen 
          user={user}
          profileDetails={profileDetails}
          setProfileDetails={setProfileDetails}
          onLogout={handleLogout}
        />
      )}

      <BottomNavigation activeTab={currentTab} onSelectTab={setCurrentTab} />
    </div>
  );
}

// ----------------------------------------------------
// Sub-components
// ----------------------------------------------------

// 1. Splash Screen
function SignSpeakSplash() {
  return (
    <div style={{
      display: "flex",
      flexDirection: "column",
      alignItems: "center",
      justifyContent: "center",
      width: "100%",
      height: "100vh",
      background: "radial-gradient(circle at center, #1b1236 0%, #080710 100%)",
      gap: "24px"
    }}>
      <div style={{
        position: "relative",
        width: "112px",
        height: "112px",
        borderRadius: "50%",
        background: "linear-gradient(135deg, #FF7A31, #FFA071)",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        boxShadow: "0 0 40px rgba(255, 122, 49, 0.4)"
      }} className="animate-breath">
        <span style={{ fontSize: "52px", color: "#FFF8ED", fontWeight: 800 }}>S</span>
      </div>
      <h1 style={{ margin: 0, fontSize: "32px", fontWeight: 800, color: "#FFF8ED", letterSpacing: "1px" }}>
        SignSpeak AI
      </h1>
      <p style={{ margin: 0, fontSize: "14px", color: "rgba(255, 248, 237, 0.5)", letterSpacing: "2px", textTransform: "uppercase" }}>
        Indian Sign Language Assistant
      </p>
    </div>
  );
}

// 2. Authentication Screen
function LoginScreen({ onSignInSuccess }: { onSignInSuccess: () => void }) {
  const [isRegister, setIsRegister] = useState(false);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [name, setName] = useState("");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);
    setLoading(true);

    try {
      if (isRegister) {
        if (name.trim().length < 2) {
          throw new Error("Please enter your name.");
        }
        if (password.length < 8) {
          throw new Error("Use at least 8 characters for your password.");
        }
        const userCred = await createUserWithEmailAndPassword(auth, email.trim().toLowerCase(), password);
        await updateProfile(userCred.user, { displayName: name.trim() });
        
        // Initialize user document in firestore matching native logic
        await setDoc(doc(db, "users", userCred.user.uid), {
          name: name.trim(),
          displayName: name.trim(),
          email: email.trim().toLowerCase(),
          username: "",
          phone: "",
          location: "",
          photoURL: "",
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
      } else {
        await signInWithEmailAndPassword(auth, email.trim().toLowerCase(), password);
      }
      onSignInSuccess();
    } catch (err: any) {
      setErrorMessage(err.message || "Authentication failed. Try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-container" style={{ justifyContent: "center", padding: "30px" }}>
      <div style={{ display: "flex", flexDirection: "column", alignItems: "center", marginBottom: "40px" }}>
        <div style={{
          width: "72px",
          height: "72px",
          borderRadius: "50%",
          background: "linear-gradient(135deg, #FF7A31, #FFA071)",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          boxShadow: "0 8px 24px rgba(255, 122, 49, 0.3)",
          marginBottom: "16px"
        }}>
          <span style={{ fontSize: "36px", color: "#FFF8ED", fontWeight: 800 }}>S</span>
        </div>
        <h2 style={{ margin: 0, fontSize: "28px", color: "var(--color-cream)", fontWeight: 800 }}>
          {isRegister ? "Create Account" : "Welcome Back"}
        </h2>
        <p style={{ margin: "6px 0 0", fontSize: "14px", color: "rgba(255, 248, 237, 0.58)" }}>
          {isRegister ? "Join SignSpeak AI and learn ISL" : "Sign in to sync your translations"}
        </p>
      </div>

      <div className="tabs-switcher">
        <button 
          className={`tab-btn ${!isRegister ? "active" : ""}`} 
          onClick={() => { setIsRegister(false); setErrorMessage(null); }}
        >
          Sign In
        </button>
        <button 
          className={`tab-btn ${isRegister ? "active" : ""}`} 
          onClick={() => { setIsRegister(true); setErrorMessage(null); }}
        >
          Register
        </button>
      </div>

      {errorMessage && (
        <div style={{
          backgroundColor: "rgba(214, 79, 98, 0.15)",
          border: "1px solid rgba(214, 79, 98, 0.3)",
          color: "#E25869",
          borderRadius: "14px",
          padding: "12px 16px",
          fontSize: "13px",
          marginBottom: "20px",
          textAlign: "center"
        }}>
          {errorMessage}
        </div>
      )}

      <form onSubmit={handleSubmit} style={{ display: "flex", flexDirection: "column" }}>
        {isRegister && (
          <div className="form-group">
            <label className="form-label">Full Name</label>
            <input 
              type="text" 
              className="form-input" 
              placeholder="e.g. Robbie" 
              value={name} 
              onChange={e => setName(e.target.value)} 
              required 
            />
          </div>
        )}

        <div className="form-group">
          <label className="form-label">Email Address</label>
          <input 
            type="email" 
            className="form-input" 
            placeholder="robbie@example.com" 
            value={email} 
            onChange={e => setEmail(e.target.value)} 
            required 
          />
        </div>

        <div className="form-group" style={{ marginBottom: "28px" }}>
          <label className="form-label">Password</label>
          <input 
            type="password" 
            className="form-input" 
            placeholder="••••••••" 
            value={password} 
            onChange={e => setPassword(e.target.value)} 
            required 
          />
        </div>

        <button type="submit" className="btn-primary" disabled={loading}>
          {loading ? "Authenticating..." : isRegister ? "Create Account" : "Sign In"}
        </button>
      </form>
    </div>
  );
}

// 3. Home Screen
interface HomeScreenProps {
  user: User;
  onTabSelect: (tab: Tab) => void;
}

function HomeScreen({ user, onTabSelect }: HomeScreenProps) {
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedCategory, setSelectedCategory] = useState<string>("All");
  const [selectedDifficulty, setSelectedDifficulty] = useState<string>("All");
  const [selectedSign, setSelectedSign] = useState<SignEntry | null>(null);

  const displayName = user.displayName || user.email?.split("@")[0] || "SignSpeak User";

  // Categories list matching SignCategoryLabels
  const categories = ["All", ...Object.values(SignCategoryLabels)];
  const difficulties = ["All", ...Object.values(DifficultyLabels)];

  // Filtered signs library
  const filteredSigns = signsList.filter(sign => {
    const matchesSearch = sign.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      sign.keywords.some(kw => kw.toLowerCase().includes(searchQuery.toLowerCase()));
    
    const matchesCat = selectedCategory === "All" || SignCategoryLabels[sign.category] === selectedCategory;
    const matchesDiff = selectedDifficulty === "All" || DifficultyLabels[sign.difficulty] === selectedDifficulty;

    return matchesSearch && matchesCat && matchesDiff;
  });

  return (
    <div style={{ display: "flex", flexDirection: "column", height: "100vh" }}>
      <div className="header">
        <div className="user-profile-badge" onClick={() => onTabSelect("profile")}>
          <div className="avatar">
            {displayName.substring(0, 2).toUpperCase()}
            <div className="avatar-online"></div>
          </div>
          <div className="greeting-text">
            <span>Welcome back</span>
            <h4>{displayName}</h4>
          </div>
        </div>
        <div style={{ display: "flex", gap: "8px" }}>
          <button 
            className="btn-outline-glass" 
            style={{ width: "38px", height: "38px", borderRadius: "50%", padding: 0 }}
            onClick={() => onTabSelect("sign_ai")}
            title="Assistant Mode"
          >
            <Smartphone size={16} />
          </button>
        </div>
      </div>

      <div className="main-scrollable">
        {/* Banner Card */}
        <div className="card-glass" style={{ marginBottom: "26px", border: "1px solid rgba(85, 221, 211, 0.3)" }}>
          <h3 style={{ margin: 0, fontSize: "18px", color: "var(--color-cream)", fontWeight: 700 }}>
            Visual Sign Language AI
          </h3>
          <p style={{ margin: "6px 0 16px", fontSize: "12px", color: "rgba(255, 248, 237, 0.6)", lineHeight: "17px" }}>
            Replicate camera translations, speak or type word inputs to see gestures instantly, synced to your cloud profile.
          </p>
          <button className="btn-coral" style={{ height: "46px", borderRadius: "14px" }} onClick={() => onTabSelect("sign_ai")}>
            Launch Assistant
          </button>
        </div>

        {/* Library Section */}
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "baseline", marginBottom: "14px" }}>
          <h3 style={{ margin: 0, fontSize: "20px", fontWeight: 700, color: "var(--color-cream)" }}>
            ISL Sign Library
          </h3>
          <span style={{ fontSize: "11px", color: "rgba(255, 248, 237, 0.4)" }}>
            {filteredSigns.length} items
          </span>
        </div>

        {/* Search */}
        <div style={{ position: "relative", marginBottom: "14px" }}>
          <input 
            type="text" 
            className="form-input" 
            style={{ width: "100%", paddingLeft: "44px" }} 
            placeholder="Search words (e.g. water, hello)..." 
            value={searchQuery}
            onChange={e => setSearchQuery(e.target.value)}
          />
          <Search size={18} style={{ position: "absolute", left: "16px", top: "17px", color: "var(--color-accent-teal)" }} />
        </div>

        {/* Categories Chips scrolling */}
        <div style={{ display: "flex", gap: "8px", overflowX: "auto", paddingBottom: "10px", marginBottom: "10px", width: "100%" }}>
          {categories.map(cat => (
            <button 
              key={cat}
              onClick={() => setSelectedCategory(cat)}
              style={{
                flexShrink: 0,
                backgroundColor: selectedCategory === cat ? "var(--color-accent-teal)" : "rgba(255,255,255,0.06)",
                border: selectedCategory === cat ? "1px solid rgba(255,255,255,0.3)" : "1px solid rgba(255,255,255,0.12)",
                color: selectedCategory === cat ? "var(--color-ink)" : "var(--color-cream)",
                padding: "8px 14px",
                borderRadius: "50px",
                fontSize: "11px",
                fontWeight: selectedCategory === cat ? 700 : 500,
                cursor: "pointer"
              }}
            >
              {cat}
            </button>
          ))}
        </div>

        {/* Difficulties Chips scrolling */}
        <div style={{ display: "flex", gap: "8px", overflowX: "auto", paddingBottom: "10px", marginBottom: "18px", width: "100%" }}>
          {difficulties.map(diff => (
            <button 
              key={diff}
              onClick={() => setSelectedDifficulty(diff)}
              style={{
                flexShrink: 0,
                backgroundColor: selectedDifficulty === diff ? "var(--color-coral)" : "rgba(255,255,255,0.06)",
                border: selectedDifficulty === diff ? "1px solid rgba(255,255,255,0.3)" : "1px solid rgba(255,255,255,0.12)",
                color: selectedDifficulty === diff ? "var(--color-ink)" : "var(--color-cream)",
                padding: "6px 12px",
                borderRadius: "50px",
                fontSize: "10px",
                fontWeight: selectedDifficulty === diff ? 700 : 500,
                cursor: "pointer"
              }}
            >
              {diff}
            </button>
          ))}
        </div>

        {/* Signs Grid */}
        <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "12px" }}>
          {filteredSigns.slice(0, 40).map(sign => (
            <div 
              key={sign.signId} 
              className="card-glass" 
              style={{ 
                padding: "12px", 
                display: "flex", 
                flexDirection: "column", 
                cursor: "pointer",
                border: "1px solid rgba(255,255,255,0.08)"
              }}
              onClick={() => setSelectedSign(sign)}
            >
              {sign.imageUrl ? (
                <img 
                  src={sign.imageUrl} 
                  alt={sign.name} 
                  style={{ width: "100%", aspectRatio: "1.5", objectFit: "cover", borderRadius: "14px", marginBottom: "8px" }} 
                />
              ) : (
                <div style={{ 
                  width: "100%", 
                  aspectRatio: "1.5", 
                  background: "radial-gradient(circle, #243a47 0%, #080a0e 100%)", 
                  borderRadius: "14px", 
                  marginBottom: "8px",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  fontSize: "11px",
                  fontWeight: 700,
                  color: "var(--color-accent-teal)"
                }}>
                  ISL
                </div>
              )}
              <h4 style={{ margin: 0, fontSize: "14px", fontWeight: 700, color: "var(--color-cream)" }}>
                {sign.name}
              </h4>
              <span style={{ fontSize: "9px", color: "var(--color-coral)", fontWeight: 700, marginTop: "4px" }}>
                {SignCategoryLabels[sign.category].toUpperCase()}
              </span>
            </div>
          ))}
        </div>
      </div>

      {/* Sign Details Modal */}
      {selectedSign && (
        <div className="modal-overlay" onClick={() => setSelectedSign(null)}>
          <div className="modal-card" onClick={e => e.stopPropagation()} style={{ maxWidth: "420px" }}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px" }}>
              <span style={{ fontSize: "10px", fontWeight: 800, color: "var(--color-accent-teal)", letterSpacing: "1.5px" }}>
                SIGN PREVIEW
              </span>
              <button 
                onClick={() => setSelectedSign(null)}
                style={{ background: "none", border: "none", color: "var(--color-cream)", fontWeight: 700, cursor: "pointer" }}
              >
                Close ×
              </button>
            </div>
            
            {selectedSign.imageUrl ? (
              <img 
                src={selectedSign.imageUrl} 
                alt={selectedSign.name} 
                style={{ width: "100%", aspectRatio: "16/9", objectFit: "cover", borderRadius: "18px", border: "1px solid rgba(85, 221, 211, 0.3)" }} 
              />
            ) : (
              <div style={{ 
                width: "100%", 
                aspectRatio: "16/9", 
                background: "radial-gradient(circle, #243a47 0%, #080a0e 100%)", 
                borderRadius: "18px", 
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                fontSize: "24px",
                fontWeight: 700,
                color: "var(--color-accent-teal)",
                border: "1px solid rgba(85, 221, 211, 0.3)"
              }}>
                ISL • {selectedSign.name}
              </div>
            )}

            <h3 style={{ margin: "16px 0 8px", fontSize: "24px", fontWeight: 800 }}>
              {selectedSign.name}
            </h3>
            
            <p style={{ margin: "0 0 12px", fontSize: "14px", color: "rgba(255, 248, 237, 0.72)", lineHeight: "20px" }}>
              {selectedSign.meaning}
            </p>

            <div style={{ display: "flex", gap: "8px", marginBottom: "16px" }}>
              <span style={{ fontSize: "9px", padding: "4px 8px", background: "rgba(85, 221, 211, 0.15)", borderRadius: "4px", color: "var(--color-accent-teal)", fontWeight: 700 }}>
                {SignCategoryLabels[selectedSign.category].toUpperCase()}
              </span>
              <span style={{ fontSize: "9px", padding: "4px 8px", background: "rgba(255, 154, 85, 0.15)", borderRadius: "4px", color: "var(--color-accent-orange)", fontWeight: 700 }}>
                {DifficultyLabels[selectedSign.difficulty].toUpperCase()}
              </span>
            </div>

            {selectedSign.exampleSentences && selectedSign.exampleSentences.length > 0 && (
              <div style={{ margin: "0 0 20px" }}>
                <h5 style={{ margin: "0 0 6px", fontSize: "11px", color: "var(--color-coral)", fontWeight: 700 }}>EXAMPLE SENTENCE</h5>
                <p style={{ margin: 0, fontSize: "13px", fontStyle: "italic", color: "rgba(255, 248, 237, 0.6)" }}>
                  "{selectedSign.exampleSentences[0]}"
                </p>
              </div>
            )}
            
            <button className="btn-primary" onClick={() => setSelectedSign(null)}>
              OK
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

// 4. Sign AI screen (The interactive core)
interface SignAiScreenProps {
  user: User;
  onRecordUse: (id: string) => void;
  onProfileSelect: () => void;
}

function SignAiScreen({ user, onRecordUse, onProfileSelect }: SignAiScreenProps) {
  const [mode, setMode] = useState<SignAiMode>("speech_to_sign");
  const [phase, setPhase] = useState<HologramPhase>("WELCOME");
  const [translationText, setTranslationText] = useState("");
  const [matchedSign, setMatchedSign] = useState<SignEntry | null>(null);

  // Live recognition states
  const [cameraActive, setCameraActive] = useState(true);
  const [handVisible, setHandVisible] = useState(false);
  const [detectedGesture, setDetectedGesture] = useState<string | null>(null);
  const [detectedConfidence, setDetectedConfidence] = useState(0);
  const [cameraError, setCameraError] = useState<string | null>(null);

  // Dialog / input switcher
  const [showInputModal, setShowInputModal] = useState(false);
  const [textInput, setTextInput] = useState("");

  const videoRef = useRef<HTMLVideoElement | null>(null);
  const recognizerRef = useRef<GestureRecognizer | null>(null);
  const requestRef = useRef<number | null>(null);
  const isSpeakingRef = useRef<boolean>(false);

  // Speech Recognition setup (Voice search)
  const [isRecordingVoice, setIsRecordingVoice] = useState(false);

  // Initialize Speech Synthesis Utterance
  const speakVoice = (text: string) => {
    if ("speechSynthesis" in window) {
      window.speechSynthesis.cancel();
      const utterance = new SpeechSynthesisUtterance(text);
      isSpeakingRef.current = true;
      utterance.onend = () => {
        isSpeakingRef.current = false;
      };
      window.speechSynthesis.speak(utterance);
    }
  };

  const handleTranslationInput = async (inputStr: string) => {
    const cleanInput = inputStr.trim().toLowerCase();
    if (!cleanInput) return;

    // Search seed signs list
    const matched = signsList.find(
      s => s.name.toLowerCase() === cleanInput || 
      s.keywords.includes(cleanInput)
    );

    if (matched) {
      setMatchedSign(matched);
      const detailSentence = `This is the sign for ${matched.name}. ${matched.meaning}`;
      setTranslationText(`${matched.name}: ${matched.meaning}`);

      // Record to Firestore and Library stats
      await addHistoryEntry(user.uid, matched.signId, matched.name, 1.0);
      await onRecordUse(matched.signId);

      setPhase("SPEAKING");
      speakVoice(detailSentence);
    } else {
      setMatchedSign(null);
      const errorMsg = `Sorry, I couldn't find the sign language translation for “${inputStr}”.`;
      setTranslationText(errorMsg);
      setPhase("ERROR");
      speakVoice(errorMsg);
    }
  };

  // Launch Speech Recognition
  const startSpeechRecognition = () => {
    const SpeechRecognitionClass = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    if (!SpeechRecognitionClass) {
      alert("Speech recognition is not supported in this browser. Please use text translation.");
      return;
    }
    const recognition = new SpeechRecognitionClass();
    recognition.lang = "en-US";
    recognition.interimResults = false;
    recognition.maxAlternatives = 1;

    recognition.onstart = () => {
      setIsRecordingVoice(true);
    };

    recognition.onerror = () => {
      setIsRecordingVoice(false);
    };

    recognition.onend = () => {
      setIsRecordingVoice(false);
    };

    recognition.onresult = (event: any) => {
      const resultText = event.results[0][0].transcript;
      if (resultText) {
        handleTranslationInput(resultText);
      }
    };

    recognition.start();
  };

  // ----------------------------------------------------
  // Live Camera Hand Sign Recognition (Sign to Speech)
  // ----------------------------------------------------
  useEffect(() => {
    if (mode !== "sign_to_speech" || !cameraActive) {
      if (requestRef.current) cancelAnimationFrame(requestRef.current);
      if (videoRef.current && videoRef.current.srcObject) {
        const stream = videoRef.current.srcObject as MediaStream;
        stream.getTracks().forEach(track => track.stop());
      }
      setHandVisible(false);
      setDetectedGesture(null);
      return;
    }

    setPhase("CAMERA_READY");
    speakVoice("Visual sensors online. Camera active.");

    const initMediaPipe = async () => {
      try {
        const vision = await FilesetResolver.forVisionTasks(
          "https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.35/wasm"
        );
        recognizerRef.current = await GestureRecognizer.createFromOptions(vision, {
          baseOptions: {
            modelAssetPath: "/gesture_recognizer.task",
            delegate: "GPU"
          },
          runningMode: "VIDEO",
          numHands: 1,
          minHandDetectionConfidence: 0.55,
          minHandPresenceConfidence: 0.55,
          minTrackingConfidence: 0.55
        });

        // Set camera WAITING state
        setTimeout(() => {
          setPhase("WAITING");
        }, 1900);

        startCamera();
      } catch (err: any) {
        console.error("MediaPipe initialization error:", err);
        setCameraError("The on-device recognition model could not start.");
        setPhase("ERROR");
      }
    };

    const startCamera = async () => {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({
          video: { facingMode: "user", width: 640, height: 480 }
        });
        if (videoRef.current) {
          videoRef.current.srcObject = stream;
          videoRef.current.onloadedmetadata = () => {
            videoRef.current?.play();
            runInference();
          };
        }
      } catch (err) {
        setCameraError("Camera access denied or unavailable.");
        setPhase("ERROR");
      }
    };

    let lastVideoTime = -1;
    let stabilizerFrames = 0;
    let stabilizedGesture = "";
    let cooldownTimer = 0;

    const runInference = () => {
      if (!videoRef.current || !recognizerRef.current || mode !== "sign_to_speech" || !cameraActive) return;

      const video = videoRef.current;
      const recognizer = recognizerRef.current;
      const now = performance.now();

      if (video.currentTime !== lastVideoTime) {
        lastVideoTime = video.currentTime;
        const results = recognizer.recognizeForVideo(video, now);

        const hands = results.landmarks && results.landmarks.length > 0;
        setHandVisible(hands);

        if (hands && results.gestures && results.gestures.length > 0) {
          const gesture = results.gestures[0][0];
          const rawName = gesture.categoryName;
          const score = gesture.score;

          if (rawName !== "None" && rawName.trim() !== "" && score >= 0.50) {
            setDetectedGesture(rawName.replace(/_/g, " "));
            setDetectedConfidence(Math.round(score * 100));

            // Stable gesture check (requires 2 frames, matching native GestureStabilizer)
            if (rawName === stabilizedGesture) {
              stabilizerFrames++;
            } else {
              stabilizedGesture = rawName;
              stabilizerFrames = 1;
            }

            if (stabilizerFrames >= 2 && now - cooldownTimer >= 2000) {
              cooldownTimer = now;
              stabilizerFrames = 0;
              triggerRecognizedSign(rawName, score);
            }
          } else {
            setDetectedGesture(null);
            stabilizerFrames = 0;
          }
        } else {
          setDetectedGesture(null);
          stabilizerFrames = 0;
        }
      }

      requestRef.current = requestAnimationFrame(runInference);
    };

    const triggerRecognizedSign = async (gesture: string, score: number) => {
      // Map MediaPipe default gestures to sign names (matching StarterGestureVocabulary)
      let signName: string | null = null;
      switch (gesture) {
        case "Open_Palm": signName = "Hello"; break;
        case "Closed_Fist": signName = "Stop"; break;
        case "Thumb_Up": signName = "Yes"; break;
        case "Thumb_Down": signName = "No"; break;
        case "Pointing_Up": signName = "One"; break;
        case "Victory": signName = "Two"; break;
        case "ILoveYou": signName = "Love"; break;
      }

      if (!signName) return;

      setPhase("HAND_DETECTED");
      speakVoice("Hand gesture detected.");
      
      setTimeout(() => {
        setPhase("RECOGNIZING");
        speakVoice("Analyzing hand landmarks.");
      }, 1000);

      setTimeout(async () => {
        const signId = `ISL-${signName?.toUpperCase()}`;
        setPhase("SUCCESS");
        speakVoice("Sign language gesture identified!");

        // Record to Firestore History and Library
        await addHistoryEntry(user.uid, signId, signName || "", score);
        await onRecordUse(signId);

        setTimeout(() => {
          setPhase("SPEAKING");
          const spokenText = `Identified Sign: ${signName}. Gesture score matches ${Math.round(score * 100)} percent.`;
          speakVoice(spokenText);
        }, 1200);
      }, 2500);

      // Cooldown reset back to waiting
      setTimeout(() => {
        setPhase("WAITING");
      }, 6500);
    };

    initMediaPipe();

    return () => {
      if (requestRef.current) cancelAnimationFrame(requestRef.current);
      if (videoRef.current && videoRef.current.srcObject) {
        const stream = videoRef.current.srcObject as MediaStream;
        stream.getTracks().forEach(track => track.stop());
      }
    };
  }, [mode, cameraActive]);

  // Clean voice synth on unmount
  useEffect(() => {
    return () => {
      if ("speechSynthesis" in window) {
        window.speechSynthesis.cancel();
      }
    };
  }, []);

  const handleModeSwitch = (newMode: SignAiMode) => {
    setMode(newMode);
    setMatchedSign(null);
    setTranslationText("");
    setPhase("WELCOME");
    speakVoice(scriptLines.WELCOME.voice);
  };

  const displayName = user.displayName || user.email?.split("@")[0] || "SignSpeak User";

  return (
    <div style={{ display: "flex", flexDirection: "column", height: "100vh" }}>
      <div className="header">
        <div className="user-profile-badge" onClick={onProfileSelect}>
          <div className="avatar">
            {displayName.substring(0, 2).toUpperCase()}
            <div className="avatar-online"></div>
          </div>
          <div className="greeting-text">
            <span>Welcome back</span>
            <h4>{displayName}</h4>
          </div>
        </div>
        <div className="tabs-switcher" style={{ margin: 0, width: "170px" }}>
          <button 
            className={`tab-btn ${mode === "sign_to_speech" ? "active" : ""}`}
            style={{ padding: "4px 8px", fontSize: "10px" }}
            onClick={() => handleModeSwitch("sign_to_speech")}
          >
            Sign AI
          </button>
          <button 
            className={`tab-btn ${mode === "speech_to_sign" ? "active" : ""}`}
            style={{ padding: "4px 8px", fontSize: "10px" }}
            onClick={() => handleModeSwitch("speech_to_sign")}
          >
            Speech
          </button>
        </div>
      </div>

      <div className="main-scrollable" style={{ paddingBottom: "130px" }}>
        <h2 style={{ margin: 0, fontSize: "28px", fontWeight: 800 }}>
          {mode === "sign_to_speech" ? "Sign AI" : "Speech to Sign"}
        </h2>
        <p style={{ margin: "4px 0 20px", fontSize: "13px", color: "rgba(255, 248, 237, 0.6)" }}>
          {mode === "sign_to_speech" 
            ? "Your visual sign-language assistant" 
            : "Translate speech or text to sign language"}
        </p>

        {/* Camera or Visual Card container */}
        <div className="card-glass" style={{
          position: "relative",
          width: "100%",
          height: "420px",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          overflow: "hidden",
          backgroundColor: "#080710",
          border: "1px solid rgba(255, 255, 255, 0.1)",
          padding: 0
        }}>
          {mode === "sign_to_speech" ? (
            <>
              {cameraActive && !cameraError ? (
                <video 
                  ref={videoRef} 
                  style={{ width: "100%", height: "100%", objectFit: "cover" }} 
                  muted 
                  playsInline
                />
              ) : (
                <div style={{ display: "flex", flexDirection: "column", alignItems: "center" }}>
                  <p style={{ fontSize: "14px", color: "rgba(255,255,255,0.6)" }}>
                    {cameraError || "Camera paused"}
                  </p>
                  <button 
                    className="btn-outline-glass" 
                    style={{ padding: "8px 16px", marginTop: "14px", borderRadius: "10px" }}
                    onClick={() => { setCameraError(null); setCameraActive(true); }}
                  >
                    Start Camera
                  </button>
                </div>
              )}

              {/* Hand Detection Overlay Frame */}
              <div style={{
                position: "absolute",
                top: "15%",
                left: "10%",
                width: "80%",
                height: "55%",
                border: handVisible ? "1.5px solid #55DDD3" : "1px dashed rgba(255,255,255,0.22)",
                boxShadow: handVisible ? "0 0 20px rgba(85, 221, 211, 0.2)" : "none",
                borderRadius: "22px",
                pointerEvents: "none"
              }}></div>
            </>
          ) : (
            <div style={{
              width: "100%",
              height: "100%",
              background: matchedSign ? "none" : "radial-gradient(circle, #1E1738 0%, #09070F 100%)",
              display: "flex",
              flexDirection: "column",
              alignItems: "center",
              justifyContent: "center",
              padding: "20px"
            }}>
              {matchedSign ? (
                matchedSign.imageUrl ? (
                  <img 
                    src={matchedSign.imageUrl} 
                    alt={matchedSign.name} 
                    style={{ width: "100%", height: "100%", objectFit: "cover" }} 
                  />
                ) : (
                  <div style={{ fontSize: "20px", fontWeight: 700, color: "var(--color-cream)" }}>
                    Sign Image: {matchedSign.name}
                  </div>
                )
              ) : (
                <div style={{ textAlign: "center" }}>
                  <p style={{ fontSize: "14px", fontWeight: 600, color: "rgba(255,255,255,0.5)" }}>
                    Ready to Translate
                  </p>
                  <p style={{ fontSize: "11px", color: "rgba(255,255,255,0.3)", marginTop: "6px" }}>
                    Tap "Speak or Type" below to begin
                  </p>
                </div>
              )}
            </div>
          )}

          {/* Status Badge Top-Left */}
          <div style={{
            position: "absolute",
            top: "18px",
            left: "18px",
            backgroundColor: "rgba(0,0,0,0.58)",
            border: mode === "speech_to_sign" || handVisible ? "1px solid rgba(85, 221, 211, 0.55)" : "1px solid rgba(255,255,255,0.18)",
            borderRadius: "50px",
            padding: "8px 12px",
            fontSize: "9px",
            fontWeight: 800,
            letterSpacing: "0.7px",
            color: mode === "speech_to_sign" || handVisible ? "#75E8DF" : "rgba(255,255,255,0.68)"
          }}>
            {mode === "speech_to_sign" ? "● TRANSLATION READY" : handVisible ? "● HAND DETECTED" : "○ SHOW BOTH HANDS"}
          </div>

          {/* Hologram Orb Top-Right */}
          <div style={{ position: "absolute", top: "6px", right: "4px" }}>
            <HologramOrb phase={phase} />
          </div>

          {/* Footer Text Box */}
          <div style={{
            position: "absolute",
            bottom: 0,
            left: 0,
            right: 0,
            backgroundColor: "rgba(0,0,0,0.58)",
            borderRadius: "28px 28px 0 0",
            padding: "16px 24px",
            display: "flex",
            flexDirection: "column",
            alignItems: "center"
          }}>
            <p style={{
              margin: 0,
              fontSize: "15px",
              fontWeight: 500,
              color: "#E8E6F5",
              lineHeight: "22px",
              textAlign: "center"
            }}>
              {mode === "speech_to_sign" 
                ? (translationText || "Awaiting speech or text...")
                : (cameraError || scriptLines[phase]?.text || `Identified Gesture: ${detectedGesture}`)}
            </p>
            <span style={{
              fontSize: "9px",
              fontWeight: 700,
              letterSpacing: "1.6px",
              color: mode === "speech_to_sign" || handVisible ? "#55DDD3" : "rgba(255,255,255,0.42)",
              marginTop: "8px"
            }}>
              {mode === "speech_to_sign" 
                ? (matchedSign ? "TRANSLATED SIGN" : "SPEECH OR TEXT TO SIGN") 
                : detectedGesture 
                  ? `${detectedGesture.toUpperCase()} · ${detectedConfidence}%` 
                  : phase.replace(/_/g, " ")}
            </span>
          </div>
        </div>

        {/* Buttons Action Bar */}
        {mode === "sign_to_speech" ? (
          <div style={{ marginTop: "14px", display: "flex", flexDirection: "column", gap: "10px" }}>
            <button 
              className="btn-primary" 
              onClick={() => {
                setCameraActive(!cameraActive);
                if (cameraActive) {
                  setHandVisible(false);
                  setDetectedGesture(null);
                  setPhase("WELCOME");
                }
              }}
            >
              {cameraActive ? "Stop Camera" : "Start Camera"}
            </button>
            <p style={{ margin: 0, fontSize: "11px", color: "rgba(255, 248, 237, 0.48)", lineHeight: "17px", textAlign: "center", padding: "0 10px" }}>
              On-device recognition stays private and works offline. Keep your hand inside the guide.
            </p>
          </div>
        ) : (
          <div style={{ marginTop: "14px" }}>
            <button className="btn-primary" onClick={() => setShowInputModal(true)}>
              Speak or Type
            </button>
          </div>
        )}
      </div>

      {/* Input Modal for Speak or Type */}
      {showInputModal && (
        <div className="modal-overlay" onClick={() => setShowInputModal(false)}>
          <div className="modal-card" onClick={e => e.stopPropagation()}>
            <h3 style={{ margin: "0 0 16px", fontSize: "18px", fontWeight: 700, textAlign: "center" }}>
              Enter Word or Phrase
            </h3>
            
            <input 
              type="text" 
              className="form-input" 
              style={{ width: "100%", marginBottom: "20px" }}
              placeholder="e.g. water, hello" 
              value={textInput}
              onChange={e => setTextInput(e.target.value)}
              autoFocus
            />

            <div style={{ display: "flex", gap: "10px" }}>
              <button 
                type="button" 
                className="btn-primary" 
                style={{ flex: 1, backgroundColor: isRecordingVoice ? "#D64F62" : "rgba(255,255,255,0.1)", color: "#FFF8ED" }}
                onClick={startSpeechRecognition}
              >
                <Mic size={16} />
                {isRecordingVoice ? "Recording..." : "Voice"}
              </button>
              
              <button 
                type="button" 
                className="btn-coral" 
                style={{ flex: 1 }}
                onClick={() => {
                  if (textInput.trim()) {
                    handleTranslationInput(textInput);
                    setTextInput("");
                    setShowInputModal(false);
                  }
                }}
              >
                Translate
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

// 5. Saved Signs screen
interface SavedSignsScreenProps {
  libraryState: LibraryState;
  onToggleFavorite: (id: string) => void;
  onBrowseLibrary: () => void;
}

function SavedSignsScreen({ libraryState, onToggleFavorite, onBrowseLibrary }: SavedSignsScreenProps) {
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedFilter, setSelectedFilter] = useState("All");
  const [selectedSign, setSelectedSign] = useState<SignEntry | null>(null);

  // Filters categories
  const filters = ["All", "Greetings", "Daily Needs", "Emergency", "Family", "Health", "Education", "Recently Saved"];

  // List of favorites
  const favoriteSigns = signsList.filter(sign => libraryState.favorites.includes(sign.signId));

  const filteredFavorites = favoriteSigns.filter(sign => {
    const matchesSearch = sign.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      sign.keywords.some(kw => kw.toLowerCase().includes(searchQuery.toLowerCase()));
    
    let matchesFilter = true;
    if (selectedFilter !== "All") {
      if (selectedFilter === "Recently Saved") {
        matchesFilter = libraryState.recent.includes(sign.signId);
      } else {
        matchesFilter = SignCategoryLabels[sign.category] === selectedFilter;
      }
    }

    return matchesSearch && matchesFilter;
  });

  // Calculate learning stats
  const completedCount = favoriteSigns.filter(s => (libraryState.usage[s.signId] || 0) >= 3).length;
  const totalPracticeCount = Object.values(libraryState.usage).reduce((sum, current) => sum + current, 0);

  const getFavoriteCategory = () => {
    if (favoriteSigns.length === 0) return "—";
    const counts: Record<string, number> = {};
    favoriteSigns.forEach(s => {
      const label = SignCategoryLabels[s.category];
      counts[label] = (counts[label] || 0) + 1;
    });
    return Object.entries(counts).sort((a, b) => b[1] - a[1])[0][0];
  };

  return (
    <div style={{ display: "flex", flexDirection: "column", height: "100vh" }}>
      <div className="header">
        <h2 style={{ margin: 0, fontSize: "28px", fontWeight: 800 }}>Saved</h2>
        <span style={{ fontSize: "11px", color: "rgba(255,248,237,0.4)" }}>
          {favoriteSigns.length} saved
        </span>
      </div>

      <div className="main-scrollable">
        <p style={{ margin: "0 0 16px", fontSize: "13px", color: "rgba(255,248,237,0.58)" }}>
          Your saved signs and lessons
        </p>

        {/* Search */}
        <div style={{ position: "relative", marginBottom: "14px" }}>
          <input 
            type="text" 
            className="form-input" 
            style={{ width: "100%", paddingLeft: "44px" }} 
            placeholder="Search saved signs..." 
            value={searchQuery}
            onChange={e => setSearchQuery(e.target.value)}
          />
          <Search size={18} style={{ position: "absolute", left: "16px", top: "17px", color: "var(--color-accent-teal)" }} />
        </div>

        {/* Chips filter */}
        <div style={{ display: "flex", gap: "8px", overflowX: "auto", paddingBottom: "10px", marginBottom: "18px", width: "100%" }}>
          {filters.map(f => (
            <button 
              key={f}
              onClick={() => setSelectedFilter(f)}
              style={{
                flexShrink: 0,
                backgroundColor: selectedFilter === f ? "var(--color-accent-teal)" : "rgba(255,255,255,0.06)",
                border: selectedFilter === f ? "1px solid rgba(255,255,255,0.3)" : "1px solid rgba(255,255,255,0.12)",
                color: selectedFilter === f ? "var(--color-ink)" : "var(--color-cream)",
                padding: "8px 14px",
                borderRadius: "50px",
                fontSize: "11px",
                fontWeight: selectedFilter === f ? 700 : 500,
                cursor: "pointer"
              }}
            >
              {f}
            </button>
          ))}
        </div>

        {/* Content list */}
        {filteredFavorites.length === 0 ? (
          <div style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", padding: "40px 10px" }}>
            <div style={{
              width: "120px",
              height: "120px",
              borderRadius: "50%",
              background: "rgba(255,255,255,0.03)",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              marginBottom: "16px"
            }}>
              <Bookmark size={42} style={{ color: "var(--color-accent-teal)" }} />
            </div>
            <h4 style={{ margin: 0, fontSize: "18px", fontWeight: 700 }}>No saved signs yet</h4>
            <p style={{ margin: "6px 0 20px", fontSize: "12px", color: "rgba(255,255,255,0.4)", textAlign: "center" }}>
              Save signs while learning to access them quickly.
            </p>
            <button className="btn-coral" style={{ width: "200px" }} onClick={onBrowseLibrary}>
              Browse Sign Library
            </button>
          </div>
        ) : (
          <div style={{ display: "grid", gridTemplateColumns: "1fr", gap: "14px" }}>
            {filteredFavorites.map(sign => (
              <div 
                key={sign.signId} 
                className="card-glass" 
                style={{ padding: "12px", display: "flex", gap: "14px", alignItems: "center" }}
              >
                {sign.imageUrl ? (
                  <img 
                    src={sign.imageUrl} 
                    alt={sign.name} 
                    style={{ width: "90px", height: "60px", objectFit: "cover", borderRadius: "10px" }} 
                  />
                ) : (
                  <div style={{ 
                    width: "90px", 
                    height: "60px", 
                    background: "radial-gradient(circle, #243a47 0%, #080a0e 100%)", 
                    borderRadius: "10px",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                    fontSize: "11px",
                    fontWeight: 700,
                    color: "var(--color-accent-teal)"
                  }}>
                    ISL
                  </div>
                )}
                
                <div style={{ flex: 1 }}>
                  <h4 style={{ margin: 0, fontSize: "16px", fontWeight: 700 }} onClick={() => setSelectedSign(sign)}>
                    {sign.name}
                  </h4>
                  <span style={{ fontSize: "9px", color: "var(--color-accent-teal)", fontWeight: 700, textTransform: "uppercase" }}>
                    {SignCategoryLabels[sign.category]}
                  </span>
                </div>

                <button 
                  style={{ background: "none", border: "none", color: "#FF9A55", cursor: "pointer", fontSize: "20px" }}
                  onClick={() => onToggleFavorite(sign.signId)}
                >
                  ★
                </button>
              </div>
            ))}
          </div>
        )}

        {/* Learning Statistics Section */}
        {favoriteSigns.length > 0 && (
          <div className="card-glass" style={{ marginTop: "24px", padding: "16px" }}>
            <h4 style={{ margin: "0 0 14px", fontSize: "16px", fontWeight: 700 }}>
              Learning Statistics
            </h4>
            <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr 1fr", gap: "8px", marginBottom: "12px" }}>
              <div style={{ backgroundColor: "rgba(255,255,255,0.05)", padding: "12px 10px", borderRadius: "14px", textAlign: "center" }}>
                <span style={{ display: "block", fontSize: "18px", fontWeight: 700, color: "var(--color-accent-teal)" }}>
                  {favoriteSigns.length}
                </span>
                <span style={{ fontSize: "8px", fontWeight: 700, textTransform: "uppercase", color: "rgba(255,255,255,0.4)", marginTop: "4px" }}>
                  Saved Signs
                </span>
              </div>

              <div style={{ backgroundColor: "rgba(255,255,255,0.05)", padding: "12px 10px", borderRadius: "14px", textAlign: "center" }}>
                <span style={{ display: "block", fontSize: "18px", fontWeight: 700, color: "var(--color-accent-teal)" }}>
                  {completedCount}
                </span>
                <span style={{ fontSize: "8px", fontWeight: 700, textTransform: "uppercase", color: "rgba(255,255,255,0.4)", marginTop: "4px" }}>
                  Completed
                </span>
              </div>

              <div style={{ backgroundColor: "rgba(255,255,255,0.05)", padding: "12px 10px", borderRadius: "14px", textAlign: "center" }}>
                <span style={{ display: "block", fontSize: "18px", fontWeight: 700, color: "var(--color-accent-teal)" }}>
                  {totalPracticeCount * 2} min
                </span>
                <span style={{ fontSize: "8px", fontWeight: 700, textTransform: "uppercase", color: "rgba(255,255,255,0.4)", marginTop: "4px" }}>
                  Practice Time
                </span>
              </div>
            </div>

            <div style={{ backgroundColor: "rgba(255,255,255,0.05)", padding: "12px 14px", borderRadius: "14px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
              <span style={{ fontSize: "9px", fontWeight: 700, color: "rgba(255,255,255,0.4)" }}>
                FAVORITE CATEGORY
              </span>
              <span style={{ fontSize: "13px", fontWeight: 700, color: "var(--color-accent-teal)" }}>
                {getFavoriteCategory()}
              </span>
            </div>
          </div>
        )}
      </div>

      {/* Details Viewer dialog */}
      {selectedSign && (
        <div className="modal-overlay" onClick={() => setSelectedSign(null)}>
          <div className="modal-card" onClick={e => e.stopPropagation()} style={{ maxWidth: "420px" }}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px" }}>
              <span style={{ fontSize: "10px", fontWeight: 800, color: "var(--color-accent-teal)", letterSpacing: "1.5px" }}>
                SIGN PREVIEW
              </span>
              <button 
                onClick={() => setSelectedSign(null)}
                style={{ background: "none", border: "none", color: "var(--color-cream)", fontWeight: 700, cursor: "pointer" }}
              >
                Close ×
              </button>
            </div>
            
            {selectedSign.imageUrl ? (
              <img 
                src={selectedSign.imageUrl} 
                alt={selectedSign.name} 
                style={{ width: "100%", aspectRatio: "16/9", objectFit: "cover", borderRadius: "18px", border: "1px solid rgba(85, 221, 211, 0.3)" }} 
              />
            ) : (
              <div style={{ 
                width: "100%", 
                aspectRatio: "16/9", 
                background: "radial-gradient(circle, #243a47 0%, #080a0e 100%)", 
                borderRadius: "18px", 
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                fontSize: "24px",
                fontWeight: 700,
                color: "var(--color-accent-teal)",
                border: "1px solid rgba(85, 221, 211, 0.3)"
              }}>
                ISL • {selectedSign.name}
              </div>
            )}

            <h3 style={{ margin: "16px 0 8px", fontSize: "24px", fontWeight: 800 }}>
              {selectedSign.name}
            </h3>
            
            <p style={{ margin: "0 0 12px", fontSize: "14px", color: "rgba(255, 248, 237, 0.72)", lineHeight: "20px" }}>
              {selectedSign.meaning}
            </p>

            <div style={{ display: "flex", gap: "8px", marginBottom: "16px" }}>
              <span style={{ fontSize: "9px", padding: "4px 8px", background: "rgba(85, 221, 211, 0.15)", borderRadius: "4px", color: "var(--color-accent-teal)", fontWeight: 700 }}>
                {SignCategoryLabels[selectedSign.category].toUpperCase()}
              </span>
              <span style={{ fontSize: "9px", padding: "4px 8px", background: "rgba(255, 154, 85, 0.15)", borderRadius: "4px", color: "var(--color-accent-orange)", fontWeight: 700 }}>
                {DifficultyLabels[selectedSign.difficulty].toUpperCase()}
              </span>
            </div>

            {selectedSign.exampleSentences && selectedSign.exampleSentences.length > 0 && (
              <div style={{ margin: "0 0 20px" }}>
                <h5 style={{ margin: "0 0 6px", fontSize: "11px", color: "var(--color-coral)", fontWeight: 700 }}>EXAMPLE SENTENCE</h5>
                <p style={{ margin: 0, fontSize: "13px", fontStyle: "italic", color: "rgba(255, 248, 237, 0.6)" }}>
                  "{selectedSign.exampleSentences[0]}"
                </p>
              </div>
            )}
            
            <button className="btn-primary" onClick={() => setSelectedSign(null)}>
              OK
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

// 6. Translation History screen
interface HistoryScreenProps {
  user: User;
}

function HistoryScreen({ user }: HistoryScreenProps) {
  const [historyList, setHistoryList] = useState<TranslationHistoryEntry[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadHistory = async () => {
      try {
        const list = await fetchHistory(user.uid);
        setHistoryList(list);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    loadHistory();
  }, [user]);

  return (
    <div style={{ display: "flex", flexDirection: "column", height: "100vh" }}>
      <div className="header">
        <h2 style={{ margin: 0, fontSize: "28px", fontWeight: 800 }}>History</h2>
        <span style={{ fontSize: "11px", color: "rgba(255,248,237,0.4)" }}>
          {historyList.length} items
        </span>
      </div>

      <div className="main-scrollable">
        <p style={{ margin: "0 0 20px", fontSize: "13px", color: "rgba(255,248,237,0.58)" }}>
          Recent translation logs and gestures
        </p>

        {loading ? (
          <div style={{ textAlign: "center", padding: "40px", color: "rgba(255,255,255,0.4)" }}>
            Loading history logs...
          </div>
        ) : historyList.length === 0 ? (
          <div style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", padding: "50px 10px" }}>
            <div style={{
              width: "100px",
              height: "100px",
              borderRadius: "50%",
              background: "rgba(255,255,255,0.03)",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              marginBottom: "16px"
            }}>
              <History size={36} style={{ color: "rgba(255,255,255,0.2)" }} />
            </div>
            <h4 style={{ margin: 0, fontSize: "16px", fontWeight: 700 }}>No history logs yet</h4>
            <p style={{ margin: "6px 0 0", fontSize: "12px", color: "rgba(255,255,255,0.4)", textAlign: "center" }}>
              Perform translations in Sign AI mode to save them here.
            </p>
          </div>
        ) : (
          <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
            {historyList.map(entry => (
              <div 
                key={entry.id} 
                className="card-glass" 
                style={{ 
                  padding: "16px 20px", 
                  display: "flex", 
                  justifyContent: "space-between", 
                  alignItems: "center",
                  border: "1px solid rgba(255,255,255,0.06)"
                }}
              >
                <div>
                  <h4 style={{ margin: 0, fontSize: "16px", fontWeight: 700 }}>
                    {entry.signName}
                  </h4>
                  <span style={{ fontSize: "10px", color: "var(--color-coral)", fontWeight: 700, textTransform: "uppercase", display: "inline-block", marginTop: "4px" }}>
                    Confidence · {Math.round(entry.confidence * 100)}%
                  </span>
                </div>
                <div style={{ textAlign: "right" }}>
                  <span style={{ fontSize: "10px", color: "rgba(255,255,255,0.3)", display: "block" }}>
                    {entry.timestamp.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </span>
                  <span style={{ fontSize: "9px", color: "var(--color-accent-teal)", fontWeight: 700, display: "inline-block", marginTop: "4px" }}>
                    {entry.source.toUpperCase()}
                  </span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

// 7. Profile Screen
interface ProfileScreenProps {
  user: User;
  profileDetails: UserProfileDetails;
  setProfileDetails: (details: UserProfileDetails) => void;
  onLogout: () => void;
}

function ProfileScreen({ user, profileDetails, setProfileDetails, onLogout }: ProfileScreenProps) {
  const [editing, setEditing] = useState(false);
  const [phone, setPhone] = useState(profileDetails.phone);
  const [dob, setDob] = useState(profileDetails.dateOfBirth);
  const [location, setLocation] = useState(profileDetails.location);
  const [lang, setLang] = useState(profileDetails.preferredSignLanguage);
  const [pref, setPref] = useState(profileDetails.communicationPreference);
  const [emergency, setEmergency] = useState(profileDetails.emergencyContact);
  const [bio, setBio] = useState(profileDetails.bio);
  
  const [saveLoading, setSaveLoading] = useState(false);

  const displayName = user.displayName || user.email?.split("@")[0] || "SignSpeak User";

  const handleSave = async () => {
    setSaveLoading(true);
    const updated = {
      phone,
      dateOfBirth: dob,
      location,
      preferredSignLanguage: lang,
      communicationPreference: pref,
      emergencyContact: emergency,
      bio
    };
    try {
      await saveProfileDetails(user.uid, updated);
      setProfileDetails(updated);
      setEditing(false);
    } catch (err) {
      console.error(err);
      alert("Error saving details. Please try again.");
    } finally {
      setSaveLoading(false);
    }
  };

  return (
    <div style={{ display: "flex", flexDirection: "column", height: "100vh" }}>
      <div className="header">
        <h2 style={{ margin: 0, fontSize: "28px", fontWeight: 800 }}>Profile</h2>
      </div>

      <div className="main-scrollable" style={{ paddingBottom: "130px" }}>
        <p style={{ margin: "0 0 24px", fontSize: "13px", color: "rgba(255,248,237,0.58)" }}>
          Account details and sign-in information
        </p>

        {/* Profile Card Summary */}
        <div style={{ display: "flex", flexDirection: "column", alignItems: "center", marginBottom: "24px" }}>
          <div style={{
            width: "90px",
            height: "90px",
            borderRadius: "50%",
            background: "linear-gradient(135deg, var(--color-accent-glow), var(--color-accent-teal))",
            border: "2px solid rgba(255, 255, 255, 0.4)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            fontSize: "36px",
            fontWeight: 800,
            color: "#fff",
            marginBottom: "16px",
            boxShadow: "0 8px 24px rgba(123, 92, 224, 0.3)"
          }}>
            {displayName.substring(0, 2).toUpperCase()}
          </div>
          <h3 style={{ margin: 0, fontSize: "22px", fontWeight: 700 }}>{displayName}</h3>
          <p style={{ margin: "4px 0 0", fontSize: "13px", color: "rgba(255, 255, 255, 0.5)" }}>{user.email}</p>
        </div>

        {/* Profile details list card */}
        <div className="card-glass" style={{ display: "flex", flexDirection: "column", gap: "16px", marginBottom: "20px" }}>
          {!editing ? (
            <>
              <div style={{ display: "flex", flexDirection: "column" }}>
                <span style={{ fontSize: "10px", fontWeight: 700, color: "var(--color-coral)" }}>PHONE NUMBER</span>
                <span style={{ fontSize: "14px", color: "var(--color-cream)", marginTop: "4px" }}>{profileDetails.phone || "Add phone number"}</span>
              </div>
              
              <div style={{ display: "flex", flexDirection: "column" }}>
                <span style={{ fontSize: "10px", fontWeight: 700, color: "var(--color-coral)" }}>DATE OF BIRTH</span>
                <span style={{ fontSize: "14px", color: "var(--color-cream)", marginTop: "4px" }}>{profileDetails.dateOfBirth || "Add date of birth"}</span>
              </div>

              <div style={{ display: "flex", flexDirection: "column" }}>
                <span style={{ fontSize: "10px", fontWeight: 700, color: "var(--color-coral)" }}>LOCATION</span>
                <span style={{ fontSize: "14px", color: "var(--color-cream)", marginTop: "4px" }}>{profileDetails.location || "Add location"}</span>
              </div>

              <div style={{ display: "flex", flexDirection: "column" }}>
                <span style={{ fontSize: "10px", fontWeight: 700, color: "var(--color-coral)" }}>PREFERRED SIGN LANGUAGE</span>
                <span style={{ fontSize: "14px", color: "var(--color-cream)", marginTop: "4px" }}>{profileDetails.preferredSignLanguage}</span>
              </div>

              <div style={{ display: "flex", flexDirection: "column" }}>
                <span style={{ fontSize: "10px", fontWeight: 700, color: "var(--color-coral)" }}>COMMUNICATION PREFERENCE</span>
                <span style={{ fontSize: "14px", color: "var(--color-cream)", marginTop: "4px" }}>{profileDetails.communicationPreference}</span>
              </div>

              <div style={{ display: "flex", flexDirection: "column" }}>
                <span style={{ fontSize: "10px", fontWeight: 700, color: "var(--color-coral)" }}>EMERGENCY CONTACT</span>
                <span style={{ fontSize: "14px", color: "var(--color-cream)", marginTop: "4px" }}>{profileDetails.emergencyContact || "Add emergency contact"}</span>
              </div>

              <div style={{ display: "flex", flexDirection: "column" }}>
                <span style={{ fontSize: "10px", fontWeight: 700, color: "var(--color-coral)" }}>ABOUT ME</span>
                <span style={{ fontSize: "14px", color: "var(--color-cream)", marginTop: "4px" }}>{profileDetails.bio || "Tell us about yourself"}</span>
              </div>
            </>
          ) : (
            <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
              <div className="form-group">
                <label className="form-label">Phone Number</label>
                <input type="text" className="form-input" value={phone} onChange={e => setPhone(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Date of Birth</label>
                <input type="text" className="form-input" value={dob} onChange={e => setDob(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Location</label>
                <input type="text" className="form-input" value={location} onChange={e => setLocation(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Preferred Language</label>
                <input type="text" className="form-input" value={lang} onChange={e => setLang(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Communication Pref</label>
                <input type="text" className="form-input" value={pref} onChange={e => setPref(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Emergency Contact</label>
                <input type="text" className="form-input" value={emergency} onChange={e => setEmergency(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">About Me</label>
                <textarea 
                  className="form-input" 
                  style={{ height: "80px", paddingTop: "12px", resize: "none" }}
                  value={bio} 
                  onChange={e => setBio(e.target.value)} 
                />
              </div>
            </div>
          )}
        </div>

        {/* Buttons Editor Actions */}
        {!editing ? (
          <button className="btn-coral" style={{ marginBottom: "14px" }} onClick={() => setEditing(true)}>
            Edit Profile Details
          </button>
        ) : (
          <div style={{ display: "flex", gap: "10px", marginBottom: "14px" }}>
            <button className="btn-primary" style={{ flex: 1 }} onClick={handleSave} disabled={saveLoading}>
              {saveLoading ? "Saving..." : "Save Details"}
            </button>
            <button 
              className="btn-outline-glass" 
              style={{ flex: 1, height: "56px", borderRadius: "18px" }} 
              onClick={() => {
                setPhone(profileDetails.phone);
                setDob(profileDetails.dateOfBirth);
                setLocation(profileDetails.location);
                setLang(profileDetails.preferredSignLanguage);
                setPref(profileDetails.communicationPreference);
                setEmergency(profileDetails.emergencyContact);
                setBio(profileDetails.bio);
                setEditing(false);
              }}
            >
              Cancel
            </button>
          </div>
        )}

        <button 
          className="btn-outline-glass" 
          style={{ width: "100%", height: "56px", borderRadius: "18px", backgroundColor: "rgba(214, 79, 98, 0.15)", borderColor: "rgba(214, 79, 98, 0.3)", color: "#FF9A95" }}
          onClick={onLogout}
        >
          <LogOut size={16} />
          Sign Out
        </button>
      </div>
    </div>
  );
}

// 8. Bottom Navigation
function BottomNavigation({ activeTab, onSelectTab }: { activeTab: Tab; onSelectTab: (tab: Tab) => void }) {
  return (
    <div className="bottom-nav">
      <div className={`nav-item ${activeTab === "home" ? "active" : ""}`} onClick={() => onSelectTab("home")}>
        <HomeIcon size={20} />
        <span>Home</span>
      </div>
      <div className={`nav-item ${activeTab === "sign_ai" ? "active" : ""}`} onClick={() => onSelectTab("sign_ai")}>
        <Smartphone size={20} />
        <span>Sign AI</span>
      </div>
      <div className={`nav-item ${activeTab === "saved" ? "active" : ""}`} onClick={() => onSelectTab("saved")}>
        <Bookmark size={20} />
        <span>Saved</span>
      </div>
      <div className={`nav-item ${activeTab === "history" ? "active" : ""}`} onClick={() => onSelectTab("history")}>
        <History size={20} />
        <span>History</span>
      </div>
      <div className={`nav-item ${activeTab === "profile" ? "active" : ""}`} onClick={() => onSelectTab("profile")}>
        <UserIcon size={20} />
        <span>Profile</span>
      </div>
    </div>
  );
}

// 9. Animated Hologram Orb
function HologramOrb({ phase }: { phase: HologramPhase }) {
  const isDetecting = phase === "HAND_DETECTED" || phase === "RECOGNIZING";
  const isSpeaking = phase !== "WAITING";
  const isBright = phase === "SUCCESS" || phase === "SPEAKING";
  const detectingScale = isDetecting || isBright ? 1.08 : 1;

  const tiltClass = phase === "ERROR" ? "animate-tilt" : "";

  return (
    <div 
      className={`animate-breath ${tiltClass}`} 
      style={{
        position: "relative",
        width: "116px",
        height: "116px",
        display: "flex",
        alignItems: "center",
        justifyContent: "center"
      }}
    >
      {/* Orb Backdrop glow */}
      <div style={{
        position: "absolute",
        width: "90%",
        height: "90%",
        borderRadius: "50%",
        background: `radial-gradient(circle, ${isBright ? "rgba(123, 92, 224, 0.72)" : "rgba(123, 92, 224, 0.44)"} 0%, ${isBright ? "rgba(63, 214, 201, 0.56)" : "rgba(63, 214, 201, 0.31)"} 60%, transparent 100%)`,
        filter: "blur(4px)"
      }}></div>

      {/* Ring 1 */}
      <div style={{
        position: "absolute",
        width: `${70 * detectingScale}%`,
        height: `${70 * detectingScale}%`,
        borderRadius: "50%",
        border: isDetecting || isBright ? "1.5px solid rgba(255, 255, 255, 0.72)" : "1px solid rgba(255, 255, 255, 0.30)",
        transition: "all 0.3s ease"
      }}></div>

      {/* Center Core */}
      <div style={{
        position: "absolute",
        width: "62%",
        height: "62%",
        borderRadius: "50%",
        background: "radial-gradient(circle at 38% 34%, rgba(255, 255, 255, 0.43) 0%, #39264E 40%, #171122 80%, rgba(63, 214, 201, 0.50) 100%)",
        border: "2px solid rgba(255,255,255,0.16)",
        display: "flex",
        alignItems: "center",
        justifyContent: "center"
      }}>
        {/* Speaking animation bars or Rest eyes */}
        {isSpeaking ? (
          <div style={{ display: "flex", gap: "4px", alignItems: "center", justifyContent: "center" }}>
            {[1, 2, 3, 4, 5].map((_, idx) => {
              const heights = [10, 20, 26, 18, 12];
              const delays = ["0.1s", "0.3s", "0.5s", "0.2s", "0.4s"];
              return (
                <div 
                  key={idx}
                  style={{
                    width: "4px",
                    height: `${heights[idx]}px`,
                    backgroundColor: "#EFF2FF",
                    borderRadius: "4px",
                    animation: `pulse-bar 0.6s infinite alternate ease-in-out`,
                    animationDelay: delays[idx]
                  }}
                />
              );
            })}
            <style>{`
              @keyframes pulse-bar {
                0% { transform: scaleY(0.4); }
                100% { transform: scaleY(1.3); }
              }
            `}</style>
          </div>
        ) : (
          <div style={{ display: "flex", gap: "10px" }}>
            <div style={{ width: "7px", height: "11px", backgroundColor: "#EFF2FF", borderRadius: "5px" }}></div>
            <div style={{ width: "7px", height: "11px", backgroundColor: "#EFF2FF", borderRadius: "5px" }}></div>
          </div>
        )}
      </div>
    </div>
  );
}

import { initializeApp } from "firebase/app";
import { getAuth } from "firebase/auth";
import { 
  getFirestore, 
  doc, 
  getDoc, 
  setDoc, 
  collection, 
  addDoc, 
  getDocs, 
  query, 
  orderBy, 
  limit, 
  serverTimestamp 
} from "firebase/firestore";

// Web Firebase config matching Android's google-services.json details
const firebaseConfig = {
  apiKey: "AIzaSyDa7BXB8s55-LJ-tYVqAs5KrlINSasv2Us",
  authDomain: "pdd-7847d.firebaseapp.com",
  projectId: "pdd-7847d",
  storageBucket: "pdd-7847d.firebasestorage.app",
  messagingSenderId: "679552468110",
  appId: "1:679552468110:web:d2bc795ebceb6932f1b5df" // Reconstructed web app ID
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const db = getFirestore(app);

// Data structure definitions matching UserProfileDetails.kt
export interface UserProfileDetails {
  phone: string;
  dateOfBirth: string;
  location: string;
  preferredSignLanguage: string;
  communicationPreference: string;
  emergencyContact: string;
  bio: string;
}

export const defaultProfileDetails: UserProfileDetails = {
  phone: "",
  dateOfBirth: "",
  location: "",
  preferredSignLanguage: "Indian Sign Language",
  communicationPreference: "Sign language and text",
  emergencyContact: "",
  bio: ""
};

// Data structure definitions matching HistoryModels.kt
export interface TranslationHistoryEntry {
  id: string;
  signId: string;
  signName: string;
  timestamp: Date;
  confidence: number;
  source: string;
}

// ----------------------------------------------------
// Authenticated Profile Sync logic
// ----------------------------------------------------

const getLocalKey = (key: string, uid?: string) => `${key}_${uid || "device"}`;

export async function saveProfileDetails(uid: string, details: UserProfileDetails): Promise<void> {
  // 1. Save to localstorage
  localStorage.setItem(getLocalKey("user_profile_details", uid), JSON.stringify(details));

  // 2. Save to Firestore
  const userDocRef = doc(db, "users", uid);
  await setDoc(userDocRef, {
    phone: details.phone.trim(),
    dateOfBirth: details.dateOfBirth.trim(),
    location: details.location.trim(),
    preferredSignLanguage: details.preferredSignLanguage,
    communicationPreference: details.communicationPreference.trim(),
    emergencyContact: details.emergencyContact.trim(),
    bio: details.bio.trim(),
    updatedAt: serverTimestamp()
  }, { merge: true });
}

export async function fetchProfileDetails(uid: string): Promise<UserProfileDetails> {
  const localKey = getLocalKey("user_profile_details", uid);
  const cachedStr = localStorage.getItem(localKey);
  const cached = cachedStr ? JSON.parse(cachedStr) : { ...defaultProfileDetails };

  try {
    const userDocRef = doc(db, "users", uid);
    const docSnap = await getDoc(userDocRef);
    if (docSnap.exists()) {
      const data = docSnap.data();
      const details: UserProfileDetails = {
        phone: data.phone || "",
        dateOfBirth: data.dateOfBirth || "",
        location: data.location || "",
        preferredSignLanguage: data.preferredSignLanguage || cached.preferredSignLanguage,
        communicationPreference: data.communicationPreference || cached.communicationPreference,
        emergencyContact: data.emergencyContact || "",
        bio: data.bio || ""
      };
      localStorage.setItem(localKey, JSON.stringify(details));
      return details;
    }
  } catch (error) {
    console.error("Error refreshing profile details from Firestore:", error);
  }
  return cached;
}

// ----------------------------------------------------
// Library Favorites and Recents Sync logic
// ----------------------------------------------------

export interface LibraryState {
  favorites: string[];
  recent: string[];
  usage: Record<string, number>;
}

const defaultLibraryState: LibraryState = {
  favorites: [],
  recent: [],
  usage: {}
};

export async function saveLibraryState(uid: string, state: LibraryState): Promise<void> {
  // 1. Save to localstorage
  localStorage.setItem(getLocalKey("isl_sign_library", uid), JSON.stringify(state));

  // 2. Save to Firestore
  const userDocRef = doc(db, "users", uid);
  await setDoc(userDocRef, {
    library: {
      favorites: state.favorites,
      recent: state.recent,
      usage: state.usage,
      updatedAt: serverTimestamp()
    },
    updatedAt: serverTimestamp()
  }, { merge: true });
}

export async function fetchLibraryState(uid: string): Promise<LibraryState> {
  const localKey = getLocalKey("isl_sign_library", uid);
  const cachedStr = localStorage.getItem(localKey);
  const cached: LibraryState = cachedStr ? JSON.parse(cachedStr) : { ...defaultLibraryState };

  try {
    const userDocRef = doc(db, "users", uid);
    const docSnap = await getDoc(userDocRef);
    if (docSnap.exists()) {
      const data = docSnap.data();
      if (data.library) {
        const lib = data.library;
        const favorites = lib.favorites || [];
        const recent = lib.recent || [];
        const usage = lib.usage || {};
        const state: LibraryState = { favorites, recent, usage };
        localStorage.setItem(localKey, JSON.stringify(state));
        return state;
      }
    }
  } catch (error) {
    console.error("Error refreshing library state from Firestore:", error);
  }
  return cached;
}

// ----------------------------------------------------
// History logic
// ----------------------------------------------------

export async function addHistoryEntry(
  uid: string,
  signId: string,
  signName: string,
  confidence: number
): Promise<void> {
  try {
    const historyRef = collection(db, "users", uid, "recognitionHistory");
    await addDoc(historyRef, {
      text: signName,
      signId: signId,
      confidence: confidence,
      createdAt: serverTimestamp(),
      source: "web-app"
    });
  } catch (error) {
    console.error("Error adding history entry:", error);
  }
}

export async function fetchHistory(uid: string): Promise<TranslationHistoryEntry[]> {
  try {
    const historyRef = collection(db, "users", uid, "recognitionHistory");
    const q = query(historyRef, orderBy("createdAt", "desc"), limit(50));
    const querySnapshot = await getDocs(q);
    
    return querySnapshot.docs.map(doc => {
      const data = doc.data();
      const createdAt = data.createdAt ? data.createdAt.toDate() : new Date();
      return {
        id: doc.id,
        signId: data.signId || data.text || "",
        signName: data.text || data.signName || "",
        timestamp: createdAt,
        confidence: data.confidence || 1.0,
        source: data.source || "unknown"
      };
    });
  } catch (error) {
    console.error("Error loading history:", error);
    return [];
  }
}

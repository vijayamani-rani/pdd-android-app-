// Sign Language Category and Difficulty definitions

export type SignCategory =
  | 'GREETINGS'
  | 'DAILY_NEEDS'
  | 'EMERGENCY'
  | 'FAMILY'
  | 'FOOD'
  | 'HEALTH'
  | 'TRAVEL'
  | 'EDUCATION'
  | 'WORK'
  | 'EMOTIONS'
  | 'NUMBERS'
  | 'ALPHABET'
  | 'QUESTIONS'
  | 'TIME'
  | 'PLACES'
  | 'ANIMALS'
  | 'COLORS'
  | 'COMMON_SENTENCES';

export const SignCategoryLabels: Record<SignCategory, string> = {
  GREETINGS: 'Greetings',
  DAILY_NEEDS: 'Daily Needs',
  EMERGENCY: 'Emergency',
  FAMILY: 'Family',
  FOOD: 'Food',
  HEALTH: 'Health',
  TRAVEL: 'Travel',
  EDUCATION: 'Education',
  WORK: 'Work',
  EMOTIONS: 'Emotions',
  NUMBERS: 'Numbers',
  ALPHABET: 'Alphabet',
  QUESTIONS: 'Questions',
  TIME: 'Time',
  PLACES: 'Places',
  ANIMALS: 'Animals',
  COLORS: 'Colors',
  COMMON_SENTENCES: 'Common Sentences'
};

export type DifficultyLevel = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';

export const DifficultyLabels: Record<DifficultyLevel, string> = {
  BEGINNER: 'Beginner',
  INTERMEDIATE: 'Intermediate',
  ADVANCED: 'Advanced'
};

export interface SignEntry {
  signId: string;
  name: string;
  category: SignCategory;
  description: string;
  meaning: string;
  difficulty: DifficultyLevel;
  imageUrl?: string;
  language: string;
  keywords: string[];
  animationAsset: string;
  videoAsset: string;
  imageAsset: string;
  exampleSentences: string[];
  voicePronunciation: string;
  relatedSignIds: string[];
  offlineBundled: boolean;
}

const commonSigns = [
  "Hello", "Hi", "Good Morning", "Good Afternoon", "Good Evening",
  "Good Night", "Thank You", "Please", "Sorry", "Excuse Me", "Welcome",
  "Yes", "No", "Maybe", "I", "You", "We", "They",
  "Help", "Emergency", "Fire", "Hospital", "Doctor", "Medicine", "Pain",
  "Police", "Ambulance", "Accident", "Danger", "Call Family",
  "Family", "Mother", "Father", "Brother", "Sister", "Friend",
  "Teacher", "Student", "School", "Book", "Learn", "Office", "Work",
  "Home", "Bathroom", "Market", "Station",
  "Water", "Food", "Rice", "Milk", "Coffee", "Tea", "Juice",
  "Hungry", "Thirsty", "Sleep", "Sit", "Stand", "Walk", "Run",
  "Come", "Go", "Stop", "Wait", "Left", "Right", "Up", "Down",
  "Open", "Close", "Good", "Bad", "Happy", "Sad", "Angry", "Love",
  "Goodbye", "Today", "Tomorrow", "Yesterday", "Morning", "Night",
  "Bus", "Train", "Ticket", "Airport",
  "What", "Where", "When", "Who", "Why", "How",
  "Dog", "Cat", "Cow", "Bird",
  "Red", "Blue", "Green", "Yellow", "Black", "White",
  "How are you", "I am fine", "What is your name", "I need water",
  "I need food", "Please help me", "Where is the bathroom"
];

const imageUrlMap: Record<string, string> = {
  "Hello": "https://i.ytimg.com/vi/yBQA3coUjH0/hqdefault.jpg",
  "Thank You": "https://i.ytimg.com/vi/Yz4vZ5ALDfw/hqdefault.jpg",
  "Please": "https://i.ytimg.com/vi/ucFQ8RTTV4A/hqdefault.jpg",
  "Sorry": "https://i.ytimg.com/vi/TiPPYhh323E/hqdefault.jpg",
  "Yes": "https://i.ytimg.com/vi/LAT-u9Ww5ZU/hqdefault.jpg",
  "No": "https://i.ytimg.com/vi/rvjY9vlX_H4/hqdefault.jpg",
  "I": "https://i.ytimg.com/vi/0klM2u7dV9M/hqdefault.jpg",
  "You": "https://i.ytimg.com/vi/phRNBxqNuFQ/hqdefault.jpg",
  "We": "https://i.ytimg.com/vi/ajlN6H1IeNQ/hqdefault.jpg",
  "Water": "https://i.ytimg.com/vi/6tq9K5bCLNw/hqdefault.jpg",
  "Food": "https://i.ytimg.com/vi/okkkPNVcTfQ/hqdefault.jpg",
  "Hungry": "https://i.ytimg.com/vi/Hx_qIWAYD-g/hqdefault.jpg",
  "Thirsty": "https://i.ytimg.com/vi/wNm_sRMVOME/hqdefault.jpg",
  "Sleep": "https://i.ytimg.com/vi/nIBj-sIAi3s/hqdefault.jpg",
  "Help": "https://i.ytimg.com/vi/0iE1wBnQ7JY/hqdefault.jpg",
  "Emergency": "https://i.ytimg.com/vi/hnwJMWsU8tg/hqdefault.jpg",
  "Police": "https://i.ytimg.com/vi/NmPpZgrECW0/hqdefault.jpg",
  "Ambulance": "https://i.ytimg.com/vi/eSiRWk0b_og/hqdefault.jpg",
  "Fire": "https://i.ytimg.com/vi/Bw5ArWRzpAY/hqdefault.jpg",
  "Danger": "https://i.ytimg.com/vi/YFrtVUeFoe4/hqdefault.jpg",
  "Mother": "https://i.ytimg.com/vi/1sZ4BSOC8nc/hqdefault.jpg",
  "Father": "https://i.ytimg.com/vi/iFW5Yv8aqcw/hqdefault.jpg",
  "Brother": "https://i.ytimg.com/vi/zEhEGpPHGLE/hqdefault.jpg",
  "Sister": "https://i.ytimg.com/vi/YCnpEJTrtb4/hqdefault.jpg",
  "Friend": "https://i.ytimg.com/vi/T8g7H3Ie5YU/hqdefault.jpg",
  "Home": "https://i.ytimg.com/vi/CW7GMWIBuvg/hqdefault.jpg",
  "School": "https://i.ytimg.com/vi/OvDIlDiFmnU/hqdefault.jpg",
  "Teacher": "https://i.ytimg.com/vi/tcHUMXaIuw0/hqdefault.jpg",
  "Student": "https://i.ytimg.com/vi/Y66DFt19PyE/hqdefault.jpg",
  "Book": "https://i.ytimg.com/vi/iCZL3lk119A/hqdefault.jpg",
  "Doctor": "https://i.ytimg.com/vi/gh-j3RfTA4M/hqdefault.jpg",
  "Medicine": "https://i.ytimg.com/vi/YQ-O-pVHqcE/hqdefault.jpg",
  "Pain": "https://i.ytimg.com/vi/B71wV1k7n4M/hqdefault.jpg",
  "Walk": "https://i.ytimg.com/vi/dnsRlHbxskg/hqdefault.jpg",
  "Stop": "https://i.ytimg.com/vi/Vl5FZxkx3IQ/hqdefault.jpg",
  "Left": "https://i.ytimg.com/vi/CpYIKn7qaIY/hqdefault.jpg",
  "Right": "https://i.ytimg.com/vi/7P9YL1tEnVs/hqdefault.jpg",
  "Good": "https://i.ytimg.com/vi/Ef0Ur3KN16M/hqdefault.jpg",
  "Bad": "https://i.ytimg.com/vi/Wi0iDXiVO3Q/hqdefault.jpg",
  "Happy": "https://i.ytimg.com/vi/p9SdpeHMkZ0/hqdefault.jpg",
  "Sad": "https://i.ytimg.com/vi/-8lsoySXlPg/hqdefault.jpg",
  "Angry": "https://i.ytimg.com/vi/x5VIvDZhXNg/hqdefault.jpg",
  "Love": "https://i.ytimg.com/vi/BjsGSvt1mxA/hqdefault.jpg",
  "Afraid": "https://i.ytimg.com/vi/1wTikbR4vsE/hqdefault.jpg",
  "Tired": "https://i.ytimg.com/vi/r9DiSHym81k/hqdefault.jpg",
  "Eat": "https://i.ytimg.com/vi/t729MGitv94/hqdefault.jpg",
  "1": "https://i.ytimg.com/vi/HWrzrrE8-lY/hqdefault.jpg",
  "2": "https://i.ytimg.com/vi/rK412FrGOxY/hqdefault.jpg",
  "3": "https://i.ytimg.com/vi/MPCAeXe2E0c/hqdefault.jpg",
  "4": "https://i.ytimg.com/vi/Ht6fXw6roFc/hqdefault.jpg"
};

function categoryFor(name: string): SignCategory {
  switch (name) {
    case "Hello":
    case "Hi":
    case "Good Morning":
    case "Good Afternoon":
    case "Good Evening":
    case "Good Night":
    case "Thank You":
    case "Please":
    case "Sorry":
    case "Excuse Me":
    case "Welcome":
    case "Goodbye":
      return "GREETINGS";
    case "Help":
    case "Emergency":
    case "Fire":
    case "Police":
    case "Ambulance":
    case "Accident":
    case "Danger":
    case "Call Family":
      return "EMERGENCY";
    case "Hospital":
    case "Doctor":
    case "Medicine":
    case "Pain":
      return "HEALTH";
    case "Family":
    case "Mother":
    case "Father":
    case "Brother":
    case "Sister":
    case "Friend":
      return "FAMILY";
    case "Water":
    case "Food":
    case "Rice":
    case "Milk":
    case "Coffee":
    case "Tea":
    case "Juice":
    case "Hungry":
    case "Thirsty":
      return "FOOD";
    case "Teacher":
    case "Student":
    case "School":
    case "Book":
    case "Learn":
      return "EDUCATION";
    case "Office":
    case "Work":
      return "WORK";
    case "Bus":
    case "Train":
    case "Ticket":
    case "Airport":
    case "Left":
    case "Right":
    case "Go":
    case "Come":
    case "Walk":
    case "Run":
      return "TRAVEL";
    case "Happy":
    case "Sad":
    case "Angry":
    case "Love":
    case "Good":
    case "Bad":
      return "EMOTIONS";
    case "Today":
    case "Tomorrow":
    case "Yesterday":
    case "Morning":
    case "Night":
    case "Wait":
      return "TIME";
    case "Home":
    case "Bathroom":
    case "Market":
    case "Station":
      return "PLACES";
    case "What":
    case "Where":
    case "When":
    case "Who":
    case "Why":
    case "How":
      return "QUESTIONS";
    case "Dog":
    case "Cat":
    case "Cow":
    case "Bird":
      return "ANIMALS";
    case "Red":
    case "Blue":
    case "Green":
    case "Yellow":
    case "Black":
    case "White":
      return "COLORS";
    case "How are you":
    case "I am fine":
    case "What is your name":
    case "I need water":
    case "I need food":
    case "Please help me":
    case "Where is the bathroom":
      return "COMMON_SENTENCES";
    default:
      return "DAILY_NEEDS";
  }
}

function meaningFor(name: string): string {
  switch (name) {
    case "Help":
      return "A request for immediate assistance.";
    case "Hospital":
      return "A request or reference to a medical facility.";
    case "Medicine":
      return "A reference to required medication.";
    case "Water":
      return "A request or reference to drinking water.";
    case "Food":
      return "A request or reference to something to eat.";
    default:
      return `Communicates the word or phrase “${name}”.`;
  }
}

function examplesFor(name: string): string[] {
  switch (name) {
    case "Help":
      return ["Please help me.", "I need help now."];
    case "Hospital":
      return ["Please take me to the hospital."];
    case "Medicine":
      return ["I need my medicine."];
    case "Water":
      return ["I need water.", "Please give me water."];
    case "Food":
      return ["I need food.", "The food is ready."];
    default:
      return [`Use “${name}” in a conversation.`, `I signed “${name}” clearly.`];
  }
}

function idFor(name: string): string {
  return "ISL-" + name.toUpperCase()
    .replace(/[^A-Z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "");
}

function numberName(number: number): string {
  switch (number) {
    case 0: return "zero";
    case 1: return "one";
    case 2: return "two";
    case 3: return "three";
    case 4: return "four";
    case 5: return "five";
    case 6: return "six";
    case 7: return "seven";
    case 8: return "eight";
    case 9: return "nine";
    case 10: return "ten";
    default: return number.toString();
  }
}

function createCommonSign(name: string, index: number): SignEntry {
  const category = categoryFor(name);
  const id = idFor(name);
  let difficulty: DifficultyLevel = 'BEGINNER';
  if (name.split(' ').length >= 4) {
    difficulty = 'ADVANCED';
  } else if (name.split(' ').length >= 2 || ['HEALTH', 'EMERGENCY'].includes(category)) {
    difficulty = 'INTERMEDIATE';
  }

  const related = commonSigns
    .filter(s => s !== name && categoryFor(s) === category)
    .slice(0, 4)
    .map(idFor);

  return {
    signId: id,
    name: name,
    category: category,
    description: `An ISL gesture used to communicate “${name}” clearly.`,
    meaning: meaningFor(name),
    difficulty: difficulty,
    imageUrl: imageUrlMap[name],
    language: "Indian Sign Language (ISL)",
    keywords: [
      name.toLowerCase(),
      ...name.toLowerCase().split(' '),
      SignCategoryLabels[category].toLowerCase(),
      "isl"
    ].filter((value, idx, self) => self.indexOf(value) === idx),
    animationAsset: `isl/animations/${id.toLowerCase()}.glb`,
    videoAsset: `isl/videos/${id.toLowerCase()}.mp4`,
    imageAsset: `isl/images/${id.toLowerCase()}.webp`,
    exampleSentences: examplesFor(name),
    voicePronunciation: name,
    relatedSignIds: related,
    offlineBundled: index < 45 || ['EMERGENCY', 'GREETINGS'].includes(category)
  };
}

function createAlphabetSign(letter: string): SignEntry {
  const id = `ISL-ALPHA-${letter}`;
  const charCode = letter.charCodeAt(0);
  const prevLetter = String.fromCharCode(charCode - 1);
  const nextLetter = String.fromCharCode(charCode + 1);
  const relatedSignIds = [];
  if (prevLetter >= 'A') relatedSignIds.push(`ISL-ALPHA-${prevLetter}`);
  if (nextLetter <= 'Z') relatedSignIds.push(`ISL-ALPHA-${nextLetter}`);

  return {
    signId: id,
    name: letter,
    category: 'ALPHABET',
    description: `The Indian Sign Language fingerspelling gesture for ${letter}.`,
    meaning: `Represents the letter ${letter} in ISL fingerspelling.`,
    difficulty: 'BEGINNER',
    imageUrl: imageUrlMap[letter],
    language: "Indian Sign Language (ISL)",
    keywords: [letter.toLowerCase(), "alphabet", "letter", "fingerspelling"],
    animationAsset: `isl/alphabet/${letter.toLowerCase()}.glb`,
    videoAsset: `isl/alphabet/${letter.toLowerCase()}.mp4`,
    imageAsset: `isl/alphabet/${letter.toLowerCase()}.webp`,
    exampleSentences: [`${letter} is used while fingerspelling a name.`],
    voicePronunciation: letter,
    relatedSignIds,
    offlineBundled: true
  };
}

function createNumberSign(number: number): SignEntry {
  const id = `ISL-NUM-${number}`;
  let difficulty: DifficultyLevel = 'BEGINNER';
  if (number > 50) {
    difficulty = 'ADVANCED';
  } else if (number > 10) {
    difficulty = 'INTERMEDIATE';
  }

  const relatedSignIds = [];
  if (number - 1 >= 0) relatedSignIds.push(`ISL-NUM-${number - 1}`);
  if (number + 1 <= 100) relatedSignIds.push(`ISL-NUM-${number + 1}`);

  return {
    signId: id,
    name: number.toString(),
    category: 'NUMBERS',
    description: `The Indian Sign Language number gesture for ${number}.`,
    meaning: `Represents the number ${number}.`,
    difficulty,
    imageUrl: imageUrlMap[number.toString()],
    language: "Indian Sign Language (ISL)",
    keywords: [number.toString(), numberName(number), "number", "counting"],
    animationAsset: `isl/numbers/${number}.glb`,
    videoAsset: `isl/numbers/${number}.mp4`,
    imageAsset: `isl/numbers/${number}.webp`,
    exampleSentences: [`The number is ${number}.`],
    voicePronunciation: numberName(number),
    relatedSignIds,
    offlineBundled: number <= 10
  };
}

// Generate the fully populated signs list
export const signsList: SignEntry[] = [];

// 1. Add common signs
commonSigns.forEach((name, index) => {
  signsList.push(createCommonSign(name, index));
});

// 2. Add alphabet signs
for (let charCode = 65; charCode <= 90; charCode++) {
  signsList.push(createAlphabetSign(String.fromCharCode(charCode)));
}

// 3. Add number signs
for (let num = 0; num <= 100; num++) {
  signsList.push(createNumberSign(num));
}

export const signsMap = new Map<string, SignEntry>(
  signsList.map(sign => [sign.signId, sign])
);

export function getSignById(id: string): SignEntry | undefined {
  return signsMap.get(id);
}

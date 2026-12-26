export interface MoodEntry {
  id: number;
  date: string;
  moodScore: number;
  physicalFatigueScore: number;
  mentalFatigueScore: number;
  updatedAt: string;
}

export interface MoodEntryRequest {
  moodScore: number;
  physicalFatigueScore: number;
  mentalFatigueScore: number;
}

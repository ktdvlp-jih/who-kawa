export type SessionInfo = {
  id: number
  status: string
}

export type PhotoMetrics = {
  cuteness: number
  friendliness: number
  adventure: number
  madness: number
  appetite: number
  stressResistance: number
}

export type QuizQuestion = {
  id: number
  text: string
  sortOrder: number
  options: { id: number; text: string; sortOrder: number }[]
}

export type CharacterScore = {
  character: string
  displayName: string
  percent: number
}

export type HappinessScore = {
  label: string
  percent: number
}

export type AnalysisResult = {
  sessionId: number
  primaryCharacter: string
  primaryDisplayName: string
  emoji: string
  similarities: CharacterScore[]
  happiness: HappinessScore[]
  reportText: string
  fortuneText: string
  photoMetrics: PhotoMetrics
}

export type ShareCard = {
  sessionId: number
  primaryCharacter: string
  primaryDisplayName: string
  emoji: string
  tagline: string
  similarities: CharacterScore[]
  shareText: string
}

export interface DiagnosisPattern {
  id: number;
  patternType: string;
  patternName: string;
  description: string;
  evidenceData: string; // JSON string
  severity: 'HIGH' | 'MEDIUM' | 'LOW';
}

export interface DiagnosisResult {
  id: number;
  status: 'PROCESSING' | 'COMPLETED' | 'FAILED';
  typeName: string;
  typeDescription: string | null;
  analysisSummary: string;
  improvementSuggestions: string | null; // JSON string (string[])
  dataPeriodStart: string;
  dataPeriodEnd: string;
  transactionCount: number;
  createdAt: string;
  patterns: DiagnosisPattern[];
}

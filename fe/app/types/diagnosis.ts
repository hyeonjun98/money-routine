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
  typeDescription: string;
  analysisSummary: string;
  improvementSuggestions: string; // JSON string (string[])
  dataPeriodStart: string;
  dataPeriodEnd: string;
  transactionCount: number;
  createdAt: string;
  patterns: DiagnosisPattern[];
}

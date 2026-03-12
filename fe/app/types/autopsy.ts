export interface AutopsyReport {
  id: number;
  status: 'PROCESSING' | 'COMPLETED' | 'FAILED';
  targetYear: number;
  targetMonth: number;
  totalSpent: number;
  transactionCount: number;
  prevMonthSpent: number | null;
  caseSummary: string | null;
  suspectProfiles: string | null; // JSON string
  timelineData: string | null;   // JSON string
  evidenceAnalysis: string | null; // JSON string
  investigationResult: string | null;
  verdict: string | null;
  createdAt: string;
}

// 파싱된 구조
export interface SuspectProfile {
  categoryId: string;
  categoryName: string;
  amount: number;
  percent: number;
  count: number;
}

export interface TimelineEntry {
  date: string;
  amount: number;
  count: number;
}

export interface EvidenceAnalysis {
  timeSlots: Record<string, number>;
  weekdayAmount: number;
  weekendAmount: number;
  topSpending: {
    merchant: string;
    amount: number;
    date: string;
    category: string;
  }[];
}

export interface CategorySummary {
  categoryId: string;
  categoryName: string;
  amount: number;
  count: number;
  percent: number;
  prevMonthAmount: number;
  changePercent: number;
}

export interface TopCategory {
  categoryName: string;
  amount: number;
  percent: number;
}

export interface DashboardSummary {
  month: string;
  totalSpent: number;
  prevMonthSpent: number;
  changePercent: number;
  transactionCount: number;
  topCategory: TopCategory | null;
  categorySummary: CategorySummary[];
}

export interface TransactionItem {
  id: number;
  transactionDate: string;
  transactionTime: string | null;
  merchantName: string;
  categoryId: string | null;
  amount: number;
  sourceType: 'CARD' | 'ACCOUNT';
  sourceId: string;
  transactionType: string;
  discountAmount: number | null;
}

export interface Pagination {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface DashboardTransactions {
  transactions: TransactionItem[];
  pagination: Pagination;
}

export interface MonthlyTrend {
  month: string;
  totalSpent: number;
  transactionCount: number;
}

export interface DashboardTrends {
  trends: MonthlyTrend[];
}

export interface DailySpending {
  date: string;
  totalSpent: number;
  transactionCount: number;
}

export interface HourlySpending {
  hour: number;
  amount: number;
  count: number;
}

export interface DashboardDailyResponseDto {
  daily: DailySpending[];
}

export interface DashboardHourlyResponseDto {
  hourly: HourlySpending[];
}

export interface SyncRequest {
  startDate: string;
  endDate: string;
}

export interface SyncResponse {
  syncedTransactions: number;
  newTransactions: number;
  syncedAt: string;
}

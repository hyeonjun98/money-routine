import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '@/app/api/endpoints/dashboard';

export function useDashboardSummary(month: string) {
  return useQuery({
    queryKey: ['dashboard', 'summary', month],
    queryFn: () => dashboardApi.getSummary(month),
    enabled: !!month,
  });
}

export function useDashboardTransactions(
  month: string,
  category: string,
  page: number,
  size: number
) {
  return useQuery({
    queryKey: ['dashboard', 'transactions', month, category, page, size],
    queryFn: () => dashboardApi.getTransactions(month, category, page, size),
    enabled: !!month,
  });
}

export function useDashboardTrends(months = 6) {
  return useQuery({
    queryKey: ['dashboard', 'trends', months],
    queryFn: () => dashboardApi.getTrends(months),
  });
}

export function useDashboardHourly(month: string) {
  return useQuery({
    queryKey: ['dashboard', 'hourly', month],
    queryFn: () => dashboardApi.getHourly(month),
    enabled: !!month,
  });
}

import apiClient from '../client';
import type {
  DashboardSummary,
  DashboardTransactions,
  DashboardTrends,
  DashboardDailyResponseDto,
  DashboardHourlyResponseDto,
} from '@/app/types/dashboard';

export const dashboardApi = {
  getSummary: async (month: string): Promise<DashboardSummary> => {
    const res = await apiClient.get('/api/v1/dashboard/summary', { params: { month } });
    return res.data.data;
  },

  getTransactions: async (
    month: string,
    category = 'all',
    page = 1,
    size = 20
  ): Promise<DashboardTransactions> => {
    const res = await apiClient.get('/api/v1/dashboard/transactions', {
      params: { month, category, page, size },
    });
    return res.data.data;
  },

  getTrends: async (months = 6): Promise<DashboardTrends> => {
    const res = await apiClient.get('/api/v1/dashboard/trends', { params: { months } });
    return res.data.data;
  },

  getDaily: async (month: string): Promise<DashboardDailyResponseDto> => {
    const res = await apiClient.get('/api/v1/dashboard/daily', { params: { month } });
    return res.data.data;
  },

  getHourly: async (month: string): Promise<DashboardHourlyResponseDto> => {
    const res = await apiClient.get('/api/v1/dashboard/hourly', { params: { month } });
    return res.data.data;
  },
};

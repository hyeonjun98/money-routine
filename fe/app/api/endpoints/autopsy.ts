import apiClient from '../client';
import type { AutopsyReport } from '@/app/types/autopsy';

export const autopsyApi = {
  create: async (month: string): Promise<AutopsyReport> => {
    const res = await apiClient.post('/api/v1/autopsy', null, { params: { month } });
    return res.data.data;
  },

  getList: async (): Promise<AutopsyReport[]> => {
    const res = await apiClient.get('/api/v1/autopsy/list');
    return res.data.data;
  },

  getReport: async (year: number, month: number): Promise<AutopsyReport> => {
    const res = await apiClient.get(`/api/v1/autopsy/${year}/${month}`);
    return res.data.data;
  },
};

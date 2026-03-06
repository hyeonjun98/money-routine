import apiClient from '../client';
import type { DiagnosisResult } from '@/app/types/diagnosis';

export const diagnosisApi = {
  diagnose: async (): Promise<DiagnosisResult> => {
    const res = await apiClient.post('/api/v1/diagnosis');
    return res.data.data;
  },

  getLatest: async (): Promise<DiagnosisResult> => {
    const res = await apiClient.get('/api/v1/diagnosis/latest');
    return res.data.data;
  },

  getHistory: async (): Promise<DiagnosisResult[]> => {
    const res = await apiClient.get('/api/v1/diagnosis/history');
    return res.data.data;
  },
};

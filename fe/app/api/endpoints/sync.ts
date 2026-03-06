import apiClient from '../client';
import type { SyncRequest, SyncResponse } from '@/app/types/dashboard';

export const syncApi = {
  sync: async (data: SyncRequest): Promise<SyncResponse> => {
    const res = await apiClient.post('/api/v1/sync', data);
    return res.data.data;
  },
};

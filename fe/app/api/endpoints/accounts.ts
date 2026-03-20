import apiClient from '../client';
import type { Account } from '@/app/types/account';

export const accountsApi = {
  getAccounts: async (): Promise<Account[]> => {
    const res = await apiClient.get('/api/v1/accounts');
    return res.data.data;
  },
};

import apiClient from '../client';
import type { Account, AvailableAccount } from '@/app/types/account';

export const accountsApi = {
  getAccounts: async (): Promise<Account[]> => {
    const res = await apiClient.get('/api/v1/accounts');
    return res.data.data;
  },

  getAvailable: async (): Promise<AvailableAccount[]> => {
    const res = await apiClient.get('/api/v1/accounts/available');
    return res.data.data;
  },

  link: async (accountNo: string): Promise<Account> => {
    const res = await apiClient.post('/api/v1/accounts/link', { accountNo });
    return res.data.data;
  },
};

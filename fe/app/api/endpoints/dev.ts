import apiClient from '../client';

export interface SeedResponse {
  accountNo: string;
  cardNo: string;
  transactionsCreated: number;
  message: string;
}

export const devApi = {
  seed: async (): Promise<SeedResponse> => {
    const res = await apiClient.post('/api/v1/dev/seed');
    return res.data.data;
  },
};

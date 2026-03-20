import apiClient from '../client';
import type { Card } from '@/app/types/card';

export const cardsApi = {
  getCards: async (): Promise<Card[]> => {
    const res = await apiClient.get('/api/v1/cards');
    return res.data.data;
  },
};

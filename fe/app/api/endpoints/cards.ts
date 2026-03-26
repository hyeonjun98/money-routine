import apiClient from '../client';
import type { Card, AvailableCard } from '@/app/types/card';

export const cardsApi = {
  getCards: async (): Promise<Card[]> => {
    const res = await apiClient.get('/api/v1/cards');
    return res.data.data;
  },

  getAvailable: async (): Promise<AvailableCard[]> => {
    const res = await apiClient.get('/api/v1/cards/available');
    return res.data.data;
  },

  link: async (cardNo: string): Promise<Card> => {
    const res = await apiClient.post('/api/v1/cards/link', { cardNo });
    return res.data.data;
  },
};

import { useQuery } from '@tanstack/react-query';
import { cardsApi } from '@/app/api/endpoints/cards';

export function useCards() {
  return useQuery({
    queryKey: ['cards'],
    queryFn: () => cardsApi.getCards(),
  });
}

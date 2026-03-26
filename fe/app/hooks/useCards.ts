import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { cardsApi } from '@/app/api/endpoints/cards';

export function useCards() {
  return useQuery({
    queryKey: ['cards'],
    queryFn: () => cardsApi.getCards(),
  });
}

export function useAvailableCards(enabled: boolean) {
  return useQuery({
    queryKey: ['cards-available'],
    queryFn: () => cardsApi.getAvailable(),
    enabled,
  });
}

export function useLinkCard() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (cardNo: string) => cardsApi.link(cardNo),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['cards'] });
      queryClient.invalidateQueries({ queryKey: ['cards-available'] });
    },
  });
}

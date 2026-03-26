import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { accountsApi } from '@/app/api/endpoints/accounts';

export function useAccounts() {
  return useQuery({
    queryKey: ['accounts'],
    queryFn: () => accountsApi.getAccounts(),
  });
}

export function useAvailableAccounts(enabled: boolean) {
  return useQuery({
    queryKey: ['accounts-available'],
    queryFn: () => accountsApi.getAvailable(),
    enabled,
  });
}

export function useLinkAccount() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (accountNo: string) => accountsApi.link(accountNo),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['accounts'] });
      queryClient.invalidateQueries({ queryKey: ['accounts-available'] });
    },
  });
}

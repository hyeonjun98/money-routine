import { useQuery } from '@tanstack/react-query';
import { accountsApi } from '@/app/api/endpoints/accounts';

export function useAccounts() {
  return useQuery({
    queryKey: ['accounts'],
    queryFn: () => accountsApi.getAccounts(),
  });
}

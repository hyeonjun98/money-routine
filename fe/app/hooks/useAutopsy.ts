import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { autopsyApi } from '@/app/api/endpoints/autopsy';

export function useAutopsyList() {
  return useQuery({
    queryKey: ['autopsy', 'list'],
    queryFn: () => autopsyApi.getList(),
  });
}

export function useAutopsyReport(year: number, month: number) {
  return useQuery({
    queryKey: ['autopsy', year, month],
    queryFn: () => autopsyApi.getReport(year, month),
    enabled: !!year && !!month,
    retry: false,
  });
}

export function useCreateAutopsy() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (month: string) => autopsyApi.create(month),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['autopsy'] });
    },
  });
}

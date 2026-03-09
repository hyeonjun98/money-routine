import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { diagnosisApi } from '@/app/api/endpoints/diagnosis';

export function useDiagnosisLatest() {
  return useQuery({
    queryKey: ['diagnosis', 'latest'],
    queryFn: () => diagnosisApi.getLatest(),
    retry: false,
  });
}

export function useDiagnosisHistory() {
  return useQuery({
    queryKey: ['diagnosis', 'history'],
    queryFn: () => diagnosisApi.getHistory(),
  });
}

export function useDiagnose() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => diagnosisApi.diagnose(),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['diagnosis'] });
    },
  });
}

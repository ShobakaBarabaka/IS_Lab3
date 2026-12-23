import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from './client'
import type { CacheStats } from './types'

const KEY = ['admin', 'cache-stats']

export function useCacheStats(enabled: boolean) {
    return useQuery({
        queryKey: KEY,
        queryFn: () => api.get<CacheStats>('/api/admin/cache-stats'),
        enabled,
        refetchInterval: 3000,
    })
}

export function useToggleCacheStats() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: (enabled: boolean) =>
            api.post<CacheStats>(`/api/admin/cache-stats?enabled=${enabled}`),
        onSuccess: data => queryClient.setQueryData(KEY, data),
    })
}
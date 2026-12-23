import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from './client'
import type { AttackLevelGroup, Creature, DestroyElfCitiesResult } from './types'
import { scheduleInvalidate } from '../realtime/invalidation'

export function useAttackGroups(enabled: boolean) {
    return useQuery({
        queryKey: ['special', 'groups'],
        queryFn: () => api.get<AttackLevelGroup[]>('/api/special/group-by-attack-level'),
        enabled,
    })
}

export function useRingCount(ringId: number | null) {
    return useQuery({
        queryKey: ['special', 'count', ringId],
        queryFn: () => api.get<{ count: number }>(`/api/special/count-by-ring?ringId=${ringId}`),
        enabled: ringId !== null,
    })
}

export function useNameSearch(substring: string | null) {
    return useQuery({
        queryKey: ['special', 'search', substring],
        queryFn: () =>
            api.get<Creature[]>(
                `/api/special/search-by-name?substring=${encodeURIComponent(substring ?? '')}`,
            ),
        enabled: substring !== null,
    })
}

function useInvalidateAll() {
    const queryClient = useQueryClient()
    return () => scheduleInvalidate(queryClient, ['creature', 'city', 'special'])
}

export function useSwapRings() {
    const invalidate = useInvalidateAll()
    return useMutation({
        mutationFn: (body: { firstId: number; secondId: number }) =>
            api.post<Creature[]>('/api/special/swap-rings', body),
        onSuccess: () => invalidate(),
    })
}

export function useDestroyElfCities() {
    const invalidate = useInvalidateAll()
    return useMutation({
        mutationFn: () => api.post<DestroyElfCitiesResult>('/api/special/destroy-elf-cities'),
        onSuccess: () => invalidate(),
    })
}
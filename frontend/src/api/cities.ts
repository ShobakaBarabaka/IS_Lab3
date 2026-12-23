import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from './client'
import type { City, CityRequest } from './types'
import { scheduleInvalidate } from '../realtime/invalidation'

export function useCities() {
    return useQuery({
        queryKey: ['city', 'list'],
        queryFn: () => api.get<City[]>('/api/cities'),
    })
}

export function useCity(id: number | null) {
    return useQuery({
        queryKey: ['city', 'detail', id],
        queryFn: () => api.get<City>(`/api/cities/${id}`),
        enabled: id !== null,
        gcTime: 0,
    })
}

function useInvalidateCities() {
    const queryClient = useQueryClient()
    return () => scheduleInvalidate(queryClient, ['city', 'creature', 'special'])
}

export function useSaveCity(id: number | null) {
    const invalidate = useInvalidateCities()
    return useMutation({
        mutationFn: (body: CityRequest) =>
            id === null
                ? api.post<City>('/api/cities', body)
                : api.put<City>(`/api/cities/${id}`, body),
        onSuccess: () => invalidate(),
    })
}

export function useDeleteCity() {
    const invalidate = useInvalidateCities()
    return useMutation({
        mutationFn: ({ id, replaceWith }: { id: number; replaceWith?: number }) =>
            api.del(`/api/cities/${id}${replaceWith !== undefined ? `?replaceWith=${replaceWith}` : ''}`),
        onSuccess: () => invalidate(),
    })
}
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from './client'
import type { Ring, RingRequest } from './types'
import { scheduleInvalidate } from '../realtime/invalidation'

export function useRings() {
    return useQuery({
        queryKey: ['ring', 'list'],
        queryFn: () => api.get<Ring[]>('/api/rings'),
    })
}

export function useRing(id: number | null) {
    return useQuery({
        queryKey: ['ring', 'detail', id],
        queryFn: () => api.get<Ring>(`/api/rings/${id}`),
        enabled: id !== null,
        gcTime: 0,
    })
}

function useInvalidateRings() {
    const queryClient = useQueryClient()
    return () => scheduleInvalidate(queryClient, ['ring', 'creature', 'special'])
}

export function useSaveRing(id: number | null) {
    const invalidate = useInvalidateRings()
    return useMutation({
        mutationFn: (body: RingRequest) =>
            id === null
                ? api.post<Ring>('/api/rings', body)
                : api.put<Ring>(`/api/rings/${id}`, body),
        onSuccess: () => invalidate(),
    })
}

export function useDeleteRing() {
    const invalidate = useInvalidateRings()
    return useMutation({
        mutationFn: ({ id, replaceWith }: { id: number; replaceWith?: number }) =>
            api.del(`/api/rings/${id}${replaceWith !== undefined ? `?replaceWith=${replaceWith}` : ''}`),
        onSuccess: () => invalidate(),
    })
}
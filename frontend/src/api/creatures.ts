import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from './client'
import type { Creature, CreatureRequest, CreatureType, PageResponse } from './types'
import { scheduleInvalidate } from '../realtime/invalidation'

export interface CreatureFilter {
    name: string
    creatureType: CreatureType | ''
    creatureLocationName: string
    ringName: string
}

export const EMPTY_FILTER: CreatureFilter = {
    name: '',
    creatureType: '',
    creatureLocationName: '',
    ringName: '',
}

export type SortDirection = 'asc' | 'desc'

export interface CreatureListQuery {
    page: number
    size: number
    sortBy: string
    direction: SortDirection
    filter: CreatureFilter
}

function fetchCreatures(q: CreatureListQuery) {
    const params = new URLSearchParams({
        page: String(q.page),
        size: String(q.size),
        sortBy: q.sortBy,
        direction: q.direction,
    })
    for (const [key, value] of Object.entries(q.filter)) {
        if (value) params.set(key, value)
    }
    return api.get<PageResponse<Creature>>(`/api/creatures?${params}`)
}

export function useCreatures(query: CreatureListQuery) {
    return useQuery({
        queryKey: ['creature', 'list', query],
        queryFn: () => fetchCreatures(query),
        placeholderData: keepPreviousData,
    })
}

export function useCreature(id: number | null) {
    return useQuery({
        queryKey: ['creature', 'detail', id],
        queryFn: () => api.get<Creature>(`/api/creatures/${id}`),
        enabled: id !== null,
        gcTime: 0,
    })
}

function useInvalidateCreatures() {
    const queryClient = useQueryClient()
    return () => scheduleInvalidate(queryClient, ['creature', 'special'])
}

/** id === null: создание (POST), иначе изменение (PUT). */
export function useSaveCreature(id: number | null) {
    const invalidate = useInvalidateCreatures()
    return useMutation({
        mutationFn: (body: CreatureRequest) =>
            id === null
                ? api.post<Creature>('/api/creatures', body)
                : api.put<Creature>(`/api/creatures/${id}`, body),
        onSuccess: () => invalidate(),
    })
}

export function useDeleteCreature() {
    const invalidate = useInvalidateCreatures()
    return useMutation({
        mutationFn: (id: number) => api.del(`/api/creatures/${id}`),
        onSuccess: () => invalidate(),
    })
}
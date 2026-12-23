import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ApiError, api } from './client'
import type { CurrentUser } from './types'

export interface Credentials {
    username: string
    password: string
}

const ME_KEY = ['auth', 'me']

export function useCurrentUser() {
    return useQuery({
        queryKey: ME_KEY,
        queryFn: async (): Promise<CurrentUser | null> => {
            try {
                return await api.get<CurrentUser>('/api/auth/me')
            } catch (e) {
                if (e instanceof ApiError && e.status === 401) return null // не вошли
                throw e
            }
        },
        staleTime: 5 * 60 * 1000,
    })
}

export function useLogin() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async (c: Credentials) => {
            await api.postForm('/api/auth/login', { username: c.username, password: c.password })
            return api.get<CurrentUser>('/api/auth/me')
        },
        onSuccess: user => queryClient.setQueryData(ME_KEY, user),
    })
}

export function useRegister() {
    return useMutation({
        mutationFn: (c: Credentials) => api.post<CurrentUser>('/api/auth/register', c),
    })
}

export function useLogout() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: () => api.post<void>('/api/auth/logout'),
        onSettled: () => {
            // данные прошлого пользователя убираем из кэша, чтобы следующий их не увидел
            queryClient.removeQueries({ predicate: q => q.queryKey[0] !== 'auth' })
            queryClient.setQueryData(ME_KEY, null)
        },
    })
}
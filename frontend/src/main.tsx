import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import App from './App'
import './index.css'
import ToastProvider from './toast/ToastProvider'
import { MutationCache, QueryCache, QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ApiError } from './api/client'
import { isLive } from './realtime/connection'

function handleUnauthorized(error: unknown) {
    if (error instanceof ApiError && error.status === 401) {
        queryClient.setQueryData(['auth', 'me'], null)
    }
}

const queryClient: QueryClient = new QueryClient({
    queryCache: new QueryCache({ onError: handleUnauthorized }),
    mutationCache: new MutationCache({ onError: handleUnauthorized }),
    defaultOptions: {
        queries: {
            retry: false,
            refetchOnWindowFocus: false,
            staleTime: () => (isLive() ? Infinity : 0),
            gcTime: 30 * 60 * 1000,
        },
    },
})

createRoot(document.getElementById('root')!).render(
    <StrictMode>
        <QueryClientProvider client={queryClient}>
            <ToastProvider>
                <HashRouter>
                    <App />
                </HashRouter>
            </ToastProvider>
        </QueryClientProvider>
    </StrictMode>,
)
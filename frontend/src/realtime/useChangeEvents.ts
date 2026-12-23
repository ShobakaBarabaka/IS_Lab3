import { useEffect, useState } from 'react'
import { Client } from '@stomp/stompjs'
import { useQueryClient } from '@tanstack/react-query'
import type { ChangeEvent } from '../api/types'
import { setLive } from './connection'
import { scheduleInvalidate } from './invalidation'

export function useChangeEvents(enabled: boolean) {
    const queryClient = useQueryClient()
    const [connected, setConnected] = useState(false)

    useEffect(() => {
        if (!enabled) return


        const wsUrl = new URL('ws', location.href)
        wsUrl.protocol = wsUrl.protocol === 'https:' ? 'wss:' : 'ws:'

        const client = new Client({
            brokerURL: wsUrl.toString(),
            reconnectDelay: 3000,
            onConnect: () => {
                setLive(true)
                setConnected(true)
                void queryClient.invalidateQueries()
                client.subscribe('/topic/changes', msg => {
                    const event: ChangeEvent = JSON.parse(msg.body)
                    const keys = [event.entity, 'special']
                    if (event.entity === 'ring' || event.entity === 'city') keys.push('creature')
                    scheduleInvalidate(queryClient, keys)
                })
            },
            onWebSocketClose: () => {
                setLive(false)
                setConnected(false)
            },
        })
        client.activate()
        return () => {
            setLive(false)
            void client.deactivate()
        }
    }, [enabled, queryClient])

    return enabled && connected
}
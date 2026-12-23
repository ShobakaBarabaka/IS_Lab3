import type { KeyboardEvent } from 'react'

const FLOAT = ['e', 'E', '+']
const INT = ['.', ',', 'e', 'E', '+']

export const POSITIVE_FLOAT = [...FLOAT, '-']
export const POSITIVE_INT = [...INT, '-']
export const SIGNED_INT = INT

export const blockKeys = (chars: string[]) => (e: KeyboardEvent<HTMLInputElement>) => {
    if (chars.includes(e.key)) e.preventDefault()
}
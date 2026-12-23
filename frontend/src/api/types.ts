export type CreatureType = 'HOBBIT' | 'ELF' | 'HUMAN' | 'GOLLUM'

export interface Coordinates { x: number; y: number }

export interface Ring { id: number; name: string; weight: number; version: number }

export interface City {
    id: number
    name: string
    area: number
    population: number
    establishmentDate: string | null
    governor: CreatureType
    capital: boolean
    populationDensity: number | null
    version: number
}

export interface Creature {
    id: number
    name: string
    coordinates: Coordinates
    creationDate: string
    age: number | null
    creatureType: CreatureType
    creatureLocation: City | null
    attackLevel: number
    defenseLevel: number
    ring: Ring | null
    version: number
}

export interface PageResponse<T> {
    content: T[]
    page: number
    size: number
    totalElements: number
    totalPages: number
}

export interface ChangeEvent {
    entity: 'creature' | 'ring' | 'city' | 'import'
    type: 'CREATED' | 'UPDATED' | 'DELETED'
    id: number | null
}

export const CREATURE_TYPES: CreatureType[] = ['HOBBIT', 'ELF', 'HUMAN', 'GOLLUM']

export interface CreatureRequest {
    name: string
    coordinates: Coordinates
    age: number | null
    creatureType: CreatureType
    creatureLocationId: number | null
    attackLevel: number
    defenseLevel: number
    ringId: number | null
    version?: number | null
}

export interface RingRequest {
    name: string
    weight: number
    version?: number | null
}

export interface CityRequest {
    name: string
    area: number
    population: number
    establishmentDate: string | null
    governor: CreatureType
    capital: boolean
    populationDensity: number | null
    version?: number | null
}


export interface AttackLevelGroup {
    attackLevel: number
    count: number
}

export interface DestroyElfCitiesResult {
    citiesDeleted: number
    creaturesAffected: number
}

export type Role = 'USER' | 'ADMIN'

export interface CurrentUser {
    id: number
    username: string
    role: Role
}

export type ImportStatus = 'IN_PROGRESS' | 'SUCCESS' | 'FAILED'

export interface ImportOperation {
    id: number
    status: ImportStatus
    username: string
    importedCount: number | null
    fileName: string | null
    startedAt: string
    finishedAt: string | null
    errorMessage: string | null
    fileState: FileState
}

export interface ImportError {
    row: number
    field: string
    message: string
}

export interface ImportResult {
    operationId: number
    importedCount: number
}


export type FileState = 'NONE' | 'PENDING' | 'STORED'


export interface CacheRegionStats {
    hits: number
    misses: number
    puts: number
}

export interface CacheStats {
    enabled: boolean
    hits: number
    misses: number
    puts: number
    hitRatio: number
    regions: Record<string, CacheRegionStats>
}
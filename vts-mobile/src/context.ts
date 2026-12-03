import { createContext, useContext } from 'react'
import { Config, Row, Session } from './api'
export type Screen = { name: string; params: Row }
export interface AppState {
    screen: Screen
    go: (name: string, params?: Row) => void
    home: (name: string) => void
    back: () => void
    session: Session | null
    profile: Row
    account: Row
    config: Config
    locale: string
    switchAccount: (id: string) => Promise<void>
    refresh: () => Promise<Row>
    setLanguage: (l: string) => Promise<void>
}
export const Runtime = createContext<AppState>(null!)
export const useApp = () => useContext(Runtime)

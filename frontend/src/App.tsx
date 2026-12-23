import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import { useCurrentUser, useLogout } from './api/auth'
import CitiesPage from './pages/CitiesPage'
import CreaturesPage from './pages/CreaturesPage'
import LoginPage from './pages/LoginPage'
import RingsPage from './pages/RingsPage'
import SpecialPage from './pages/special/SpecialPage'
import { useChangeEvents } from './realtime/useChangeEvents'
import ImportPage from './pages/ImportPage'

const MENU = [
    { to: '/creatures', label: 'Существа' },
    { to: '/cities', label: 'Города' },
    { to: '/rings', label: 'Кольца' },
    { to: '/special', label: 'Спецоперации' },
    { to: '/import', label: 'Импорт' },
]

export default function App() {
    const me = useCurrentUser()
    const logout = useLogout()
    const connected = useChangeEvents(Boolean(me.data))

    if (me.isPending) {
        return <p className="muted" style={{ padding: 20 }}>Загрузка…</p>
    }
    if (me.error) {
        return (
            <main>
                <div className="banner error">{me.error.message}</div>
                <button type="button" onClick={() => void me.refetch()}>Повторить</button>
            </main>
        )
    }
    if (!me.data) {
        return <LoginPage />
    }

    const user = me.data
    return (
        <>
            <header className="topbar">
                <h1>Существа Средиземья</h1>
                <nav>
                    {MENU.map(item => (
                        <NavLink key={item.to} to={item.to} className={({ isActive }) => (isActive ? 'active' : '')}>
                            {item.label}
                        </NavLink>
                    ))}
                </nav>
                <span className="user">
          {user.username} <small>({user.role === 'ADMIN' ? 'администратор' : 'пользователь'})</small>
        </span>
                <button type="button" className="secondary" onClick={() => logout.mutate()}>Выйти</button>
                <span
                    className={`ws-status ${connected ? 'on' : 'off'}`}
                    title={connected ? 'Синхронизация: подключено' : 'Синхронизация: нет соединения'}
                >
          ●
        </span>
            </header>

            <main>
                <Routes>
                    <Route path="/" element={<Navigate to="/creatures" replace />} />
                    <Route path="/creatures" element={<CreaturesPage />} />
                    <Route path="/cities" element={<CitiesPage />} />
                    <Route path="/rings" element={<RingsPage />} />
                    <Route path="/special" element={<SpecialPage />} />
                    <Route path="/import" element={<ImportPage />} />
                </Routes>
            </main>
        </>
    )
}
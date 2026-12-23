import { useState, type FormEvent } from 'react'
import { useLogin, useRegister } from '../api/auth'
import { ApiError } from '../api/client'
import Field from '../components/Field'
import { useToast } from '../toast/context'

type Mode = 'login' | 'register'
interface Errors {
    username?: string
    password?: string
}

export default function LoginPage() {
    const toast = useToast()
    const login = useLogin()
    const register = useRegister()

    const [mode, setMode] = useState<Mode>('login')
    const [username, setUsername] = useState('')
    const [password, setPassword] = useState('')
    const [errors, setErrors] = useState<Errors>({})
    const [banner, setBanner] = useState<string | null>(null)

    const pending = login.isPending || register.isPending

    function switchMode(next: Mode) {
        setMode(next)
        setErrors({})
        setBanner(null)
    }

    function validate(): Errors {
        const e: Errors = {}
        if (!username.trim()) e.username = 'Введите имя пользователя'
        else if (mode === 'register') {
            if (username.length < 3 || username.length > 50) e.username = 'Имя пользователя: от 3 до 50 символов'
            else if (!/^[A-Za-z0-9_.-]+$/.test(username)) {
                e.username = 'Допустимы латинские буквы, цифры, точка, дефис и подчёркивание'
            }
        }
        if (!password) e.password = 'Введите пароль'
        else if (mode === 'register' && (password.length < 4 || password.length > 72)) {
            e.password = 'Пароль: от 4 до 72 символов'
        }
        return e
    }

    async function submit(e: FormEvent) {
        e.preventDefault()
        setBanner(null)

        const found = validate()
        setErrors(found)
        if (Object.keys(found).length > 0) return

        const credentials = { username: username.trim(), password }
        try {
            if (mode === 'register') {
                await register.mutateAsync(credentials)
                toast('Аккаунт создан', 'success')
            }
            await login.mutateAsync(credentials) // после успеха App сам покажет основной экран
        } catch (err) {
            if (err instanceof ApiError && (err.fieldErrors.username || err.fieldErrors.password)) {
                setErrors({ username: err.fieldErrors.username, password: err.fieldErrors.password })
            } else {
                setBanner(err instanceof Error ? err.message : 'Не удалось выполнить вход')
            }
        }
    }

    return (
        <div className="login">
            <h1>{mode === 'login' ? 'Вход в систему' : 'Регистрация'}</h1>

            <form noValidate onSubmit={submit}>
                {banner && <div className="banner error">{banner}</div>}

                <Field label="Имя пользователя" error={errors.username}>
                    <input
                        type="text"
                        autoComplete="username"
                        autoFocus
                        value={username}
                        onChange={e => setUsername(e.target.value)}
                    />
                </Field>
                <Field label="Пароль" error={errors.password}>
                    <input
                        type="password"
                        autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
                        value={password}
                        onChange={e => setPassword(e.target.value)}
                    />
                </Field>

                <button type="submit" className="primary" disabled={pending}>
                    {mode === 'login' ? 'Войти' : 'Зарегистрироваться'}
                </button>
            </form>

            <p className="switch">
                {mode === 'login' ? 'Нет аккаунта? ' : 'Уже есть аккаунт? '}
                <button
                    type="button"
                    className="link"
                    onClick={() => switchMode(mode === 'login' ? 'register' : 'login')}
                >
                    {mode === 'login' ? 'Зарегистрироваться' : 'Войти'}
                </button>
            </p>
        </div>
    )
}
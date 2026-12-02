import { createContext, useContext, useState } from 'react'
import api from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => {
    const salvo = localStorage.getItem('usuario')
    return salvo ? JSON.parse(salvo) : null
  })

  async function login(loginInformado, senha) {
    const { data } = await api.post('/auth/login', { login: loginInformado, senha })
    localStorage.setItem('token', data.token)
    const u = { id: data.id, nome: data.nome, perfil: data.perfil }
    localStorage.setItem('usuario', JSON.stringify(u))
    setUsuario(u)
    return u
  }

  function logout() {
    localStorage.removeItem('token')
    localStorage.removeItem('usuario')
    setUsuario(null)
  }

  return <AuthContext.Provider value={{ usuario, login, logout }}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)

export const rotaDoPerfil = (perfil) =>
  ({ SECRETARIA: '/secretaria', ALUNO: '/aluno', PROFESSOR: '/professor' })[perfil] || '/login'

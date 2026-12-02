import { Navigate, Route, Routes } from 'react-router-dom'
import { rotaDoPerfil, useAuth } from './context/AuthContext.jsx'
import Layout from './components/Layout.jsx'
import Login from './pages/Login.jsx'
import Secretaria from './pages/Secretaria.jsx'
import Aluno from './pages/Aluno.jsx'
import Professor from './pages/Professor.jsx'

function Protegida({ perfil, children }) {
  const { usuario } = useAuth()
  if (!usuario) return <Navigate to="/login" replace />
  if (usuario.perfil !== perfil) return <Navigate to={rotaDoPerfil(usuario.perfil)} replace />
  return <Layout>{children}</Layout>
}

export default function App() {
  const { usuario } = useAuth()
  return (
    <Routes>
      <Route path="/login" element={usuario ? <Navigate to={rotaDoPerfil(usuario.perfil)} replace /> : <Login />} />
      <Route path="/secretaria" element={<Protegida perfil="SECRETARIA"><Secretaria /></Protegida>} />
      <Route path="/aluno" element={<Protegida perfil="ALUNO"><Aluno /></Protegida>} />
      <Route path="/professor" element={<Protegida perfil="PROFESSOR"><Professor /></Protegida>} />
      <Route path="*" element={<Navigate to={usuario ? rotaDoPerfil(usuario.perfil) : '/login'} replace />} />
    </Routes>
  )
}

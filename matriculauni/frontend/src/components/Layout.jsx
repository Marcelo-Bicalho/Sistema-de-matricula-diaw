import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

const ROTULO = { SECRETARIA: 'Secretaria', ALUNO: 'Aluno', PROFESSOR: 'Professor' }

export default function Layout({ children }) {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()
  return (
    <>
      <header className="topo">
        <strong>🎓 MatrículaUni</strong>
        <span className="espaco" />
        <span>
          {usuario.nome} <em>({ROTULO[usuario.perfil]})</em>
        </span>
        <button className="sec" onClick={() => { logout(); navigate('/login') }}>Sair</button>
      </header>
      <main className="conteudo">{children}</main>
    </>
  )
}

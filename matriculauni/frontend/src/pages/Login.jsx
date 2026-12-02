import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { rotaDoPerfil, useAuth } from '../context/AuthContext.jsx'
import { mensagemErro } from '../services/api'
import Msg from '../components/Msg.jsx'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [usuario, setUsuario] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)

  async function entrar(e) {
    e.preventDefault()
    setErro('')
    setCarregando(true)
    try {
      const u = await login(usuario, senha)
      navigate(rotaDoPerfil(u.perfil), { replace: true })
    } catch (err) {
      setErro(mensagemErro(err))
    } finally {
      setCarregando(false)
    }
  }

  return (
    <div className="login-wrap">
      <form className="card login" onSubmit={entrar}>
        <h1>🎓 MatrículaUni</h1>
        <p className="muted">Sistema de Matrículas Universitárias</p>
        <label>Usuário
          <input value={usuario} onChange={(e) => setUsuario(e.target.value)} autoFocus required />
        </label>
        <label>Senha
          <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
        </label>
        <Msg erro={erro} />
        <button disabled={carregando}>{carregando ? 'Entrando…' : 'Entrar'}</button>
      </form>
    </div>
  )
}

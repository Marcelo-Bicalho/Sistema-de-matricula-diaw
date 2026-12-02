import { useCallback, useEffect, useState } from 'react'
import api, { mensagemErro } from '../services/api'
import Msg from '../components/Msg.jsx'

export default function Periodos() {
  const [periodos, setPeriodos] = useState([])
  const [form, setForm] = useState({ semestre: '', dataInicio: '', dataFim: '' })
  const [resultado, setResultado] = useState(null)
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')

  const carregar = useCallback(async () => {
    try { setPeriodos((await api.get('/periodos-matricula')).data) } catch (e) { setErro(mensagemErro(e)) }
  }, [])
  useEffect(() => { carregar() }, [carregar])

  async function acao(fn, msg) {
    setErro(''); setOk('')
    try { await fn(); setOk(msg); carregar() } catch (e) { setErro(mensagemErro(e)) }
  }

  const criar = (e) => {
    e.preventDefault()
    acao(async () => {
      await api.post('/periodos-matricula', form)
      setForm({ semestre: '', dataInicio: '', dataFim: '' })
    }, 'Período criado')
  }

  const encerrar = (p) => {
    if (!window.confirm('Encerrar o período? Disciplinas com menos de 3 alunos serão canceladas.')) return
    acao(async () => { setResultado((await api.post(`/periodos-matricula/${p.id}/encerrar`)).data) }, 'Período encerrado')
  }

  return (
    <section className="card">
      <h2>Períodos de matrícula</h2>
      <Msg erro={erro} ok={ok} />

      <form className="form linha" onSubmit={criar}>
        <label>Semestre
          <input placeholder="2026/2" value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} required />
        </label>
        <label>Início
          <input type="date" value={form.dataInicio} onChange={(e) => setForm({ ...form, dataInicio: e.target.value })} required />
        </label>
        <label>Fim
          <input type="date" value={form.dataFim} onChange={(e) => setForm({ ...form, dataFim: e.target.value })} required />
        </label>
        <button>Criar</button>
      </form>

      <table>
        <thead><tr><th>Semestre</th><th>Início</th><th>Fim</th><th>Status</th><th /></tr></thead>
        <tbody>
          {periodos.map((p) => (
            <tr key={p.id}>
              <td>{p.semestre}</td><td>{p.dataInicio}</td><td>{p.dataFim}</td>
              <td><span className={`tag ${p.status}`}>{p.status}</span></td>
              <td className="acoes">
                {p.status === 'AGENDADO' && <>
                  <button onClick={() => acao(() => api.post(`/periodos-matricula/${p.id}/abrir`), 'Período aberto')}>Abrir</button>
                  <button className="perigo" onClick={() => acao(() => api.delete(`/periodos-matricula/${p.id}`), 'Removido')}>Excluir</button>
                </>}
                {p.status === 'ABERTO' && <button className="perigo" onClick={() => encerrar(p)}>Encerrar</button>}
              </td>
            </tr>
          ))}
          {periodos.length === 0 && <tr><td colSpan="5" className="muted">Nenhum período cadastrado.</td></tr>}
        </tbody>
      </table>

      {resultado && (
        <>
          <h3>Resultado do fechamento</h3>
          <table>
            <thead><tr><th>Código</th><th>Disciplina</th><th>Inscritos</th><th>Situação</th></tr></thead>
            <tbody>
              {resultado.map((r) => (
                <tr key={r.disciplinaId}>
                  <td>{r.codigo}</td><td>{r.nome}</td><td>{r.inscritos}</td>
                  <td><span className={`tag ${r.statusFinal}`}>{r.statusFinal}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </>
      )}
    </section>
  )
}

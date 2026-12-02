import { useCallback, useEffect, useState } from 'react'
import api, { mensagemErro } from '../services/api'
import Msg from '../components/Msg.jsx'

const ROTULO_STATUS = {
  ATIVA: 'Ativa', CANCELADA_PELO_ALUNO: 'Cancelada por mim', DISCIPLINA_CANCELADA: 'Disciplina cancelada',
}

export default function Aluno() {
  const [periodo, setPeriodo] = useState(null)
  const [disponiveis, setDisponiveis] = useState([])
  const [matriculas, setMatriculas] = useState([])
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')

  const carregar = useCallback(async () => {
    try {
      const [p, d, m] = await Promise.all([
        api.get('/periodo-atual'), api.get('/aluno/disciplinas-disponiveis'), api.get('/aluno/matriculas'),
      ])
      setPeriodo(p.status === 200 ? p.data : null)
      setDisponiveis(d.data)
      setMatriculas(m.data)
    } catch (e) { setErro(mensagemErro(e)) }
  }, [])
  useEffect(() => { carregar() }, [carregar])

  async function acao(fn, msg) {
    setErro(''); setOk('')
    try { await fn(); setOk(msg); await carregar() } catch (e) { setErro(mensagemErro(e)) }
  }

  const ativas = matriculas.filter((m) => m.status === 'ATIVA' && periodo && m.semestre === periodo.semestre)
  const qtd = (tipo) => ativas.filter((m) => m.tipo === tipo).length

  return (
    <>
      <section className="card">
        <h2>Matrícula {periodo ? `– ${periodo.semestre}` : ''}</h2>
        {periodo
          ? <p className="muted">Período aberto até <strong>{periodo.dataFim}</strong>. Obrigatórias: <strong>{qtd('OBRIGATORIA')}/4</strong> · Optativas: <strong>{qtd('OPTATIVA')}/2</strong></p>
          : <p className="muted">Não há período de matrículas aberto no momento.</p>}
        <Msg erro={erro} ok={ok} />
      </section>

      {periodo && (
        <section className="card">
          <h3>Disciplinas disponíveis</h3>
          <table>
            <thead><tr><th>Código</th><th>Disciplina</th><th>Professor</th><th>Créditos</th><th>Vagas</th><th /></tr></thead>
            <tbody>
              {disponiveis.map((d) => (
                <tr key={d.id}>
                  <td>{d.codigo}</td><td>{d.nome}</td><td>{d.professorNome}</td><td>{d.creditos}</td>
                  <td>{d.inscritos}/{d.vagasMaximas}{d.lotada && <span className="tag CANCELADA"> LOTADA</span>}</td>
                  <td className="acoes">
                    {d.jaMatriculado ? <span className="tag ATIVA">Matriculado</span> : <>
                      <button disabled={d.lotada}
                        onClick={() => acao(() => api.post('/matriculas', { disciplinaId: d.id, tipo: 'OBRIGATORIA' }), `Matriculado em ${d.codigo} (obrigatória)`)}>
                        Obrigatória
                      </button>
                      <button className="sec" disabled={d.lotada}
                        onClick={() => acao(() => api.post('/matriculas', { disciplinaId: d.id, tipo: 'OPTATIVA' }), `Matriculado em ${d.codigo} (optativa)`)}>
                        Optativa
                      </button>
                    </>}
                  </td>
                </tr>
              ))}
              {disponiveis.length === 0 && <tr><td colSpan="6" className="muted">Nenhuma disciplina ofertada para o seu curso.</td></tr>}
            </tbody>
          </table>
        </section>
      )}

      <section className="card">
        <h3>Minhas matrículas</h3>
        <table>
          <thead><tr><th>Semestre</th><th>Código</th><th>Disciplina</th><th>Tipo</th><th>Situação</th><th /></tr></thead>
          <tbody>
            {matriculas.map((m) => (
              <tr key={m.id}>
                <td>{m.semestre}</td><td>{m.disciplinaCodigo}</td><td>{m.disciplinaNome}</td>
                <td>{m.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</td>
                <td><span className={`tag ${m.status}`}>{ROTULO_STATUS[m.status]}</span></td>
                <td className="acoes">
                  {m.status === 'ATIVA' && periodo && m.semestre === periodo.semestre && (
                    <button className="perigo" onClick={() => acao(() => api.delete(`/matriculas/${m.id}`), 'Matrícula cancelada')}>Cancelar</button>
                  )}
                </td>
              </tr>
            ))}
            {matriculas.length === 0 && <tr><td colSpan="6" className="muted">Você ainda não possui matrículas.</td></tr>}
          </tbody>
        </table>
      </section>
    </>
  )
}

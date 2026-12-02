import { useEffect, useState } from 'react'
import api, { mensagemErro } from '../services/api'
import Msg from '../components/Msg.jsx'

export default function Professor() {
  const [disciplinas, setDisciplinas] = useState([])
  const [selecionada, setSelecionada] = useState(null)
  const [alunos, setAlunos] = useState([])
  const [erro, setErro] = useState('')

  useEffect(() => {
    api.get('/professor/disciplinas').then((r) => setDisciplinas(r.data)).catch((e) => setErro(mensagemErro(e)))
  }, [])

  async function verAlunos(d) {
    setErro(''); setSelecionada(d)
    try { setAlunos((await api.get(`/professor/disciplinas/${d.id}/alunos`)).data) } catch (e) { setErro(mensagemErro(e)); setAlunos([]) }
  }

  return (
    <>
      <section className="card">
        <h2>Minhas disciplinas</h2>
        <Msg erro={erro} />
        <table>
          <thead><tr><th>Código</th><th>Disciplina</th><th>Status</th><th>Inscritos</th><th /></tr></thead>
          <tbody>
            {disciplinas.map((d) => (
              <tr key={d.id}>
                <td>{d.codigo}</td><td>{d.nome}</td>
                <td><span className={`tag ${d.status}`}>{d.status}</span></td><td>{d.inscritos}</td>
                <td className="acoes"><button onClick={() => verAlunos(d)}>Ver alunos</button></td>
              </tr>
            ))}
            {disciplinas.length === 0 && <tr><td colSpan="5" className="muted">Você não leciona nenhuma disciplina.</td></tr>}
          </tbody>
        </table>
      </section>

      {selecionada && (
        <section className="card">
          <h3>Alunos matriculados em {selecionada.codigo} – {selecionada.nome}</h3>
          <table>
            <thead><tr><th>Nº matrícula</th><th>Nome</th></tr></thead>
            <tbody>
              {alunos.map((a) => <tr key={a.id}><td>{a.numeroMatricula}</td><td>{a.nome}</td></tr>)}
              {alunos.length === 0 && <tr><td colSpan="2" className="muted">Nenhum aluno matriculado.</td></tr>}
            </tbody>
          </table>
        </section>
      )}
    </>
  )
}

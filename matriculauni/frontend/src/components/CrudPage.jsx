import { useCallback, useEffect, useState } from 'react'
import api, { mensagemErro } from '../services/api'
import Msg from './Msg.jsx'

/**
 * CRUD genérico.
 * config = { titulo, endpoint, colunas: [{ chave, rotulo, lookup? }], campos: [{ nome, rotulo, tipo, fonte?, rotuloFonte?, opcionalNaEdicao? }] }
 * tipo: text | number | password | select | multi
 */
export default function CrudPage({ config }) {
  const { titulo, endpoint, colunas, campos } = config
  const [itens, setItens] = useState([])
  const [lookups, setLookups] = useState({})
  const [form, setForm] = useState(null) // null = fechado
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')

  const carregar = useCallback(async () => {
    try {
      const { data } = await api.get(endpoint)
      setItens(data)
      const novos = {}
      for (const c of campos.filter((c) => c.fonte)) {
        const r = await api.get(c.fonte)
        novos[c.nome] = Object.fromEntries(r.data.map((x) => [x.id, c.rotuloFonte(x)]))
      }
      setLookups(novos)
    } catch (e) {
      setErro(mensagemErro(e))
    }
  }, [endpoint, campos])

  useEffect(() => { carregar() }, [carregar])

  const vazio = () => Object.fromEntries(campos.map((c) => [c.nome, c.tipo === 'multi' ? [] : '']))

  function novo() { setEditandoId(null); setForm(vazio()); setErro(''); setOk('') }

  function editar(item) {
    setEditandoId(item.id)
    const f = vazio()
    for (const c of campos) f[c.nome] = c.tipo === 'password' ? '' : item[c.nome] ?? f[c.nome]
    setForm(f); setErro(''); setOk('')
  }

  async function salvar(e) {
    e.preventDefault()
    setErro(''); setOk('')
    const corpo = { ...form }
    for (const c of campos) if (c.tipo === 'number') corpo[c.nome] = Number(corpo[c.nome])
    try {
      if (editandoId) await api.put(`${endpoint}/${editandoId}`, corpo)
      else await api.post(endpoint, corpo)
      setOk('Salvo com sucesso')
      setForm(null)
      carregar()
    } catch (err) {
      setErro(mensagemErro(err))
    }
  }

  async function remover(item) {
    if (!window.confirm('Confirma a remoção?')) return
    setErro(''); setOk('')
    try {
      await api.delete(`${endpoint}/${item.id}`)
      setOk('Removido')
      carregar()
    } catch (err) {
      setErro(mensagemErro(err))
    }
  }

  const valorCelula = (item, col) => {
    const v = item[col.chave]
    if (col.lookup) {
      const mapa = lookups[col.lookup] || {}
      return Array.isArray(v) ? v.map((x) => mapa[x] || x).join(', ') : mapa[v] || '—'
    }
    return Array.isArray(v) ? v.length : v
  }

  return (
    <section className="card">
      <div className="linha">
        <h2>{titulo}</h2>
        <span className="espaco" />
        {!form && <button onClick={novo}>+ Novo</button>}
      </div>
      <Msg erro={erro} ok={ok} />

      {form && (
        <form className="form" onSubmit={salvar}>
          {campos.map((c) => (
            <label key={c.nome}>{c.rotulo}
              {c.tipo === 'select' && (
                <select value={form[c.nome]} onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })} required={!c.opcional}>
                  <option value="">Selecione…</option>
                  {Object.entries(lookups[c.nome] || {}).map(([id, r]) => <option key={id} value={id}>{r}</option>)}
                </select>
              )}
              {c.tipo === 'multi' && (
                <div className="checks">
                  {Object.entries(lookups[c.nome] || {}).map(([id, r]) => (
                    <label key={id} className="check">
                      <input type="checkbox" checked={form[c.nome].includes(id)}
                        onChange={(e) => setForm({
                          ...form,
                          [c.nome]: e.target.checked ? [...form[c.nome], id] : form[c.nome].filter((x) => x !== id),
                        })} />
                      {r}
                    </label>
                  ))}
                </div>
              )}
              {['text', 'number', 'password'].includes(c.tipo) && (
                <input type={c.tipo} value={form[c.nome]} min={c.tipo === 'number' ? 1 : undefined}
                  placeholder={c.tipo === 'password' && editandoId ? 'deixe em branco para manter' : ''}
                  required={c.tipo === 'password' ? !editandoId : !c.opcional}
                  onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })} />
              )}
            </label>
          ))}
          <div className="linha">
            <button>Salvar</button>
            <button type="button" className="sec" onClick={() => setForm(null)}>Cancelar</button>
          </div>
        </form>
      )}

      <table>
        <thead>
          <tr>{colunas.map((c) => <th key={c.chave}>{c.rotulo}</th>)}<th /></tr>
        </thead>
        <tbody>
          {itens.map((item) => (
            <tr key={item.id}>
              {colunas.map((c) => <td key={c.chave}>{valorCelula(item, c)}</td>)}
              <td className="acoes">
                <button className="sec" onClick={() => editar(item)}>Editar</button>
                <button className="perigo" onClick={() => remover(item)}>Excluir</button>
              </td>
            </tr>
          ))}
          {itens.length === 0 && <tr><td colSpan={colunas.length + 1} className="muted">Nenhum registro.</td></tr>}
        </tbody>
      </table>
    </section>
  )
}

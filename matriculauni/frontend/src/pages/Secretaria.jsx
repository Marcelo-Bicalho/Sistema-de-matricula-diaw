import { useState } from 'react'
import CrudPage from '../components/CrudPage.jsx'
import Periodos from './Periodos.jsx'

const rotuloDisciplina = (d) => `${d.codigo} - ${d.nome}`

// Definições estáveis (fora do componente) para não recarregar a cada render
const CONFIGS = {
  cursos: {
    titulo: 'Cursos', endpoint: '/cursos',
    colunas: [{ chave: 'nome', rotulo: 'Nome' }, { chave: 'creditos', rotulo: 'Créditos' }, { chave: 'disciplinaIds', rotulo: 'Disciplinas' }],
    campos: [
      { nome: 'nome', rotulo: 'Nome', tipo: 'text' },
      { nome: 'creditos', rotulo: 'Créditos', tipo: 'number' },
      { nome: 'disciplinaIds', rotulo: 'Disciplinas do curso', tipo: 'multi', fonte: '/disciplinas', rotuloFonte: rotuloDisciplina },
    ],
  },
  disciplinas: {
    titulo: 'Disciplinas', endpoint: '/disciplinas',
    colunas: [
      { chave: 'codigo', rotulo: 'Código' }, { chave: 'nome', rotulo: 'Nome' }, { chave: 'creditos', rotulo: 'Créditos' },
      { chave: 'professorId', rotulo: 'Professor', lookup: 'professorId' }, { chave: 'status', rotulo: 'Status' },
    ],
    campos: [
      { nome: 'codigo', rotulo: 'Código', tipo: 'text' },
      { nome: 'nome', rotulo: 'Nome', tipo: 'text' },
      { nome: 'creditos', rotulo: 'Créditos', tipo: 'number' },
      { nome: 'professorId', rotulo: 'Professor', tipo: 'select', fonte: '/professores', rotuloFonte: (p) => p.nome, opcional: true },
    ],
  },
  professores: {
    titulo: 'Professores', endpoint: '/professores',
    colunas: [{ chave: 'nome', rotulo: 'Nome' }, { chave: 'login', rotulo: 'Login' }, { chave: 'departamento', rotulo: 'Departamento' }],
    campos: [
      { nome: 'nome', rotulo: 'Nome', tipo: 'text' },
      { nome: 'login', rotulo: 'Login', tipo: 'text' },
      { nome: 'senha', rotulo: 'Senha', tipo: 'password' },
      { nome: 'departamento', rotulo: 'Departamento', tipo: 'text', opcional: true },
    ],
  },
  alunos: {
    titulo: 'Alunos', endpoint: '/alunos',
    colunas: [
      { chave: 'nome', rotulo: 'Nome' }, { chave: 'login', rotulo: 'Login' },
      { chave: 'numeroMatricula', rotulo: 'Nº matrícula' }, { chave: 'cursoId', rotulo: 'Curso', lookup: 'cursoId' },
    ],
    campos: [
      { nome: 'nome', rotulo: 'Nome', tipo: 'text' },
      { nome: 'login', rotulo: 'Login', tipo: 'text' },
      { nome: 'senha', rotulo: 'Senha', tipo: 'password' },
      { nome: 'numeroMatricula', rotulo: 'Nº de matrícula', tipo: 'text' },
      { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', fonte: '/cursos', rotuloFonte: (c) => c.nome },
    ],
  },
  curriculos: {
    titulo: 'Currículos (disciplinas ofertadas por semestre)', endpoint: '/curriculos',
    colunas: [
      { chave: 'semestre', rotulo: 'Semestre' }, { chave: 'cursoId', rotulo: 'Curso', lookup: 'cursoId' },
      { chave: 'disciplinaIds', rotulo: 'Disciplinas ofertadas', lookup: 'disciplinaIds' },
    ],
    campos: [
      { nome: 'semestre', rotulo: 'Semestre (ex.: 2026/2)', tipo: 'text' },
      { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', fonte: '/cursos', rotuloFonte: (c) => c.nome },
      { nome: 'disciplinaIds', rotulo: 'Disciplinas ofertadas', tipo: 'multi', fonte: '/disciplinas', rotuloFonte: rotuloDisciplina },
    ],
  },
}

const ABAS = [
  ['periodos', 'Períodos'], ['curriculos', 'Currículos'], ['cursos', 'Cursos'],
  ['disciplinas', 'Disciplinas'], ['professores', 'Professores'], ['alunos', 'Alunos'],
]

export default function Secretaria() {
  const [aba, setAba] = useState('periodos')
  return (
    <>
      <nav className="abas">
        {ABAS.map(([id, rotulo]) => (
          <button key={id} className={aba === id ? 'ativa' : 'sec'} onClick={() => setAba(id)}>{rotulo}</button>
        ))}
      </nav>
      {aba === 'periodos' ? <Periodos /> : <CrudPage key={aba} config={CONFIGS[aba]} />}
    </>
  )
}

export default function Msg({ erro, ok }) {
  if (!erro && !ok) return null
  return <div className={erro ? 'msg erro' : 'msg ok'}>{erro || ok}</div>
}

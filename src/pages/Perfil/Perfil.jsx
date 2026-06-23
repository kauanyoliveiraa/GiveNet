import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import "./Perfil.css";

function Perfil() {
  const navigate = useNavigate();
  const [usuario, setUsuario] = useState(null);
  const [doacoes, setDoacoes] = useState([]);

  useEffect(() => {
    let logado = null;
    try { logado = JSON.parse(localStorage.getItem("usuarioLogado")); } catch {}
    if (!logado?.id) {
      navigate("/login", { replace: true });
      return;
    }
    setUsuario(logado);

    axios.get("http://localhost:8080/doacoes")
      .then(res => {
        const minhas = res.data.filter(d => d.email === logado.email);
        setDoacoes(minhas);
      })
      .catch(() => {});
  }, [navigate]);

  if (!usuario) return null;

  const ongs = [...new Set(doacoes.map(d => d.ong))];

  return (
    <div className="perfil-page">
      <div className="perfil-content">

        <div className="perfil-card perfil-header-card">
          <div className="perfil-avatar">{usuario.nome?.[0]?.toUpperCase() ?? "?"}</div>
          <div>
            <h1 className="perfil-nome">{usuario.nome}</h1>
            <p className="perfil-email">{usuario.email}</p>
          </div>
        </div>

        <div className="perfil-stats">
          <div className="perfil-stat-card">
            <span className="perfil-stat-valor">{doacoes.length}</span>
            <span className="perfil-stat-label">Doações realizadas</span>
          </div>
          <div className="perfil-stat-card">
            <span className="perfil-stat-valor">{ongs.length}</span>
            <span className="perfil-stat-label">ONGs apoiadas</span>
          </div>
          <div className="perfil-stat-card">
            <span className="perfil-stat-valor">
              {doacoes.length > 0
                ? new Date(doacoes[doacoes.length - 1].data).toLocaleDateString("pt-BR")
                : "—"}
            </span>
            <span className="perfil-stat-label">Última doação</span>
          </div>
        </div>

        <div className="perfil-card">
          <h2 className="perfil-section-title">📋 Histórico de Doações</h2>
          {doacoes.length === 0 ? (
            <p className="perfil-vazio">Nenhuma doação registrada ainda.</p>
          ) : (
            <ul className="perfil-lista">
              {doacoes.map(d => (
                <li key={d.id} className="perfil-doacao-item">
                  <div className="perfil-doacao-ong">🏢 {d.ong}</div>
                  <div className="perfil-doacao-info">
                    <span>🕒 {d.horario}h</span>
                    <span>📅 {new Date(d.data).toLocaleDateString("pt-BR")}</span>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>

        {ongs.length > 0 && (
          <div className="perfil-card">
            <h2 className="perfil-section-title">💜 ONGs que você apoiou</h2>
            <div className="perfil-ongs">
              {ongs.map(ong => (
                <span key={ong} className="perfil-ong-tag">{ong}</span>
              ))}
            </div>
          </div>
        )}

      </div>
    </div>
  );
}

export default Perfil;

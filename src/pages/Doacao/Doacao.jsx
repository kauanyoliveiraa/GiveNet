import { useState, useEffect, useCallback } from "react";
import axios from "axios";
import { toast } from "react-toastify";
import "./Doacao.css";

const Doacao = () => {
  const [nome, setNome] = useState("");
  const [email, setEmail] = useState("");
  const [ong, setOng] = useState("");
  const [horario, setHorario] = useState("");
  const [doacoes, setDoacoes] = useState([]);
  const [editandoId, setEditandoId] = useState(null);

  const fetchDoacoes = useCallback(async () => {
    try {
      const usuarioLogado = JSON.parse(localStorage.getItem("usuarioLogado"));
      if (!usuarioLogado?.id) return;
      const res = await axios.get(`http://localhost:8080/doacoes/usuario/${usuarioLogado.id}`);
      setDoacoes(res.data);
    } catch (err) {
      console.error("Erro ao buscar doações:", err);
    }
  }, []);

  useEffect(() => {
    const usuarioLogado = JSON.parse(localStorage.getItem("usuarioLogado"));
    setNome(usuarioLogado.nome || "");
    setEmail(usuarioLogado.email || "");
    fetchDoacoes();
  }, [fetchDoacoes]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const usuarioLogado = JSON.parse(localStorage.getItem("usuarioLogado"));
    const payload = { nome, email, ong, horario, data: new Date().toISOString(), usuarioId: usuarioLogado?.id };
    try {
      if (editandoId) {
        await axios.put(`http://localhost:8080/doacoes/${editandoId}`, payload, {
          headers: { usuarioId: usuarioLogado?.id }
        });
        toast.success("✅ Doação atualizada com sucesso!");
        setEditandoId(null);
      } else {
        await axios.post("http://localhost:8080/doacoes", payload);
        toast.success("✅ Doação registrada com sucesso!");
      }
      setOng("");
      setHorario("");
      fetchDoacoes();
    } catch (err) {
      console.error("Erro ao salvar doação:", err);
      toast.error("❌ Erro ao salvar doação.");
    }
  };

  const handleEdit = (doacao) => {
    setEditandoId(doacao.id);
    setNome(doacao.nome);
    setEmail(doacao.email);
    setOng(doacao.ong);
    setHorario(doacao.horario);
  };

  const handleCancelarEdicao = () => {
    setEditandoId(null);
    const usuarioLogado = JSON.parse(localStorage.getItem("usuarioLogado"));
    if (usuarioLogado) {
      setNome(usuarioLogado.nome || "");
      setEmail(usuarioLogado.email || "");
    }
    setOng("");
    setHorario("");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Deseja deletar esta doação?")) return;
    const usuarioLogado = JSON.parse(localStorage.getItem("usuarioLogado"));
    try {
      await axios.delete(`http://localhost:8080/doacoes/${id}`, {
        headers: { usuarioId: usuarioLogado?.id }
      });
      toast.success("🗑️ Doação deletada com sucesso!");
      fetchDoacoes();
    } catch (err) {
      console.error("Erro ao deletar doação:", err);
      toast.error("❌ Você não pode deletar a doação de outro usuário.");
    }
  };

  return (
    <div className="page-wrapper">
      <div className="page-content">
      <div className="cadastro-container">
        <h2 className="cadastro-title">
          {editandoId ? "Editar Doação" : "Registrar Doação"}
        </h2>
        <p className="cadastro-subtitle">Give Net - Plataforma de Doações</p>

        <form onSubmit={handleSubmit} className="cadastro-form">
          <div className="form-group">
            <label className="form-label">Nome</label>
            <input
              type="text"
              className="form-input"
              value={nome}
              onChange={(e) => setNome(e.target.value)}
              placeholder="Seu nome"
              required
            />
          </div>
 
          <div className="form-group">
            <label className="form-label">E-mail</label>
            <input
              type="email"
              className="form-input"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="seu@email.com"
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">ONG Destino</label>
            <select
              className="form-input"
              value={ong}
              onChange={(e) => setOng(e.target.value)}
              required
            >
              <option value="">Selecione uma ONG</option>
              <option value="Médicos Sem Fronteiras">Médicos Sem Fronteiras</option>
              <option value="AACD">AACD</option>
              <option value="Aldeias Infantis SOS">Aldeias Infantis SOS</option>
              <option value="ONG Esperança">ONG Esperança</option>
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">⏰ Horário de Coleta</label>
            <div className="horario-wrapper">
              <input
                type="time"
                className="form-input horario-input"
                value={horario}
                onChange={(e) => setHorario(e.target.value)}
                required
              />
              <span className="horario-icon">🕒</span>
            </div>
            {horario && (
              <span className="horario-preview">Coleta agendada para às {horario}h</span>
            )}
          </div>

          <button type="submit" className="btn-cadastrar">
            {editandoId ? "Salvar Alterações" : "Registrar Doação"}
          </button>

          {editandoId && (
            <button
              type="button"
              onClick={handleCancelarEdicao}
              className="btn-deletar"
              style={{ marginTop: 8, width: "100%" }}
            >
              Cancelar Edição
            </button>
          )}
        </form>

        <h3 className="lista-titulo">Doações Registradas</h3>
        <ul className="pacientes-lista">
          {doacoes.length === 0 && (
            <li style={{ color: "#6b7280", textAlign: "center", padding: 20, listStyle: "none" }}>
              Nenhuma doação registrada.
            </li>
          )}
          {doacoes.map((doacao) => (
            <li key={doacao.id} className="paciente-card">
              <div>
                <div className="paciente-nome">{doacao.nome}</div>
                <div className="paciente-info">📧 {doacao.email}</div>
                <div className="paciente-info">🏢 ONG: {doacao.ong}</div>
                <div className="paciente-info">🕒 Horário: {doacao.horario}</div>
              </div>
              <div style={{ display: "flex", gap: 8 }}>
                <button
                  onClick={() => handleEdit(doacao)}
                  className="btn-cadastrar"
                  style={{ padding: "6px 14px", fontSize: 13 }}
                >
                  Editar
                </button>
                <button
                  onClick={() => handleDelete(doacao.id)}
                  className="btn-deletar"
                >
                  Deletar
                </button>
              </div>
            </li>
          ))}
        </ul>
      </div>
      </div>
    </div>
  );
};

export default Doacao;

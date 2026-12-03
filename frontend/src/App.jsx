import { useState } from 'react';
import LienzoCanvas from './components/LienzoCanvas';

const JSON_EJEMPLO = [
  { tipo: 'rectangulo', x: 40, y: 40, ancho: 160, alto: 95, color: '#6366f1', relleno: true },
  { tipo: 'circulo', x: 240, y: 45, ancho: 85, color: '#ec4899', relleno: true },
  { tipo: 'linea', x: 40, y: 170, x2: 330, y2: 170, color: '#10b981' },
  { tipo: 'texto', x: 40, y: 210, texto: 'Renderizado desde JSON ✨', color: '#1e293b' },
];

export default function App() {
  const [codigo, setCodigo] = useState('// Escribe tu código aquí...\n');
  const [figuras, setFiguras] = useState([]);
  const [consola, setConsola] = useState('Sistema listo. Esperando ejecución...');
  const [estado, setEstado] = useState('idle'); // 'idle' | 'loading' | 'success' | 'error'

  const ejecutarEnServidor = async () => {
    setEstado('loading');
    setConsola('⏳ Conectando con el servidor Java...');
    try {
      const respuesta = await fetch('http://localhost:8080/ejecutar', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ codigo }),
      });

      if (!respuesta.ok) {
        throw new Error(`HTTP ${respuesta.status}`);
      }

      const data = await respuesta.json();
      setFiguras(Array.isArray(data) ? data : data.figuras || []);
      setEstado('success');
      setConsola(`✅ ${data.mensaje || 'Ejecución completada y renderizada en pantalla.'}`);
    } catch (error) {
      setEstado('error');
      setConsola(`⚠️ Sin conexión al servidor (${error.message}). Puedes usar "Probar JSON" mientras queda el merge.`);
    }
  };

  const probarJsonLocal = () => {
    setFiguras(JSON_EJEMPLO);
    setEstado('success');
    setConsola('🎨 Vista previa cargada desde JSON local de ejemplo.');
  };

  const limpiarTodo = () => {
    setCodigo('');
    setFiguras([]);
    setEstado('idle');
    setConsola('🧹 Área de trabajo limpia.');
  };

  return (
    <div style={styles.appContainer}>
      {/* Barra superior (Header) */}
      <header style={styles.header}>
        <div style={styles.titleGroup}>
          <div style={styles.logoBadge}>LA2</div>
          <div>
            <h1 style={styles.title}>Entorno Visual — Lenguajes y Autómatas 2</h1>
            <span style={styles.subtitle}>Renderizador Gráfico JSON</span>
          </div>
        </div>

        <div style={styles.buttonGroup}>
          <button onClick={limpiarTodo} style={{ ...styles.btn, ...styles.btnSecondary }}>
            🗑️ Nuevo
          </button>
          <button onClick={probarJsonLocal} style={{ ...styles.btn, ...styles.btnAccent }}>
            🎨 Probar JSON
          </button>
          <button onClick={ejecutarEnServidor} style={{ ...styles.btn, ...styles.btnPrimary }}>
            ▶ Ejecutar Servidor
          </button>
        </div>
      </header>

      {/* Paneles centrales: Editor y Lienzo */}
      <main style={styles.mainGrid}>
        {/* Panel Izquierdo: Código */}
        <section style={styles.card}>
          <div style={styles.cardHeader}>
            <span style={styles.dotRed} />
            <span style={styles.dotYellow} />
            <span style={styles.dotGreen} />
            <span style={styles.cardTitle}>Código Fuente</span>
          </div>
          <textarea
            value={codigo}
            onChange={(e) => setCodigo(e.target.value)}
            placeholder="Escribe el código aquí..."
            spellCheck={false}
            style={styles.editor}
          />
        </section>

        {/* Panel Derecho: Resultado Gráfico */}
        <section style={styles.card}>
          <div style={styles.cardHeader}>
            <span style={styles.cardTitle}>Resultado Gráfico (Canvas)</span>
            <span style={styles.badgeCount}>{figuras.length} elementos</span>
          </div>
          <div style={styles.canvasWrapper}>
            <LienzoCanvas figuras={figuras} />
          </div>
        </section>
      </main>

      {/* Consola inferior */}
      <footer style={styles.consoleCard}>
        <div style={styles.consoleHeader}>
          <span style={styles.cardTitle}>Consola de Salida</span>
          <span
            style={{
              ...styles.statusPill,
              backgroundColor:
                estado === 'success' ? '#065f46' : estado === 'error' ? '#7f1d1d' : '#334155',
              color:
                estado === 'success' ? '#6ee7b7' : estado === 'error' ? '#fca5a5' : '#cbd5e1',
            }}
          >
            {estado === 'success' ? '● Conectado / Listo' : estado === 'error' ? '● Sin servidor' : '● En espera'}
          </span>
        </div>
        <div style={styles.consoleBody}>{consola}</div>
      </footer>
    </div>
  );
}

const styles = {
  appContainer: {
    display: 'flex',
    flexDirection: 'column',
    height: '100vh',
    padding: '14px',
    gap: '14px',
    backgroundColor: '#0f172a',
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '12px 20px',
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    border: '1px solid #334155',
    boxShadow: '0 4px 12px rgba(0, 0, 0, 0.25)',
  },
  titleGroup: {
    display: 'flex',
    alignItems: 'center',
    gap: '12px',
  },
  logoBadge: {
    width: '38px',
    height: '38px',
    borderRadius: '10px',
    background: 'linear-gradient(135deg, #6366f1, #ec4899)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontWeight: 'bold',
    fontSize: '15px',
    color: '#fff',
  },
  title: {
    fontSize: '16px',
    fontWeight: '600',
    color: '#f8fafc',
  },
  subtitle: {
    fontSize: '12px',
    color: '#94a3b8',
  },
  buttonGroup: {
    display: 'flex',
    gap: '10px',
  },
  btn: {
    padding: '9px 16px',
    borderRadius: '8px',
    border: 'none',
    fontSize: '13px',
    fontWeight: '600',
    cursor: 'pointer',
    transition: 'transform 0.1s ease, opacity 0.2s ease',
  },
  btnPrimary: {
    background: 'linear-gradient(135deg, #10b981, #059669)',
    color: '#ffffff',
    boxShadow: '0 2px 8px rgba(16, 185, 129, 0.35)',
  },
  btnAccent: {
    background: 'linear-gradient(135deg, #6366f1, #4f46e5)',
    color: '#ffffff',
    boxShadow: '0 2px 8px rgba(99, 102, 241, 0.35)',
  },
  btnSecondary: {
    backgroundColor: '#334155',
    color: '#e2e8f0',
  },
  mainGrid: {
    display: 'grid',
    gridTemplateColumns: '1fr 1fr',
    gap: '14px',
    flex: 1,
    minHeight: 0,
  },
  card: {
    display: 'flex',
    flexDirection: 'column',
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    border: '1px solid #334155',
    overflow: 'hidden',
    boxShadow: '0 4px 12px rgba(0, 0, 0, 0.2)',
  },
  cardHeader: {
    display: 'flex',
    alignItems: 'center',
    gap: '8px',
    padding: '10px 16px',
    backgroundColor: '#162032',
    borderBottom: '1px solid #334155',
  },
  cardTitle: {
    fontSize: '13px',
    fontWeight: '600',
    color: '#cbd5e1',
    letterSpacing: '0.3px',
  },
  dotRed: { width: '10px', height: '10px', borderRadius: '50%', backgroundColor: '#ef4444' },
  dotYellow: { width: '10px', height: '10px', borderRadius: '50%', backgroundColor: '#f59e0b' },
  dotGreen: { width: '10px', height: '10px', borderRadius: '50%', backgroundColor: '#10b981' },
  badgeCount: {
    marginLeft: 'auto',
    fontSize: '11px',
    padding: '2px 8px',
    borderRadius: '999px',
    backgroundColor: '#334155',
    color: '#94a3b8',
  },
  editor: {
    flex: 1,
    backgroundColor: '#0b1120',
    color: '#38bdf8',
    border: 'none',
    outline: 'none',
    padding: '16px',
    fontFamily: '"Fira Code", "Cascadia Code", monospace',
    fontSize: '14px',
    lineHeight: '1.6',
    resize: 'none',
  },
  canvasWrapper: {
    flex: 1,
    padding: '12px',
    backgroundColor: '#0b1120',
    display: 'flex',
  },
  consoleCard: {
    height: '135px',
    display: 'flex',
    flexDirection: 'column',
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    border: '1px solid #334155',
    overflow: 'hidden',
  },
  consoleHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '8px 16px',
    backgroundColor: '#162032',
    borderBottom: '1px solid #334155',
  },
  statusPill: {
    fontSize: '11px',
    fontWeight: '600',
    padding: '3px 10px',
    borderRadius: '999px',
  },
  consoleBody: {
    flex: 1,
    padding: '12px 16px',
    backgroundColor: '#090d16',
    color: '#a7f3d0',
    fontFamily: '"Fira Code", monospace',
    fontSize: '13px',
    overflowY: 'auto',
  },
};
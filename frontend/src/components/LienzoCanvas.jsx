import { useEffect, useRef } from 'react';

export default function LienzoCanvas({ figuras = [] }) {
  const canvasRef = useRef(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');

    // Limpiar el lienzo
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    // Dibujar cuadrícula suave de fondo
    ctx.strokeStyle = '#e2e8f0';
    ctx.lineWidth = 0.6;
    const paso = 25;
    for (let x = 0; x <= canvas.width; x += paso) {
      ctx.beginPath();
      ctx.moveTo(x, 0);
      ctx.lineTo(x, canvas.height);
      ctx.stroke();
    }
    for (let y = 0; y <= canvas.height; y += paso) {
      ctx.beginPath();
      ctx.moveTo(0, y);
      ctx.lineTo(canvas.width, y);
      ctx.stroke();
    }

    // Dibujar las figuras recibidas del JSON
    figuras.forEach((f) => {
      if (!f.tipo) return;

      ctx.strokeStyle = f.color || '#3b82f6';
      ctx.fillStyle = f.color || '#3b82f6';
      ctx.lineWidth = 2.5;

      switch (f.tipo.toLowerCase()) {
        case 'rectangulo':
          if (f.relleno) {
            ctx.fillRect(f.x, f.y, f.ancho, f.alto);
          } else {
            ctx.strokeRect(f.x, f.y, f.ancho, f.alto);
          }
          break;

        case 'circulo':
          ctx.beginPath();
          const radio = (f.ancho || 40) / 2;
          ctx.arc(f.x + radio, f.y + radio, radio, 0, Math.PI * 2);
          if (f.relleno) {
            ctx.fill();
          } else {
            ctx.stroke();
          }
          break;

        case 'linea':
          ctx.beginPath();
          ctx.moveTo(f.x, f.y);
          ctx.lineTo(f.x2, f.y2);
          ctx.stroke();
          break;

        case 'texto':
          if (f.texto) {
            ctx.font = 'bold 16px "Segoe UI", sans-serif';
            ctx.fillText(f.texto, f.x, f.y);
          }
          break;

        default:
          break;
      }
    });
  }, [figuras]);

  return (
    <canvas
      ref={canvasRef}
      width={650}
      height={420}
      style={{
        backgroundColor: '#f8fafc',
        borderRadius: '8px',
        width: '100%',
        height: '100%',
        display: 'block',
        boxShadow: 'inset 0 2px 6px rgba(0, 0, 0, 0.1)',
      }}
    />
  );
}
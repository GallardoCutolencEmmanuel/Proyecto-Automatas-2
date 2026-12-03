package com.example;

import com.example.AnalizadorSintactico.*;
import java.util.*;

public class Interprete {

    private final Map<String, LED> leds = new LinkedHashMap<>();
    private final Map<String, Alarma> alarmas = new LinkedHashMap<>();
    private final Map<String, Ventilador> ventiladores = new LinkedHashMap<>();
    private final Map<String, BOTON> botones = new LinkedHashMap<>();
    private final Map<String, Variable> variables = new LinkedHashMap<>();
    private final Map<String, String> tiposVariables = new LinkedHashMap<>();
    private final Map<String, Notificacion> notificaciones = new LinkedHashMap<>();
    private final Map<String, Correo> correos = new LinkedHashMap<>();

    // Soporte adicional para enlazar Alarmas y Ventiladores a un BOTON
    private final Map<String, List<String>> enlacesExtraBoton = new HashMap<>();

    private final StringBuilder salidaEjecucion = new StringBuilder();
    private final List<String> notificacionesGeneradas = new ArrayList<>();
    private final List<String> correosEnviados = new ArrayList<>();

    public void ejecutar(List<Nodo> programa) throws Exception {
        for (Nodo nodo : programa) {
            ejecutarNodo(nodo);
        }
    }

    private void ejecutarNodo(Nodo nodo) throws Exception {
        if (nodo instanceof Declaracion dec) {
            ejecutarDeclaracion(dec);
        } else if (nodo instanceof ComandoControl cmd) {
            ejecutarComandoControl(cmd);
        } else if (nodo instanceof ComandoEnlazar cmd) {
            ejecutarComandoEnlazar(cmd);
        } else if (nodo instanceof ComandoPulsar cmd) {
            ejecutarComandoPulsar(cmd);
        } else if (nodo instanceof Consulta cmd) {
            ejecutarConsulta(cmd);
        } else if (nodo instanceof Listado cmd) {
            ejecutarListado(cmd);
        } else if (nodo instanceof AnalizadorSintactico.Notificacion cmd) {
            ejecutarNotificacion(cmd);
        } else if (nodo instanceof EnvioCorreo cmd) {
            ejecutarEnvioCorreo(cmd);
        } else if (nodo instanceof Asignacion cmd) {
            ejecutarAsignacion(cmd);
        } else if (nodo instanceof Condicional cmd) {
            ejecutarCondicional(cmd);
        } else if (nodo instanceof Repeticion cmd) {
            ejecutarRepeticion(cmd);
        }
    }

    private void ejecutarDeclaracion(Declaracion dec) {
        Map<TokenType, Object> campos = new HashMap<>();
        for (Campo c : dec.campos()) {
            campos.put(c.tipo(), c.valor());
        }

        String id = dec.nombre();

        switch (dec.tipo()) {
            case LED -> {
                String estado = campos.get(TokenType.ESTADO).toString().toUpperCase();
                leds.put(id, new LED(id, estado));
            }
            case ALARMA -> {
                String estado = campos.get(TokenType.ESTADO).toString().toUpperCase();
                boolean activada = estado.equals("ACTIVADA");
                alarmas.put(id, new Alarma(id, activada));
            }
            case VENTILADOR -> {
                String estado = campos.get(TokenType.ESTADO).toString().toUpperCase();
                boolean encendido = estado.equals("ENCENDIDO");
                ventiladores.put(id, new Ventilador(id, encendido));
            }
            case BOTON -> {
                String estado = campos.get(TokenType.ESTADO).toString().toUpperCase();
                botones.put(id, new BOTON(id, estado));
                enlacesExtraBoton.put(id, new ArrayList<>());
            }
            case VARIABLE -> {
                String tipo = campos.get(TokenType.TIPO).toString().toUpperCase();
                String valorStr = campos.get(TokenType.VALOR).toString();
                variables.put(id, new Variable(valorStr, tipo));
                tiposVariables.put(id, tipo);
            }
            case NOTIFICACION -> {
                String msg = campos.get(TokenType.MENSAJE).toString();
                notificaciones.put(id, new com.example.Notificacion(id, msg));
            }
            case CORREO -> {
                String dest = campos.get(TokenType.DESTINO).toString();
                correos.put(id, new Correo(id, dest));
            }
            default -> {}
        }
    }

    private void ejecutarComandoControl(ComandoControl cmd) {
        String id = cmd.destino();
        switch (cmd.accion()) {
            case ENCENDER -> {
                if (leds.containsKey(id)) {
                    salidaEjecucion.append(leds.get(id).encender()).append("\n");
                } else if (ventiladores.containsKey(id)) {
                    ventiladores.get(id).encender();
                    salidaEjecucion.append("[VENTILADOR ENCENDIDO] ").append(id).append("\n");
                }
            }
            case APAGAR -> {
                if (leds.containsKey(id)) {
                    salidaEjecucion.append(leds.get(id).apagar()).append("\n");
                } else if (ventiladores.containsKey(id)) {
                    ventiladores.get(id).apagar();
                    salidaEjecucion.append("[VENTILADOR APAGADO] ").append(id).append("\n");
                }
            }
            case ACTIVAR -> {
                if (alarmas.containsKey(id)) {
                    alarmas.get(id).activar();
                    salidaEjecucion.append("[ALARMA ACTIVADA] ").append(id).append("\n");
                }
            }
            case DESACTIVAR -> {
                if (alarmas.containsKey(id)) {
                    alarmas.get(id).desactivar();
                    salidaEjecucion.append("[ALARMA DESACTIVADA] ").append(id).append("\n");
                }
            }
            default -> {}
        }
    }

    private void ejecutarComandoEnlazar(ComandoEnlazar cmd) {
        String dispId = cmd.dispositivo();
        String botonId = cmd.boton();
        BOTON boton = botones.get(botonId);

        if (cmd.accion() == TokenType.ENLAZAR) {
            if (leds.containsKey(dispId)) {
                salidaEjecucion.append(boton.enlazar(leds.get(dispId))).append("\n");
            } else {
                List<String> extras = enlacesExtraBoton.get(botonId);
                if (extras.contains(dispId)) {
                    throw new IllegalArgumentException("Error semántico: El dispositivo '" + dispId + "' ya está enlazado al botón '" + botonId + "'.");
                }
                extras.add(dispId);
                salidaEjecucion.append("[ENLACE] El botón ").append(botonId).append(" controla a ").append(dispId).append("\n");
            }
        } else if (cmd.accion() == TokenType.DESENLAZAR) {
            if (leds.containsKey(dispId)) {
                salidaEjecucion.append(boton.desenlazar(leds.get(dispId))).append("\n");
            } else {
                List<String> extras = enlacesExtraBoton.get(botonId);
                if (!extras.remove(dispId)) {
                    throw new IllegalArgumentException("Error semántico: El dispositivo '" + dispId + "' no estaba enlazado al botón '" + botonId + "'.");
                }
                salidaEjecucion.append("[DESENLACE] ").append(dispId).append(" dejó de estar controlado por ").append(botonId).append("\n");
            }
        }
    }

    private void ejecutarComandoPulsar(ComandoPulsar cmd) {
        String botonId = cmd.boton();
        BOTON boton = botones.get(botonId);
        List<String> extras = enlacesExtraBoton.getOrDefault(botonId, Collections.emptyList());

        if (boton.getDispositivos().isEmpty() && extras.isEmpty()) {
            throw new IllegalArgumentException("Error semántico: El botón '" + botonId + "' no tiene dispositivos enlazados.");
        }

        if (!boton.getDispositivos().isEmpty()) {
            salidaEjecucion.append(boton.pulsar());
        } else {
            salidaEjecucion.append("[BOTÓN PULSADO] ").append(botonId).append("\n");
        }

        for (String extraId : extras) {
            if (alarmas.containsKey(extraId)) {
                Alarma a = alarmas.get(extraId);
                a.invertirEstado();
                salidaEjecucion.append("[ALARMA ").append(a.consultarEstado()).append("] ").append(extraId).append("\n");
            } else if (ventiladores.containsKey(extraId)) {
                Ventilador v = ventiladores.get(extraId);
                v.invertirEstado();
                salidaEjecucion.append("[VENTILADOR ").append(v.consultarEstado()).append("] ").append(extraId).append("\n");
            }
        }
    }

    private void ejecutarConsulta(Consulta cmd) {
        String id = cmd.variable();
        if (leds.containsKey(id)) {
            salidaEjecucion.append("[CONSULTA] ").append(leds.get(id).consultarEstado()).append("\n");
        } else if (alarmas.containsKey(id)) {
            salidaEjecucion.append("[CONSULTA] ALARMA: ").append(id).append(" | Estado: ").append(alarmas.get(id).consultarEstado()).append("\n");
        } else if (ventiladores.containsKey(id)) {
            salidaEjecucion.append("[CONSULTA] VENTILADOR: ").append(id).append(" | Estado: ").append(ventiladores.get(id).consultarEstado()).append("\n");
        } else if (botones.containsKey(id)) {
            BOTON b = botones.get(id);
            salidaEjecucion.append("[CONSULTA] ").append(b.consultar());
            for (String extra : enlacesExtraBoton.getOrDefault(id, Collections.emptyList())) {
                salidaEjecucion.append("- ").append(extra).append("\n");
            }
        } else if (variables.containsKey(id)) {
            salidaEjecucion.append("[CONSULTA] VARIABLE: ").append(id).append(" = ").append(obtenerValorVariable(id)).append("\n");
        }
    }

    private void ejecutarListado(Listado cmd) {
        switch (cmd.categoria()) {
            case DISPOSITIVOS -> {
                salidaEjecucion.append("=== LISTADO DE DISPOSITIVOS ===\n");
                leds.values().forEach(l -> salidaEjecucion.append("  LED -> ").append(l).append("\n"));
                alarmas.values().forEach(a -> salidaEjecucion.append("  ALARMA -> ID: ").append(a.getId()).append(" | Estado: ").append(a.consultarEstado()).append("\n"));
ventiladores.values().forEach(v -> salidaEjecucion.append("  VENTILADOR -> ID: ").append(v.getId()).append(" | Estado: ").append(v.consultarEstado()).append("\n"));
botones.values().forEach(b -> salidaEjecucion.append("  BOTON -> ").append(b).append("\n"));
}
case VARIABLES -> {
salidaEjecucion.append("=== LISTADO DE VARIABLES ===\n");
for (String id : variables.keySet()) {
salidaEjecucion.append("  ").append(id).append(" (").append(tiposVariables.get(id)).append(") = ").append(obtenerValorVariable(id)).append("\n");
}
}
case NOTIFICACIONES -> {
salidaEjecucion.append("=== LISTADO DE NOTIFICACIONES ===\n");
notificaciones.values().forEach(n -> salidaEjecucion.append("  ").append(n).append("\n"));
}
case CORREOS -> {
salidaEjecucion.append("=== LISTADO DE CORREOS ===\n");
correos.values().forEach(c -> salidaEjecucion.append("  ").append(c).append("\n"));
}
default -> {}
}
}
private void ejecutarNotificacion(AnalizadorSintactico.Notificacion cmd) {
String msg = cmd.mensaje();
String out;
if (notificaciones.containsKey(msg)) {
out = notificaciones.get(msg).notificar();
} else {
out = com.example.Notificacion.notificarDirecto(msg);
}
notificacionesGeneradas.add(out);
salidaEjecucion.append(out).append("\n");
}
private void ejecutarEnvioCorreo(EnvioCorreo cmd) {
String dest = cmd.destino();
String out;
if (correos.containsKey(dest)) {
out = correos.get(dest).enviar("Notificación automática de CommandFlow");
} else if (variables.containsKey(dest)) {
String email = String.valueOf(obtenerValorVariable(dest));
Correo temp = new Correo(email);
out = temp.enviar("Notificación automática de CommandFlow");
} else {
Correo temp = new Correo(dest);
out = temp.enviar("Notificación automática de CommandFlow");
}
correosEnviados.add(out);
salidaEjecucion.append(out).append("\n");
}
private void ejecutarAsignacion(Asignacion cmd) {
String id = cmd.variable();
Object val = evaluarExpresion(cmd.valor());
String tipo = tiposVariables.get(id);
variables.get(id).setVariable(String.valueOf(val), tipo);
salidaEjecucion.append("[ASIGNACIÓN] ").append(id).append(" = ").append(val).append("\n");
}
private void ejecutarCondicional(Condicional cmd) throws Exception {
Object cond = evaluarExpresion(cmd.condicion());
if (cond instanceof Boolean b && b) {
for (Nodo n : cmd.cuerpo()) {
ejecutarNodo(n);
}
}
}
private void ejecutarRepeticion(Repeticion cmd) throws Exception {
if (cmd.veces() <= 0) {
throw new IllegalArgumentException("Error semántico [Línea " + cmd.linea() + "]: El número de repeticiones debe ser positivo.");
}
for (int i = 0; i < cmd.veces(); i++) {
for (Nodo n : cmd.cuerpo()) {
ejecutarNodo(n);
}
}
}
private Object evaluarExpresion(Expresion expr) {
if (expr instanceof Literal lit) {
return lit.valor();
}
if (expr instanceof VariableRef ref) {
return obtenerValorVariable(ref.nombre());
}
if (expr instanceof Unaria un) {
Object val = evaluarExpresion(un.expr());
if (un.op() == TokenType.NO && val instanceof Boolean b) {
return !b;
}
}
if (expr instanceof Binaria bin) {
Object izq = evaluarExpresion(bin.izq());
Object der = evaluarExpresion(bin.der());
switch (bin.op()) {
case Y -> { return (Boolean) izq && (Boolean) der; }
case O -> { return (Boolean) izq || (Boolean) der; }
case EQUAL_EQUAL -> { return Objects.equals(izq, der); }
case BANG_EQUAL -> { return !Objects.equals(izq, der); }
case LESS -> { return toDouble(izq) < toDouble(der); }
case LESS_EQUAL -> { return toDouble(izq) <= toDouble(der); }
case GREATER -> { return toDouble(izq) > toDouble(der); }
case GREATER_EQUAL -> { return toDouble(izq) >= toDouble(der); }
default -> {}
}
}
return null;
}
private Object obtenerValorVariable(String id) {
Variable v = variables.get(id);
String tipo = tiposVariables.get(id);
return switch (tipo) {
case "ENTERO" -> v.getEntero();
case "DECIMAL" -> v.getDecimal();
case "BOOLEANO" -> v.getBooleano();
default -> v.getTexto();
};
}
private double toDouble(Object o) {
if (o instanceof Integer i) return i.doubleValue();
if (o instanceof Double d) return d;
return Double.parseDouble(o.toString());
}
// --- Reporte final para la interfaz ---
public String generarReporteResultados() {
StringBuilder sb = new StringBuilder();
sb.append("=== EJECUCIÓN DEL PROGRAMA ===\n");
sb.append(salidaEjecucion.length() > 0 ? salidaEjecucion : "(Sin instrucciones de salida)\n");
sb.append("\n=== ESTADO FINAL DE DISPOSITIVOS ===\n");
if (leds.isEmpty() && alarmas.isEmpty() && ventiladores.isEmpty() && botones.isEmpty()) {
sb.append("Ningún dispositivo declarado.\n");
} else {
leds.values().forEach(l -> sb.append("• LED ").append(l).append("\n"));
alarmas.values().forEach(a -> sb.append("• ALARMA ID: ").append(a.getId()).append(" | Estado: ").append(a.consultarEstado()).append("\n"));
ventiladores.values().forEach(v -> sb.append("• VENTILADOR ID: ").append(v.getId()).append(" | Estado: ").append(v.consultarEstado()).append("\n"));
botones.values().forEach(b -> sb.append("• BOTON ").append(b).append("\n"));
}
if (!variables.isEmpty()) {
sb.append("\n=== ESTADO FINAL DE VARIABLES ===\n");
for (String id : variables.keySet()) {
sb.append("• ").append(id).append(" = ").append(obtenerValorVariable(id)).append("\n");
}
}
return sb.toString();
}

    public String generarFigurasJson() {
        List<String> figuras = new ArrayList<>();
        int x = 25;
        int y = 25;
        int anchoTarjeta = 140;
        int altoTarjeta = 110;
        int espacioX = 155;
        int espacioY = 125;

        // 1. Dibujar LEDs
        for (LED led : leds.values()) {
            boolean on = led.getEstado().equals("ENCENDIDO");
            String colorFondo = on ? "#fef9c3" : "#e2e8f0";
            String colorFoco = on ? "#eab308" : "#94a3b8";
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"%s\",\"relleno\":true}", x, y, anchoTarjeta, altoTarjeta, colorFondo));
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"#64748b\",\"relleno\":false}", x, y, anchoTarjeta, altoTarjeta));
            figuras.add(String.format("{\"tipo\":\"circulo\",\"x\":%d,\"y\":%d,\"ancho\":36,\"color\":\"%s\",\"relleno\":true}", x + 52, y + 14, colorFoco));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"LED: %s\",\"color\":\"#0f172a\"}", x + 12, y + 72, escaparJson(led.getId())));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"%s\",\"color\":\"%s\"}", x + 12, y + 95, led.getEstado(), on ? "#ca8a04" : "#475569"));
            x += espacioX;
            if (x + anchoTarjeta > 640) { x = 25; y += espacioY; }
        }

        // 2. Dibujar Alarmas
        for (Alarma a : alarmas.values()) {
            boolean on = a.isActivada();
            String colorFondo = on ? "#fee2e2" : "#e2e8f0";
            String colorIcono = on ? "#ef4444" : "#94a3b8";
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"%s\",\"relleno\":true}", x, y, anchoTarjeta, altoTarjeta, colorFondo));
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"#64748b\",\"relleno\":false}", x, y, anchoTarjeta, altoTarjeta));
            figuras.add(String.format("{\"tipo\":\"circulo\",\"x\":%d,\"y\":%d,\"ancho\":36,\"color\":\"%s\",\"relleno\":true}", x + 52, y + 14, colorIcono));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"ALM: %s\",\"color\":\"#0f172a\"}", x + 12, y + 72, escaparJson(a.getId())));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"%s\",\"color\":\"%s\"}", x + 12, y + 95, a.consultarEstado(), on ? "#dc2626" : "#475569"));
            x += espacioX;
            if (x + anchoTarjeta > 640) { x = 25; y += espacioY; }
        }

        // 3. Dibujar Ventiladores
        for (Ventilador v : ventiladores.values()) {
            boolean on = v.isEncendido();
            String colorFondo = on ? "#dbeafe" : "#e2e8f0";
            String colorIcono = on ? "#0ea5e9" : "#94a3b8";
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"%s\",\"relleno\":true}", x, y, anchoTarjeta, altoTarjeta, colorFondo));
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"#64748b\",\"relleno\":false}", x, y, anchoTarjeta, altoTarjeta));
            figuras.add(String.format("{\"tipo\":\"circulo\",\"x\":%d,\"y\":%d,\"ancho\":36,\"color\":\"%s\",\"relleno\":true}", x + 52, y + 14, colorIcono));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"VEN: %s\",\"color\":\"#0f172a\"}", x + 12, y + 72, escaparJson(v.getId())));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"%s\",\"color\":\"%s\"}", x + 12, y + 95, v.consultarEstado(), on ? "#0284c7" : "#475569"));
            x += espacioX;
            if (x + anchoTarjeta > 640) { x = 25; y += espacioY; }
        }

        // 4. Dibujar Botones
        for (BOTON b : botones.values()) {
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"#ede9fe\",\"relleno\":true}", x, y, anchoTarjeta, altoTarjeta));
            figuras.add(String.format("{\"tipo\":\"rectangulo\",\"x\":%d,\"y\":%d,\"ancho\":%d,\"alto\":%d,\"color\":\"#7c3aed\",\"relleno\":false}", x, y, anchoTarjeta, altoTarjeta));
            figuras.add(String.format("{\"tipo\":\"circulo\",\"x\":%d,\"y\":%d,\"ancho\":36,\"color\":\"#8b5cf6\",\"relleno\":true}", x + 52, y + 14, "#8b5cf6"));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"BTN: %s\",\"color\":\"#0f172a\"}", x + 12, y + 72, escaparJson(b.getId())));
            figuras.add(String.format("{\"tipo\":\"texto\",\"x\":%d,\"y\":%d,\"texto\":\"%s\",\"color\":\"#6d28d9\"}", x + 12, y + 95, b.getEstado()));
            x += espacioX;
            if (x + anchoTarjeta > 640) { x = 25; y += espacioY; }
        }

        if (figuras.isEmpty()) {
            figuras.add("{\"tipo\":\"texto\",\"x\":30,\"y\":50,\"texto\":\"Programa ejecutado sin dispositivos graficos.\",\"color\":\"#334155\"}");
        }

        return "[" + String.join(",", figuras) + "]";
    }

    public String getSalidaConsola() {
        return salidaEjecucion.toString();
    }

    private String escaparJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

}

package com.example;

import com.example.AnalizadorSintactico.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalizadorSemantico {

    private final TablaSimbolos tabla;
    private final List<String> errores = new ArrayList<>();

    public AnalizadorSemantico() {
        this.tabla = new TablaSimbolos();
    }

    public void analizar(List<Nodo> programa) {
        for (Nodo nodo : programa) {
            try {
                analizarNodo(nodo);
            } catch (Exception e) {
                errores.add(e.getMessage());
            }
        }
    }

    public List<String> getErrores() { return errores; }
    public boolean tieneErrores() { return !errores.isEmpty(); }
    public TablaSimbolos getTabla() { return tabla; }

    // distribuidor
    // decide que tipo de instruccion se va a revisar
    private void analizarNodo(Nodo nodo) throws Exception {
        if (nodo instanceof Declaracion dec) {
            analizarDeclaracion(dec);
        } else if (nodo instanceof ComandoControl cmd) {
            analizarComandoControl(cmd);
        } else if (nodo instanceof ComandoEnlazar cmd) {
            analizarComandoEnlazar(cmd);
        } else if (nodo instanceof ComandoPulsar cmd) {
            analizarComandoPulsar(cmd);
        } else if (nodo instanceof Consulta cmd) {
            analizarConsulta(cmd);
        } else if (nodo instanceof Listado) {
            // los listados no necesitan revision extra
        } else if (nodo instanceof Notificacion) {
            // el mensaje ya viene como texto desde el sintactico
        } else if (nodo instanceof EnvioCorreo cmd) {
            analizarEnvioCorreo(cmd);
        } else if (nodo instanceof Asignacion cmd) {
            analizarAsignacion(cmd);
        } else if (nodo instanceof Condicional cmd) {
            analizarCondicional(cmd);
        } else if (nodo instanceof Repeticion cmd) {
            analizarRepeticion(cmd);
        }
    }

    // declaraciones
    private void analizarDeclaracion(Declaracion dec) throws Exception {
        Map<TokenType, Object> camposMap = new HashMap<>();
        for (Campo c : dec.campos()) {
            camposMap.put(c.tipo(), c.valor());
        }

        switch (dec.tipo()) {
            case VARIABLE -> {
                if (!camposMap.containsKey(TokenType.TIPO)) {
                    throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                            "la variable '" + dec.nombre() + "' debe tener un campo tipo.");
                }
                if (!camposMap.containsKey(TokenType.VALOR)) {
                    throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                            "la variable '" + dec.nombre() + "' debe tener un campo valor.");
                }
                validarValorVariable(camposMap, dec);
            }
            case LED, VENTILADOR, ALARMA, BOTON -> {
                if (!camposMap.containsKey(TokenType.ESTADO)) {
                    throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                            "el dispositivo '" + dec.nombre() + "' debe tener un campo estado.");
                }
            }
            case NOTIFICACION -> {
                if (!camposMap.containsKey(TokenType.MENSAJE)) {
                    throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                            "la notificacion '" + dec.nombre() + "' debe tener un campo mensaje.");
                }
            }
            case CORREO -> {
                if (!camposMap.containsKey(TokenType.DESTINO)) {
                    throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                            "el correo '" + dec.nombre() + "' debe tener un campo destino.");
                }
                Object destino = camposMap.get(TokenType.DESTINO);
                validarFormatoCorreo(destino != null ? destino.toString() : "", dec.linea(), dec.columna());
            }
             default -> {
                // Si llega un tipo de declaración no esperado, lo ignoramos o lanzamos error
                // Como es una declaracion si no es ninguno de los anteriores probablemente sea un error
                throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                        "tipo de declaracion no soportada: " + dec.tipo());
            }
        }

        tabla.declarar(new TablaSimbolos.Simbolo(dec.tipo(), dec.nombre(), camposMap, dec.linea(), dec.columna()));
    }

    // revisa que el valor corresponda al tipo de la variable
    private void validarValorVariable(Map<TokenType, Object> campos, Declaracion dec) throws Exception {
        TokenType tipoVar = convertirATipo(campos.get(TokenType.TIPO));
        Object valor = campos.get(TokenType.VALOR);

        if (tipoVar == TokenType.ENTERO) {
            if (!(valor instanceof Integer)) {
                throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                        "la variable '" + dec.nombre() + "' es entero pero el valor no es un numero entero.");
            }
        } else if (tipoVar == TokenType.DECIMAL) {
            if (!(valor instanceof Integer) && !(valor instanceof Double)) {
                throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                        "la variable '" + dec.nombre() + "' es decimal pero el valor no es numerico.");
            }
        } else if (tipoVar == TokenType.TEXTO) {
            if (!(valor instanceof String)) {
                throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                        "la variable '" + dec.nombre() + "' es texto pero el valor no es una cadena.");
            }
        } else if (tipoVar == TokenType.BOOLEANO) {
            if (!(valor instanceof Boolean)) {
                throw new Exception("error semantico [linea " + dec.linea() + ", columna " + dec.columna() + "]: " +
                        "la variable '" + dec.nombre() + "' es booleano pero el valor no es un booleano.");
            }
            
        }
    }

    // comandos de control
    private void analizarComandoControl(ComandoControl cmd) throws Exception {
        TablaSimbolos.Simbolo s = tabla.obtener(cmd.destino(), cmd.linea(), cmd.columna());

        switch (cmd.accion()) {
            case ENCENDER, APAGAR -> {
                if (s.tipoDeclaracion != TokenType.LED && s.tipoDeclaracion != TokenType.VENTILADOR) {
                    throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                            "no se puede " + cmd.accion() + " '" + cmd.destino() + "' porque no es un led o ventilador.");
                }
            }
            case ACTIVAR, DESACTIVAR -> {
                if (s.tipoDeclaracion != TokenType.ALARMA) {
                    throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                            "no se puede " + cmd.accion() + " '" + cmd.destino() + "' porque no es una alarma.");
                }
            }
             default -> {
                throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                        "accion de control no soportada: " + cmd.accion());
            }
        }
    }

    // enlazar y desenlazar
    private void analizarComandoEnlazar(ComandoEnlazar cmd) throws Exception {
        TablaSimbolos.Simbolo dispositivo = tabla.obtener(cmd.dispositivo(), cmd.linea(), cmd.columna());
        TablaSimbolos.Simbolo boton = tabla.obtener(cmd.boton(), cmd.linea(), cmd.columna());

        if (boton.tipoDeclaracion != TokenType.BOTON) {
            throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                    "'" + cmd.boton() + "' no es un boton y no puede usarse para enlazar.");
        }
        if (dispositivo.tipoDeclaracion != TokenType.LED &&
            dispositivo.tipoDeclaracion != TokenType.VENTILADOR &&
            dispositivo.tipoDeclaracion != TokenType.ALARMA) {
            throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                    "'" + cmd.dispositivo() + "' no es un dispositivo controlable (led, ventilador o alarma).");
        }
    }

    // pulsar
    private void analizarComandoPulsar(ComandoPulsar cmd) throws Exception {
        TablaSimbolos.Simbolo s = tabla.obtener(cmd.boton(), cmd.linea(), cmd.columna());
        if (s.tipoDeclaracion != TokenType.BOTON) {
            throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                    "'" + cmd.boton() + "' no es un boton.");
        }
    }

    // consulta
    private void analizarConsulta(Consulta cmd) throws Exception {
        tabla.obtener(cmd.variable(), cmd.linea(), cmd.columna());
    }

    // envio de correo
    private void analizarEnvioCorreo(EnvioCorreo cmd) throws Exception {
        if (tabla.existe(cmd.destino())) {
            TablaSimbolos.Simbolo s = tabla.obtener(cmd.destino(), cmd.linea(), cmd.columna());
            if (s.tipoDeclaracion != TokenType.CORREO && s.tipoDeclaracion != TokenType.VARIABLE) {
                throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                        "'" + cmd.destino() + "' no es un correo ni una variable valida para enviar.");
            }
            if (s.tipoDeclaracion == TokenType.VARIABLE) {
                TokenType tipoVar = convertirATipo(s.getCampo(TokenType.TIPO));
                if (tipoVar != TokenType.TEXTO) {
                    throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                            "la variable '" + cmd.destino() + "' debe ser de tipo texto para usarse como destino de correo.");
                }
            }
        } else {
            validarFormatoCorreo(cmd.destino(), cmd.linea(), cmd.columna());
        }
    }

    // asignacion
    private void analizarAsignacion(Asignacion cmd) throws Exception {
        TablaSimbolos.Simbolo s = tabla.obtener(cmd.variable(), cmd.linea(), cmd.columna());

        if (s.tipoDeclaracion != TokenType.VARIABLE) {
            throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                    "solo se puede asignar a variables, pero '" + cmd.variable() + "' es un " + s.tipoDeclaracion + ".");
        }

        TokenType tipoExpr = obtenerTipoExpresion(cmd.valor());
        TokenType tipoVar = convertirATipo(s.getCampo(TokenType.TIPO));

        if (tipoVar != tipoExpr) {
            // permitir asignar entero a decimal
            if (tipoVar == TokenType.DECIMAL && tipoExpr == TokenType.ENTERO) return;
            throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                    "no se puede asignar un valor de tipo " + tipoExpr + " a la variable '" + cmd.variable() + "' de tipo " + tipoVar + ".");
        }
    }

    // condicional y repeticion
    private void analizarCondicional(Condicional cmd) throws Exception {
        TokenType tipoCond = obtenerTipoExpresion(cmd.condicion());
        if (tipoCond != TokenType.BOOLEANO) {
            throw new Exception("error semantico [linea " + cmd.linea() + ", columna " + cmd.columna() + "]: " +
                    "la condicion del si debe ser booleana, se encontro " + tipoCond + ".");
        }
        for (Nodo n : cmd.cuerpo()) {
            analizarNodo(n);
        }
    }

    private void analizarRepeticion(Repeticion cmd) throws Exception {
        for (Nodo n : cmd.cuerpo()) {
            analizarNodo(n);
        }
    }

    // ayudantes
    // convierte un texto como entero o texto al tipo de token correspondiente
    private TokenType convertirATipo(Object obj) throws Exception {
        if (obj == null) {
            throw new Exception("error semantico: falta el campo tipo.");
        }
        if (obj instanceof TokenType tt) {
            return tt;
        }
        try {
            return TokenType.valueOf(obj.toString().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new Exception("error semantico: tipo de variable desconocido '" + obj + "'.");
        }
    }

    // revisa que tipo de dato devuelve una expresion
    private TokenType obtenerTipoExpresion(Expresion expr) throws Exception {
        if (expr instanceof Literal lit) {
            if (lit.valor() instanceof Integer) return TokenType.ENTERO;
            if (lit.valor() instanceof Double) return TokenType.DECIMAL;
            if (lit.valor() instanceof String) return TokenType.TEXTO;
            if (lit.valor() instanceof Boolean) return TokenType.BOOLEANO;
            throw new Exception("error semantico: literal de tipo desconocido.");
        }
        if (expr instanceof VariableRef ref) {
            TablaSimbolos.Simbolo s = tabla.obtener(ref.nombre(), ref.linea(), ref.columna());
            if (s.tipoDeclaracion != TokenType.VARIABLE) {
                throw new Exception("error semantico [linea " + ref.linea() + ", columna " + ref.columna() + "]: " +
                        "'" + ref.nombre() + "' no es una variable.");
            }
            return convertirATipo(s.getCampo(TokenType.TIPO));
        }
        if (expr instanceof Binaria bin) {
            TokenType izq = obtenerTipoExpresion(bin.izq());
            TokenType der = obtenerTipoExpresion(bin.der());
            switch (bin.op()) {
                case Y, O -> {
                    if (izq != TokenType.BOOLEANO || der != TokenType.BOOLEANO) {
                        throw new Exception("error semantico [linea " + bin.linea() + ", columna " + bin.columna() + "]: " +
                                "los operadores y/o requieren operandos booleanos.");
                    }
                    return TokenType.BOOLEANO;
                }
                case EQUAL_EQUAL, BANG_EQUAL -> {
                    if (izq != der) {
                        throw new Exception("error semantico [linea " + bin.linea() + ", columna " + bin.columna() + "]: " +
                                "no se pueden comparar tipos diferentes: " + izq + " y " + der + ".");
                    }
                    return TokenType.BOOLEANO;
                }
                case LESS, LESS_EQUAL, GREATER, GREATER_EQUAL -> {
                    if ((izq != TokenType.ENTERO && izq != TokenType.DECIMAL) ||
                        (der != TokenType.ENTERO && der != TokenType.DECIMAL)) {
                        throw new Exception("error semantico [linea " + bin.linea() + ", columna " + bin.columna() + "]: " +
                                "las comparaciones de orden requieren tipos numericos.");
                    }
                    return TokenType.BOOLEANO;
                }
                default -> throw new Exception("operador no soportado en expresiones: " + bin.op());
            }
        }
        if (expr instanceof Unaria un) {
            TokenType tipo = obtenerTipoExpresion(un.expr());
            if (un.op() == TokenType.NO && tipo != TokenType.BOOLEANO) {
                throw new Exception("error semantico [linea " + un.linea() + ", columna " + un.columna() + "]: " +
                        "el operador no requiere un booleano.");
            }
            return tipo;
        }
        throw new Exception("error semantico: expresion no reconocida.");
    }

    // revisa que un correo tenga arroba y punto
    private void validarFormatoCorreo(String correo, int linea, int columna) throws Exception {
        if (correo == null || !correo.contains("@") || !correo.contains(".")) {
            throw new Exception("error semantico [linea " + linea + ", columna " + columna + "]: " +
                    "la direccion de correo '" + correo + "' no es valida (debe contener '@' y '.').");
        }
    }
}
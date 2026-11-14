package com.example;

public enum TokenType {

    // ---------- Literales ----------
    INT_NUMBER,        // 10
    DECIMAL_NUMBER,    // 25.5
    STRING,            // "Sistema iniciado"
    VERDADERO,         // literal booleano
    FALSO,             // literal booleano

    // ---------- Identificadores ----------
    IDENTIFIER,        // led1, alarma_principal, contador

    // ---------- Declaraciones (después de '/') ----------
    LED,
    ALARMA,
    VENTILADOR,
    BOTON,
    VARIABLE,
    NOTIFICACION,
    CORREO,

    // ---------- Campos de declaración ----------
    ESTADO,
    TIPO,
    VALOR,
    MENSAJE,
    DESTINO,

    // ---------- Estados de dispositivos ----------
    ENCENDIDO,         // LED / VENTILADOR
    APAGADO,           // LED / VENTILADOR
    ACTIVADA,          // ALARMA
    DESACTIVADA,       // ALARMA
    ACTIVO,            // BOTON
    INACTIVO,          // BOTON

    // ---------- Tipos de variable ----------
    ENTERO,
    DECIMAL,
    TEXTO,
    BOOLEANO,

    // ---------- Comandos de control individual ----------
    ENCENDER,
    APAGAR,
    ACTIVAR,
    DESACTIVAR,

    // ---------- Comandos del BOTON ----------
    ENLAZAR,
    DESENLAZAR,
    PULSAR,
    CON,

    // ---------- Consultas ----------
    CONSULTAR,
    LISTAR,
    DISPOSITIVOS,
    VARIABLES,
    NOTIFICACIONES,
    CORREOS,

    // ---------- Notificación y correo ----------
    NOTIFICAR,
    ENVIAR,

    // ---------- Asignación ----------
    ASIGNAR,

    // ---------- Estructuras de control ----------
    SI,
    ENTONCES,
    NO,        // también es el operador lógico NO
    FIN,
    REPETIR,
    VECES,

    // ---------- Operadores lógicos ----------
    Y,
    O,

    // ---------- Operadores de comparación ----------
    EQUAL_EQUAL,     // ==
    BANG_EQUAL,      // !=
    LESS,            // <
    LESS_EQUAL,      // <=
    GREATER,         // >
    GREATER_EQUAL,   // >=

    // ---------- Operador de asignación ----------
    EQUAL,           // =

    // ---------- Símbolos ----------
    SLASH,           // /  (inicio de declaración)
    COLON,           // :  (separa campos)
    COMMA,           // ,  (finaliza declaración/instrucción)

    // ---------- Especiales ----------
    EOF,             // fin de archivo
    ERROR            // token inválido (para recuperación)
}
package com.proyectadas;

public enum Tipo {
    TRISTE("Triste", 0x6f93d6, new String[]{
            "Todos duermen. Yo pienso.", "Dijo cinco minutos. Fue en 2023.", "Guardé su lugar. Nunca volvió a entrar.",
            "Me dejó en visto hasta el creeper.", "Construí dos camas. Uso una.", "No era el lag. Se quería ir.",
            "Aprendí a minar solo.", "El mapa sigue marcando su casa."}),
    LASER("Láser", 0xff3b30, new String[]{
            "BASTA.", "Ahora van a ver.", "Me cansé de ser bueno.", "Última advertencia.",
            "¿Quién tocó mi cofre?", "Visión activada.", "No parpadeen."}),
    SIGMA("Sigma", 0xf0c040, new String[]{
            "El lobo no pregunta. El lobo... es lobo.", "Si te caés, ya estás en el piso.", "Yo no corro. Camino rápido.",
            "El que mina de noche, mina de noche.", "Ladrillo por ladrillo, son ladrillos.",
            "Sin dolor no hay... ¿qué era?", "Mi silencio tiene silencio."}),
    FURIA("Furia", 0xff7a18, new String[]{
            "¡ERA MI ÚLTIMO DIAMANTE!", "¡NO ME HABLEN!", "¡¿OTRA VEZ LAVA?!", "¡Se comieron mi pastel!",
            "¡CUENTEN HASTA TRES!", "¡Estoy CALMADO!", "¡Ese esqueleto ya me conoce!"}),
    AMOR("Enamorada", 0xff6fae, new String[]{
            "Ese aldeano me miró la nariz.", "Sos el cobre de mi óxido.", "Te daría mi último pan.",
            "Contigo hasta el Nether.", "Me tradeó el corazón.", "Tus ojos: dos bloques de lapislázuli.",
            "¿Y si ponemos las camas juntas?"}),
    VACIO("Vacío", 0x9a5cff, new String[]{
            "¿Quién puso el primer bloque?", "¿Las ovejas sueñan con lana?", "Si nadie me renderiza, ¿existo?",
            "¿A dónde va la comida que no como?", "El End no es el final.", "Soy un cubo entre cubos.",
            "¿Y si yo soy el mob?"});

    public final String nombre;
    public final int color;
    public final String[] frases;

    Tipo(String nombre, int color, String[] frases) {
        this.nombre = nombre;
        this.color = color;
        this.frases = frases;
    }
}

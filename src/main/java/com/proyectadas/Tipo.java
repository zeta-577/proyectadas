package com.proyectadas;

public enum Tipo {
    TRISTE("Triste", 0x6f93d6, new String[]{
            "No llovía. Era yo.",
            "Le di mi mundo. Ni siquiera lo abrió.",
            "Sonrío para que no pregunten los aldeanos.",
            "Volví al spawn. Ahí todavía éramos amigos.",
            "Hay cofres que es mejor no abrir.",
            "Me acostumbré al sonido de una sola pisada.",
            "No me perdí. Nadie me está buscando.",
            "El silencio de la mina ya me conoce."}),
    LASER("Láser", 0xff3b30, new String[]{
            "Mirame a los ojos. Si podés.",
            "Se terminó la paciencia.",
            "No fue un aviso. Fue el último.",
            "Despertaron algo que dormía.",
            "Cada bloque recordará este día.",
            "Yo no apunto. Sentencio.",
            "Ahora sí me ven."}),
    SIGMA("Sigma", 0xf0c040, new String[]{
            "Mientras duermen, yo pico piedra.",
            "No sigo caminos. Los pavimento.",
            "La corona pesa. Mi cuello más.",
            "Perdí batallas. Jamás la postura.",
            "No compito. Ni se anotaron bien.",
            "El león no le pide permiso a la puerta.",
            "Forjado en lava, templado en balde."}),
    FURIA("Furia", 0xff7a18, new String[]{
            "¡EL NETHER ME PIDIÓ PERMISO!",
            "¡QUE TIEMBLE EL BEDROCK!",
            "¡HOY NO QUEDA NADIE SENTADO!",
            "¡SIENTAN MI IRA CUADRADA!",
            "¡NI EL WARDEN ME CALLA!",
            "¡ROMPIERON LA ÚLTIMA REGLA!",
            "¡ARDA TODO MENOS MI CASA!"}),
    AMOR("Enamorada", 0xff6fae, new String[]{
            "Mi corazón hizo ruido de level up.",
            "Sos mi tótem: sin vos no revivo.",
            "Por vos cruzo el End sin elytra.",
            "Entre tantos cubos, justo vos.",
            "Brillás más que mi primer diamante.",
            "Se me cayó el inventario al verte.",
            "Que este chunk nunca se descargue."}),
    VACIO("Vacío", 0x9a5cff, new String[]{
            "Miré al vacío. Me pidió espacio.",
            "Cada semilla guarda un yo que no fui.",
            "Las estrellas son píxeles que se rindieron.",
            "Más allá del borde del mundo, sigo yo.",
            "El tiempo pasa aunque nadie pique.",
            "Somos partículas esperando desaparecer.",
            "Escuché al End respirar."}),
    ULTRA("PODER AL 100%", 0x40e8ff, new String[]{
            "PROYECCIÓN AL CIEN POR CIENTO",
            "ESTE ES MI VERDADERO PODER",
            "NO QUEDA NADA QUE CONTENER",
            "EL CIELO SE ABRE ANTE MÍ",
            "UN SOLO DISPARO. TODO LO QUE SENTÍ."});

    public final String nombre;
    public final int color;
    public final String[] frases;

    Tipo(String nombre, int color, String[] frases) {
        this.nombre = nombre;
        this.color = color;
        this.frases = frases;
    }
}

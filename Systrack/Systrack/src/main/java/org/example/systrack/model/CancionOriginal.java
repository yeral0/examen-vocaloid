package org.example.systrack.model;

public class CancionOriginal extends Cancion implements IPriorizable {

    public static final String[] PLATAFORMAS = {"YouTube", "Nico Nico", "Spotify", "SoundCloud"};

    // atributos propios
    private int bpm;
    private String plataforma;

    public CancionOriginal(int codigo, String titulo, int anio, int duracion, int puntuacion,
                           String favorito, String estado, Coleccion coleccion,
                           int bpm, String plataforma) {
        super(codigo, titulo, anio, duracion, puntuacion, favorito, estado, coleccion);
        setBpm(bpm);
        setPlataforma(plataforma);
    }

    // puntuacion x 2, mas 3 si es favorita
    @Override
    public int calcularPuntaje() {
        int puntaje = getPuntuacion() * 2;
        if (esFavorito()) {
            puntaje = puntaje + 3;
        }
        return puntaje;
    }

    @Override
    public String getTipo() {
        return "Original";
    }

    public int getBpm() {
        return bpm;
    }

    public void setBpm(int bpm) {
        this.bpm = Validar.rango(bpm, 40, 250, "BPM");
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = Validar.lista(plataforma, PLATAFORMAS, "plataforma de publicación");
    }
}

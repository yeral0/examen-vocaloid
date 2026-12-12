package org.example.systrack.model;

public class CoverRemix extends Cancion implements IPriorizable {

    public static final String[] TIPOS_VERSION = {"Cover", "Remix", "Arreglo"};

    // atributos propios
    private String creador, tipoVersion;

    public CoverRemix(int codigo, String titulo, int anio, int duracion, int puntuacion,
                      String favorito, String estado, Coleccion coleccion,
                      String creador, String tipoVersion) {
        super(codigo, titulo, anio, duracion, puntuacion, favorito, estado, coleccion);
        setCreador(creador);
        setTipoVersion(tipoVersion);
    }

    // puntuacion x 2, mas 1 si es favorita
    @Override
    public int calcularPuntaje() {
        int puntaje = getPuntuacion() * 2;
        if (esFavorito()) {
            puntaje = puntaje + 1;
        }
        return puntaje;
    }

    @Override
    public String getTipo() {
        return "Cover/Remix";
    }

    public String getCreador() {
        return creador;
    }

    public void setCreador(String creador) {
        this.creador = Validar.texto(creador, "creador de la versión");
    }

    public String getTipoVersion() {
        return tipoVersion;
    }

    public void setTipoVersion(String tipoVersion) {
        this.tipoVersion = Validar.lista(tipoVersion, TIPOS_VERSION, "tipo de versión");
    }
}

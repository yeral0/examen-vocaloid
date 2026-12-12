package org.example.systrack.model;

// clase abstracta (C1)
public abstract class Cancion {

    public static final String[] ESTADOS = {"Registrada", "Destacada", "Archivada"};
    public static final String[] FAVORITO = {"Sí", "No"};

    // atributos comunes
    private int codigo, anio, duracion, puntuacion;
    private String titulo, favorito, estado;
    private Coleccion coleccion;

    // constructor
    public Cancion(int codigo, String titulo, int anio, int duracion, int puntuacion,
                   String favorito, String estado, Coleccion coleccion) {
        setCodigo(codigo);
        setTitulo(titulo);
        setAnio(anio);
        setDuracion(duracion);
        setPuntuacion(puntuacion);
        setFavorito(favorito);
        setEstado(estado);
        setColeccion(coleccion);
    }

    // cada tipo calcula su puntaje a su manera (C2, polimorfismo)
    public abstract int calcularPuntaje();

    // nombre del tipo
    public abstract String getTipo();

    // para la tabla
    public int getPuntaje() {
        return calcularPuntaje();
    }

    public String getNombreColeccion() {
        if (coleccion == null) {
            return "";
        }
        return coleccion.getNombre();
    }

    public boolean esFavorito() {
        return favorito.equals("Sí");
    }

    // getters and setters (con validacion)
    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = Validar.rango(codigo, 1, Integer.MAX_VALUE, "código (entero positivo)");
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = Validar.texto(titulo, "título");
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = Validar.rango(anio, 2007, 2026, "año de publicación");
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        this.duracion = Validar.rango(duracion, 1, 1800, "duración (segundos)");
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) {
        this.puntuacion = Validar.rango(puntuacion, 1, 5, "puntuación personal");
    }

    public String getFavorito() {
        return favorito;
    }

    public void setFavorito(String favorito) {
        this.favorito = Validar.lista(favorito, FAVORITO, "favorito");
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = Validar.lista(estado, ESTADOS, "estado");
    }

    public Coleccion getColeccion() {
        return coleccion;
    }

    public void setColeccion(Coleccion coleccion) {
        if (coleccion == null) {
            throw new ValidacionException("Debe seleccionar una colección.");
        }
        this.coleccion = coleccion;
    }
}

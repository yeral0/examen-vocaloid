package org.example.systrack.model;

public class Coleccion {

    public static final String[] CATEGORIAS = {"Favoritas", "Clásicos", "Electrónica", "Otras"};

    // atributos
    private int idColeccion;
    private String nombre, descripcion, categoria;

    // constructor
    public Coleccion(int idColeccion, String nombre, String descripcion, String categoria) {
        this.idColeccion = idColeccion;
        setNombre(nombre);
        setDescripcion(descripcion);
        setCategoria(categoria);
    }

    // getters and setters
    public int getIdColeccion() {
        return idColeccion;
    }

    public void setIdColeccion(int idColeccion) {
        this.idColeccion = idColeccion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validar.texto(nombre, "nombre de la colección");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = Validar.texto(descripcion, "descripción de la colección");
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = Validar.lista(categoria, CATEGORIAS, "categoría de la colección");
    }

    // para que el ComboBox muestre el nombre
    @Override
    public String toString() {
        return nombre;
    }
}

package com.example.agendacontactos;

public class Contacto {
    public String id;
    public String nombre;
    public String telefono;

    public Contacto() {
        // Constructor vacío requerido por Firebase
    }

    public Contacto(String id, String nombre, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return "Nombre: "+ nombre + "\nTel: " + telefono + "\n-----------------";
    }
}

package modelo;

import java.time.LocalDate;

/**
 * Una fila de la tabla mecanicos (criterio g). Un atributo por columna.
 * El teléfono es opcional: si en la BD es NULL, aquí vale null.
 */
public class Mecanico {

    private int id;
    private String nombre;
    private String especialidad;     // MOTOR | ELECTRICIDAD | SUSPENSION | GENERAL
    private String telefono;         // puede ser null
    private LocalDate fechaAlta;
    private int numReparaciones;     // contador que actualiza la transacción (criterio j)

    public Mecanico() {
    }

    public Mecanico(int id, String nombre, String especialidad, String telefono,
                    LocalDate fechaAlta, int numReparaciones) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
        this.numReparaciones = numReparaciones;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDate getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(LocalDate fechaAlta) { this.fechaAlta = fechaAlta; }

    public int getNumReparaciones() { return numReparaciones; }
    public void setNumReparaciones(int numReparaciones) { this.numReparaciones = numReparaciones; }

    @Override
    public String toString() {
        return "Mecanico [id=" + id + ", nombre=" + nombre + ", especialidad=" + especialidad
                + ", telefono=" + (telefono == null ? "(sin teléfono)" : telefono)
                + ", fechaAlta=" + fechaAlta + ", numReparaciones=" + numReparaciones + "]";
    }
}

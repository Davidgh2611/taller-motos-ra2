package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Una fila de la tabla reparaciones (criterio g). Un atributo por columna.
 * Los kilómetros son opcionales: se usa Integer (y no int) para poder guardar null.
 */
public class Reparacion {

    private int id;
    private String matricula;
    private String moto;
    private LocalDate fechaEntrada;
    private Integer kilometros;      // null si no se anotaron (columna opcional)
    private BigDecimal importe;      // BigDecimal: el dinero no se guarda en double
    private String estado;           // PENDIENTE | EN_CURSO | TERMINADA
    private int idMecanico;          // en la BD es una clave foránea; aquí, el id del mecánico

    public Reparacion() {
    }

    public Reparacion(int id, String matricula, String moto, LocalDate fechaEntrada, Integer kilometros,
                      BigDecimal importe, String estado, int idMecanico) {
        this.id = id;
        this.matricula = matricula;
        this.moto = moto;
        this.fechaEntrada = fechaEntrada;
        this.kilometros = kilometros;
        this.importe = importe;
        this.estado = estado;
        this.idMecanico = idMecanico;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getMoto() { return moto; }
    public void setMoto(String moto) { this.moto = moto; }

    public LocalDate getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(LocalDate fechaEntrada) { this.fechaEntrada = fechaEntrada; }

    public Integer getKilometros() { return kilometros; }
    public void setKilometros(Integer kilometros) { this.kilometros = kilometros; }

    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getIdMecanico() { return idMecanico; }
    public void setIdMecanico(int idMecanico) { this.idMecanico = idMecanico; }

    @Override
    public String toString() {
        return "Reparacion [id=" + id + ", matricula=" + matricula + ", moto=" + moto
                + ", fechaEntrada=" + fechaEntrada
                + ", km=" + (kilometros == null ? "(sin anotar)" : kilometros)
                + ", importe=" + importe + " €, estado=" + estado + ", idMecanico=" + idMecanico + "]";
    }
}

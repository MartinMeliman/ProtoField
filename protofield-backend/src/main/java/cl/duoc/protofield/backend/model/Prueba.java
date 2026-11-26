package cl.duoc.protofield.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Una prueba eléctrica del historial (la misma que la app guarda en Room).
 * El id NO se genera aquí: viene desde la app, así la prueba tiene el mismo id
 * en el teléfono y en el servidor, y editar o eliminar apuntan siempre a la misma.
 */
@Entity
@Table(name = "pruebas")
public class Prueba {

    @Id
    @NotNull(message = "El id es obligatorio")
    private Long id;

    @NotNull(message = "El equipo es obligatorio")
    private Long equipoId;

    private String codigoEquipo;      // ej: TR-001, para mostrar el historial sin buscar el equipo

    private Long visitaId;            // puede ser null si la prueba se hizo fuera de una visita

    @NotBlank(message = "El tipo de prueba es obligatorio")
    private String tipoPrueba;        // ej: Resistencia de aislamiento

    @NotNull(message = "El valor medido es obligatorio")
    @PositiveOrZero(message = "El valor medido no puede ser negativo")
    private Double valorMedido;

    private String unidad;            // ej: MΩ

    private Double minimoUsado;       // criterio que se usó ESE día
    private Double maximoUsado;

    @NotNull(message = "La temperatura es obligatoria")
    private Double temperaturaAmbiente;

    @NotBlank(message = "El técnico es obligatorio")
    private String tecnico;

    @Column(length = 500)
    private String observaciones;

    private Boolean aprobada;

    @NotNull(message = "La fecha es obligatoria")
    private Long fecha;               // milisegundos, igual que en la app

    public Prueba() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEquipoId() { return equipoId; }
    public void setEquipoId(Long equipoId) { this.equipoId = equipoId; }

    public String getCodigoEquipo() { return codigoEquipo; }
    public void setCodigoEquipo(String codigoEquipo) { this.codigoEquipo = codigoEquipo; }

    public Long getVisitaId() { return visitaId; }
    public void setVisitaId(Long visitaId) { this.visitaId = visitaId; }

    public String getTipoPrueba() { return tipoPrueba; }
    public void setTipoPrueba(String tipoPrueba) { this.tipoPrueba = tipoPrueba; }

    public Double getValorMedido() { return valorMedido; }
    public void setValorMedido(Double valorMedido) { this.valorMedido = valorMedido; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public Double getMinimoUsado() { return minimoUsado; }
    public void setMinimoUsado(Double minimoUsado) { this.minimoUsado = minimoUsado; }

    public Double getMaximoUsado() { return maximoUsado; }
    public void setMaximoUsado(Double maximoUsado) { this.maximoUsado = maximoUsado; }

    public Double getTemperaturaAmbiente() { return temperaturaAmbiente; }
    public void setTemperaturaAmbiente(Double temperaturaAmbiente) { this.temperaturaAmbiente = temperaturaAmbiente; }

    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Boolean getAprobada() { return aprobada; }
    public void setAprobada(Boolean aprobada) { this.aprobada = aprobada; }

    public Long getFecha() { return fecha; }
    public void setFecha(Long fecha) { this.fecha = fecha; }
}

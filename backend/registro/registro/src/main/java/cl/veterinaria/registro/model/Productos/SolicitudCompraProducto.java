package cl.veterinaria.registro.model.Productos;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "solicitud_compra_producto")
public class SolicitudCompraProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_compra", nullable = false, unique = true, length = 40)
    private String codigoCompra;

    @Column(name = "usuario_correo", nullable = false, length = 150)
    private String usuarioCorreo;

    @Column(nullable = false)
    private Integer total = 0;

    // Valores esperados: "Pendiente", "Aceptado", "Rechazado"
    @Column(nullable = false, length = 30)
    private String estado = "Pendiente";

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleCompraProducto> items = new ArrayList<>();

    public void agregarItem(DetalleCompraProducto item) {
        item.setSolicitud(this);
        this.items.add(item);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoCompra() { return codigoCompra; }
    public void setCodigoCompra(String codigoCompra) { this.codigoCompra = codigoCompra; }

    public String getUsuarioCorreo() { return usuarioCorreo; }
    public void setUsuarioCorreo(String usuarioCorreo) { this.usuarioCorreo = usuarioCorreo; }

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public List<DetalleCompraProducto> getItems() { return items; }
    public void setItems(List<DetalleCompraProducto> items) { this.items = items; }
}
package cl.veterinaria.registro.model.Productos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "detalle_compra_producto")
public class DetalleCompraProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id", nullable = false)
    @JsonIgnore
    private SolicitudCompraProducto solicitud;

    @Column(name = "producto_id")
    private Long productoId;

    @Column(name = "nombre_producto", nullable = false, length = 120)
    private String nombreProducto;

    @Column(name = "precio_unitario", nullable = false)
    private Integer precioUnitario = 0;

    @Column(nullable = false)
    private Integer cantidad = 1;

    @Column(nullable = false)
    private Integer subtotal = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public SolicitudCompraProducto getSolicitud() { return solicitud; }
    public void setSolicitud(SolicitudCompraProducto solicitud) { this.solicitud = solicitud; }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public Integer getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Integer precioUnitario) { this.precioUnitario = precioUnitario; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Integer getSubtotal() { return subtotal; }
    public void setSubtotal(Integer subtotal) { this.subtotal = subtotal; }
}
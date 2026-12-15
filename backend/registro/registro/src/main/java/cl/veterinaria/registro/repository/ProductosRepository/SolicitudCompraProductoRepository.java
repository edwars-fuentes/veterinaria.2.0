package cl.veterinaria.registro.repository.ProductosRepository;

import cl.veterinaria.registro.model.Productos.SolicitudCompraProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SolicitudCompraProductoRepository extends JpaRepository<SolicitudCompraProducto, Long> {
    List<SolicitudCompraProducto> findByUsuarioCorreoIgnoreCaseOrderByFechaCreacionDesc(String usuarioCorreo);
    List<SolicitudCompraProducto> findAllByOrderByFechaCreacionDesc();
}
package cl.veterinaria.registro.controller.ProductosController;

import cl.veterinaria.registro.model.Productos.DetalleCompraProducto;
import cl.veterinaria.registro.model.Productos.Producto;
import cl.veterinaria.registro.model.Productos.SolicitudCompraProducto;
import cl.veterinaria.registro.repository.ProductosRepository.ProductoRepository;
import cl.veterinaria.registro.repository.ProductosRepository.SolicitudCompraProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/compras-productos")
@CrossOrigin(origins = "http://localhost:5173")
public class CompraProductoController {

    private static final Set<String> ESTADOS_VALIDOS = Set.of("Pendiente", "Aceptado", "Rechazado");

    private final SolicitudCompraProductoRepository compraRepository;
    private final ProductoRepository productoRepository;

    public CompraProductoController(
            SolicitudCompraProductoRepository compraRepository,
            ProductoRepository productoRepository) {
        this.compraRepository = compraRepository;
        this.productoRepository = productoRepository;
    }

    public record ItemCompraRequest(Long productoId, String nombreProducto, Integer precioUnitario, Integer cantidad) {}
    public record CrearCompraRequest(String usuarioCorreo, List<ItemCompraRequest> items) {}

    @PostMapping
    public ResponseEntity<?> crearCompra(@RequestBody CrearCompraRequest req, Authentication auth) {
        String correo = (auth != null && auth.getName() != null && !auth.getName().isBlank())
                ? auth.getName()
                : req.usuarioCorreo();

        if (correo == null || correo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Debe indicar el correo del usuario."));
        }
        if (req.items() == null || req.items().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La compra debe incluir al menos un producto."));
        }

        SolicitudCompraProducto compra = new SolicitudCompraProducto();
        compra.setCodigoCompra("CMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        compra.setUsuarioCorreo(correo.trim());
        compra.setEstado("Pendiente");
        compra.setFechaCreacion(LocalDateTime.now());

        int totalCalculado = 0;
        for (ItemCompraRequest itemReq : req.items()) {
            int cantidad = (itemReq.cantidad() != null && itemReq.cantidad() > 0) ? itemReq.cantidad() : 1;

            Producto productoBd = (itemReq.productoId() != null)
                    ? productoRepository.findById(itemReq.productoId()).orElse(null)
                    : null;

            String nombre = (productoBd != null)
                    ? productoBd.getTitulo()
                    : (itemReq.nombreProducto() != null ? itemReq.nombreProducto() : "Producto");

            int precio = (productoBd != null && productoBd.getPrecio() != null)
                    ? productoBd.getPrecio()
                    : ((itemReq.precioUnitario() != null && itemReq.precioUnitario() >= 0) ? itemReq.precioUnitario() : 0);

            int subtotal = precio * cantidad;

            DetalleCompraProducto detalle = new DetalleCompraProducto();
            detalle.setProductoId(itemReq.productoId());
            detalle.setNombreProducto(nombre);
            detalle.setPrecioUnitario(precio);
            detalle.setCantidad(cantidad);
            detalle.setSubtotal(subtotal);

            compra.agregarItem(detalle);
            totalCalculado += subtotal;
        }

        compra.setTotal(totalCalculado);
        return ResponseEntity.status(HttpStatus.CREATED).body(compraRepository.save(compra));
    }

    @GetMapping("/mis-compras")
    public ResponseEntity<List<SolicitudCompraProducto>> misCompras(
            @RequestParam(required = false) String correo,
            Authentication auth) {
        String usuario = (auth != null && auth.getName() != null && !auth.getName().isBlank())
                ? auth.getName()
                : correo;
        if (usuario == null || usuario.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(compraRepository.findByUsuarioCorreoIgnoreCaseOrderByFechaCreacionDesc(usuario.trim()));
    }

    @GetMapping
    public ResponseEntity<List<SolicitudCompraProducto>> listarTodas() {
        return ResponseEntity.ok(compraRepository.findAllByOrderByFechaCreacionDesc());
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String nuevoEstado = body.get("estado");
        if (nuevoEstado == null || !ESTADOS_VALIDOS.contains(nuevoEstado)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "Estado inválido. Use: Pendiente, Aceptado o Rechazado."));
        }

        return compraRepository.findById(id)
                .map(compra -> {
                    compra.setEstado(nuevoEstado);
                    return ResponseEntity.ok(compraRepository.save(compra));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
interface CardProps {
    id: number;
    titulo: string;
    descripcion: string;
    precio: number;
    imagen: string;
    modo?: "adopcion" | "producto";
}

function CardMascotas({ id, titulo, descripcion, precio, imagen, modo = "adopcion" }: CardProps) {
    const manejarAgregarAlCarrito = () => {
        const carritoActual = JSON.parse(localStorage.getItem("carritoAdopciones") || "[]");

        const yaExiste = carritoActual.some(
            (item: any) => item.id === id && (item.tipo || "adopcion") === modo
        );

        if (yaExiste) {
            alert(
                modo === "producto"
                    ? `${titulo} ya se encuentra en tu carrito.`
                    : `${titulo} ya se encuentra en tu carrito de adopción.`
            );
            return;
        }

        carritoActual.push({ id, titulo, descripcion, precio, imagen, tipo: modo });
        localStorage.setItem("carritoAdopciones", JSON.stringify(carritoActual));

        alert(
            modo === "producto"
                ? `¡${titulo} ha sido agregado al carrito con éxito!`
                : `¡${titulo} ha sido agregado al carrito de adopción con éxito!`
        );
    };

    return (
        <div
            className="card shadow-sm h-100"
            style={{ width: "11.5rem", flexShrink: 0 }}
        >
            <img
                src={imagen}
                className="card-img-top p-2"
                alt={titulo}
                style={{
                    height: "110px",
                    width: "100%",
                    objectFit: "contain",
                    borderRadius: "30px",
                }}
            />

            <div className="card-body d-flex flex-column p-2">
                <h6 className="card-title fw-bold text-dark mb-1" style={{ fontSize: "14px" }}>
                    {titulo}
                </h6>
                <p className="card-text text-muted flex-grow-1 mb-1" style={{ fontSize: "12px" }}>
                    {descripcion}
                </p>
                <p className="card-text fw-bold text-success mb-2" style={{ fontSize: "12px" }}>
                    {modo === "producto"
                        ? `Precio: $${precio.toLocaleString()}`
                        : `Costos de gestión: $${precio.toLocaleString()}`}
                </p>
                <div className="mt-auto">
                    <button
                        className="btn btn-success btn-sm w-100"
                        style={{ fontSize: "12px" }}
                        onClick={manejarAgregarAlCarrito}
                    >
                        {modo === "producto" ? "Añadir al carrito" : "Añadir a adopción"}
                    </button>
                </div>
            </div>
        </div>
    );
}

export default CardMascotas;
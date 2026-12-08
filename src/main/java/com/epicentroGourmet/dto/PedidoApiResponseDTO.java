
package com.epicentroGourmet.dto;

import java.time.LocalDateTime;

import com.epicentroGourmet.entities.Pedido;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un pedido")
public record PedidoApiResponseDTO(
        Long idPedido,
        LocalDateTime fechaCreacion,
        Long idUnidadVenta,
        double total,
        String observaciones
) {

    public static PedidoApiResponseDTO desdeEntidad(
            Pedido pedido) {

        return new PedidoApiResponseDTO(
                pedido.getIdPedido(),
                pedido.getFechaCreacion(),
                pedido.getPuesto().getIdUnidadVenta(),
                pedido.getTotal(),
                pedido.getObservaciones()
        );
    }
}

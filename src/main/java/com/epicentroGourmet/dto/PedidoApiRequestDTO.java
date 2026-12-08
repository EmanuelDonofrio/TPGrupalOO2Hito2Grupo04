
package com.epicentroGourmet.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PedidoApiRequestDTO {

    @Schema(
        description = "IDs de los platos que se desean pedir",
        example = "[1, 2]"
    )
    @NotEmpty(message = "Debe seleccionar al menos un plato")
    private List<Long> idsPlatos;

    @Schema(
        description = "Cantidades correspondientes a cada plato",
        example = "[2, 1]"
    )
    @NotEmpty(message = "Debe indicar las cantidades")
    private List<Integer> cantidades;

    @Schema(
        description = "Observaciones opcionales del pedido",
        example = "Hamburguesa sin cebolla"
    )
    @Size(max = 500,
          message = "Las observaciones no pueden superar los 500 caracteres")
    private String observaciones;
}

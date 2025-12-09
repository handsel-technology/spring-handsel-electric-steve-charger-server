/*
 * SteVe - SteckdosenVerwaltung - https://github.com/steve-community/steve
 * Copyright (C) 2013-2025 SteVe Community Team
 * All Rights Reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package de.rwth.idsg.steve.web.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for Remote Stop Transaction REST API requests
 *
 * @author Sevket Goekay <sevketgokay@gmail.com>
 * @since 09.12.2025
 */
@Getter
@Setter
public class RemoteStopTransactionRequest {

    @NotBlank(message = "ChargeBox ID es obligatorio")
    @Schema(description = "Identificador único del punto de carga", example = "CB1001")
    private String chargeBoxId;

    @NotNull(message = "Transaction ID es obligatorio")
    @Schema(description = "Identificador de la transacción a detener", example = "42")
    private Integer transactionId;
}

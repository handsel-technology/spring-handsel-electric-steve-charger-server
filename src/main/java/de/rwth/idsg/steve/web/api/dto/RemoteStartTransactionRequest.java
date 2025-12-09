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

import de.rwth.idsg.steve.web.validation.IdTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO for Remote Start Transaction REST API requests
 *
 * @author Sevket Goekay <sevketgokay@gmail.com>
 * @since 17.08.2024
 */
@Getter
@Setter
public class RemoteStartTransactionRequest {

    @NotBlank(message = "ChargeBox ID es obligatorio")
    @Schema(description = "Identificador único del punto de carga", example = "CB1001")
    private String chargeBoxId;

    @NotBlank(message = "ID Tag es obligatorio")
    @IdTag
    @Schema(description = "Identificador del usuario (RFID tag)", example = "RFID12345")
    private String idTag;

    @Min(value = 0, message = "Connector ID debe ser al menos 0")
    @Schema(description = "Identificador del conector. Si es 0 o no se especifica, se usará el conector por defecto", example = "1")
    private Integer connectorId = 0;

    @Schema(description = "Identificador del perfil de carga (opcional)", example = "42")
    private Integer chargingProfilePk;

    /**
     * Not for a specific connector, when frontend sends the value 0.
     * This corresponds to not to include the connector id parameter in OCPP request.
     */
    public void setConnectorId(Integer connectorId) {
        if (connectorId == 0) {
            this.connectorId = null;
        } else {
            this.connectorId = connectorId;
        }
    }
}

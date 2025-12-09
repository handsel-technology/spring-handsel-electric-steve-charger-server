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
package de.rwth.idsg.steve.web.api;

import de.rwth.idsg.steve.ocpp.OcppVersion;
import de.rwth.idsg.steve.repository.dto.ChargePointSelect;
import de.rwth.idsg.steve.service.ChargePointService;
import de.rwth.idsg.steve.service.ChargePointServiceClient;
import de.rwth.idsg.steve.web.api.ApiControllerAdvice.ApiErrorResponse;
import de.rwth.idsg.steve.web.api.dto.RemoteStartTransactionRequest;
import de.rwth.idsg.steve.web.api.dto.RemoteStopTransactionRequest;
import de.rwth.idsg.steve.web.api.dto.TaskResult;
import de.rwth.idsg.steve.web.dto.ocpp.RemoteStartTransactionParams;
import de.rwth.idsg.steve.web.dto.ocpp.RemoteStopTransactionParams;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.Collections;
import java.util.List;

/**
 * REST Controller for OCPP operations
 *
 * @author Sevket Goekay <sevketgokay@gmail.com>
 * @since 17.08.2024
 */
@Tag(name = "operations-controller",
    description = """
        Operations related to OCPP commands that can be sent to charging stations.
        These endpoints allow you to execute operations similar to those available in the web interface.
        """
)
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/operations", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class OperationsRestController {

    private final ChargePointServiceClient chargePointServiceClient;
    private final ChargePointService chargePointService;

    @Operation(description = """
        Inicia remotamente una transacción de carga en un punto de carga específico.
        Esta operación es equivalente a la función "Remote Start Transaction" en la interfaz web.
        """)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "202", description = "Accepted - La solicitud ha sido aceptada para procesamiento"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
        @ApiResponse(responseCode = "404", description = "Not Found - El punto de carga especificado no existe", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))})
    })
    @PostMapping(value = "/remoteStartTransaction", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TaskResult> remoteStartTransaction(@Valid @RequestBody RemoteStartTransactionRequest request) {
        log.debug("Received remote start transaction request: {}", request);

        // Obtener los ChargePointSelect para el chargeBoxId especificado
        List<ChargePointSelect> chargePointSelectList = chargePointService.getChargePointsWithIds(
            OcppVersion.V_16, // Usamos la versión más reciente por defecto
            Collections.singletonList(request.getChargeBoxId())
        );
        
        if (chargePointSelectList.isEmpty()) {
            log.error("ChargeBox '{}' not found", request.getChargeBoxId());
            return ResponseEntity.notFound().build();
        }
        
        if (chargePointSelectList.size() > 1) {
            log.error("Found multiple charge points with ID '{}', expected exactly one", request.getChargeBoxId());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        // Crear y configurar los parámetros
        RemoteStartTransactionParams params = new RemoteStartTransactionParams();
        params.setChargePointSelectList(chargePointSelectList);
        params.setIdTag(request.getIdTag());
        params.setConnectorId(request.getConnectorId());
        params.setChargingProfilePk(request.getChargingProfilePk());
        
        // Ejecutar la operación
        int taskId = chargePointServiceClient.remoteStartTransaction(params);
        
        // Devolver el ID de la tarea
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new TaskResult(taskId));
    }

    @Operation(description = """
        Detiene remotamente una transacción de carga en un punto de carga específico.
        Esta operación es equivalente a la función "Remote Stop Transaction" en la interfaz web.
        """)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "202", description = "Accepted - La solicitud ha sido aceptada para procesamiento"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
        @ApiResponse(responseCode = "404", description = "Not Found - El punto de carga especificado no existe", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))})
    })
    @PostMapping(value = "/remoteStopTransaction", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TaskResult> remoteStopTransaction(@Valid @RequestBody RemoteStopTransactionRequest request) {
        log.debug("Received remote stop transaction request: {}", request);

        // Obtener los ChargePointSelect para el chargeBoxId especificado
        List<ChargePointSelect> chargePointSelectList = chargePointService.getChargePointsWithIds(
            OcppVersion.V_16, // Usamos la versión más reciente por defecto
            Collections.singletonList(request.getChargeBoxId())
        );
        
        if (chargePointSelectList.isEmpty()) {
            log.error("ChargeBox '{}' not found", request.getChargeBoxId());
            return ResponseEntity.notFound().build();
        }
        
        if (chargePointSelectList.size() > 1) {
            log.error("Found multiple charge points with ID '{}', expected exactly one", request.getChargeBoxId());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        // Crear y configurar los parámetros
        RemoteStopTransactionParams params = new RemoteStopTransactionParams();
        params.setChargePointSelectList(chargePointSelectList);
        params.setTransactionId(request.getTransactionId());
        
        // Ejecutar la operación
        int taskId = chargePointServiceClient.remoteStopTransaction(params);
        
        // Devolver el ID de la tarea
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new TaskResult(taskId));
    }
}

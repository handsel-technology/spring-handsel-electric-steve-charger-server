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

import de.rwth.idsg.steve.SteveException;
import de.rwth.idsg.steve.repository.dto.Transaction;
import de.rwth.idsg.steve.service.TransactionService;
import de.rwth.idsg.steve.web.api.ApiControllerAdvice.ApiErrorResponse;
import de.rwth.idsg.steve.web.dto.TransactionQueryForm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import java.util.List;

/**
 * @author Sevket Goekay <sevketgokay@gmail.com>
 * @since 13.09.2022
 */
@Tag(name = "transaction-controller",
        description = """
        Operations related to querying transactions.
        A transaction represents a charging session at a charge box (i.e. charging station. The notions 'charge box' and 'charging station' are being used interchangeably).
        """
)
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class TransactionsRestController {

    private final TransactionService transactionService;

    @Operation(description = """
        Returns a list of transactions based on the query parameters.
        The query parameters can be used to filter the transactions.
        """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))})}
    )
    @GetMapping(value = "")
    public List<Transaction> get(@Valid @ParameterObject TransactionQueryForm.TransactionQueryFormForApi params) {
        log.debug("Read request for query: {}", params);

        if (params.isReturnCSV()) {
            throw new SteveException.BadRequest("returnCSV=true is not supported for API calls");
        }

        var response = transactionService.getTransactions(params);
        log.debug("Read response for query: {}", response);
        return response;
    }

    @Operation(description = """
        Returns a list of active transactions for a specific charge box.
        This is useful to find ongoing charging sessions at a particular charging station.
        """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "404", description = "Not Found - No active transactions found for the specified charge box", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))})}
    )
    @GetMapping(value = "/active/chargeBox/{chargeBoxId}")
    public ResponseEntity<List<Transaction>> getActiveTransactionsForChargeBox(@PathVariable("chargeBoxId") String chargeBoxId) {
        log.debug("Read request for active transactions of chargeBoxId: {}", chargeBoxId);

        TransactionQueryForm.TransactionQueryFormForApi params = new TransactionQueryForm.TransactionQueryFormForApi();
        params.setType(TransactionQueryForm.QueryType.ACTIVE);
        params.setChargeBoxId(chargeBoxId);

        var transactions = transactionService.getTransactions(params);
        log.debug("Found {} active transactions for chargeBoxId: {}", transactions.size(), chargeBoxId);

        if (transactions.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(transactions);
    }

    @Operation(description = """
        Returns the active transaction for a specific charge box and connector.
        This is useful to find the ongoing charging session at a particular connector of a charging station.
        """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "404", description = "Not Found - No active transaction found for the specified charge box and connector", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))})}
    )
    @GetMapping(value = "/active/chargeBox/{chargeBoxId}/connector/{connectorId}")
    public ResponseEntity<Transaction> getActiveTransactionForConnector(
            @PathVariable("chargeBoxId") String chargeBoxId,
            @PathVariable("connectorId") Integer connectorId) {

        log.debug("Read request for active transaction of chargeBoxId: {} and connectorId: {}", chargeBoxId, connectorId);

        TransactionQueryForm.TransactionQueryFormForApi params = new TransactionQueryForm.TransactionQueryFormForApi();
        params.setType(TransactionQueryForm.QueryType.ACTIVE);
        params.setChargeBoxId(chargeBoxId);
        params.setConnectorId(connectorId);

        var transactions = transactionService.getTransactions(params);
        log.debug("Found {} active transactions for chargeBoxId: {} and connectorId: {}",
                transactions.size(), chargeBoxId, connectorId);

        if (transactions.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Debería haber solo una transacción activa por conector
        if (transactions.size() > 1) {
            log.warn("Found multiple active transactions for chargeBoxId: {} and connectorId: {}, returning the first one",
                    chargeBoxId, connectorId);
        }

        return ResponseEntity.ok(transactions.get(0));
    }

    @Operation(description = """
        Returns a transaction by its ID regardless of its status (active or completed).
        This is useful to retrieve historical transaction data or to check the details of a specific transaction.
        """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "404", description = "Not Found - No transaction found with the specified ID", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))}),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))})}
    )
    @GetMapping(value = "/{transactionId}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable("transactionId") Integer transactionId) {
        log.debug("Read request for transaction with ID: {}", transactionId);

        Transaction transaction = transactionService.getTransaction(transactionId);

        if (transaction == null) {
            log.debug("No transaction found with ID: {}", transactionId);
            return ResponseEntity.notFound().build();
        }

        log.debug("Found transaction with ID: {}", transactionId);
        return ResponseEntity.ok(transaction);
    }
}

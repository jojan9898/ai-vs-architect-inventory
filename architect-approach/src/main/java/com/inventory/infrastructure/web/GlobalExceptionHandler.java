package com.inventory.infrastructure.web;

import com.inventory.domain.ProductoNoEncontradoException;
import com.inventory.domain.StockAgotadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates domain and infrastructure exceptions into HTTP responses.
 *
 *  - StockAgotadoException                -> 400 Bad Request
 *  - ProductoNoEncontradoException        -> 404 Not Found
 *  - ObjectOptimisticLockingFailureException -> 409 Conflict
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StockAgotadoException.class)
    public ResponseEntity<ErrorResponse> handleStockAgotado(StockAgotadoException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("stock_insuficiente", ex.getMessage()));
    }

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleNoEncontrado(ProductoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("producto_no_encontrado", ex.getMessage()));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleConflictoConcurrencia(ObjectOptimisticLockingFailureException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                        "conflicto_concurrencia",
                        "Otra transacción modificó el producto concurrentemente. Reintente la operación."
                ));
    }
}

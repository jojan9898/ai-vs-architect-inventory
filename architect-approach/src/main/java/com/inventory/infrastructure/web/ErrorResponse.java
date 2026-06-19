package com.inventory.infrastructure.web;

/**
 * Error payload returned by the REST API on failure.
 */
public record ErrorResponse(String error, String mensaje) {
}

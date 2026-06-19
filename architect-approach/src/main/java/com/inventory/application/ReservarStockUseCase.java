package com.inventory.application;

import com.inventory.domain.Producto;
import com.inventory.domain.ProductoId;
import com.inventory.domain.ProductoNoEncontradoException;
import com.inventory.domain.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application use case that drives the Producto aggregate to reserve
 * stock.
 *
 * The use case orchestrates the transaction boundary and delegates all
 * invariant enforcement to the aggregate. It does not know how stock is
 * validated nor how the aggregate is persisted; it only coordinates.
 *
 * On a concurrent reservation the infrastructure layer will raise an
 * optimistic locking exception when flushing the transaction; that
 * exception is translated to HTTP 409 by the web layer's exception
 * handler.
 */
@Service
@Transactional
public class ReservarStockUseCase {

    private final ProductoRepository repository;

    public ReservarStockUseCase(ProductoRepository repository) {
        this.repository = repository;
    }

    public Producto ejecutar(ProductoId id, long cantidad) {
        Producto producto = repository.buscarPorId(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));

        producto.reservar(cantidad);

        return repository.guardar(producto);
    }
}

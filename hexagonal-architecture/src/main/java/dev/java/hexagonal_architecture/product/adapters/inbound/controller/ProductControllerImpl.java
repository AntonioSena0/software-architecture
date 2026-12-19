package dev.java.hexagonal_architecture.product.adapters.inbound.controller;

import dev.java.hexagonal_architecture.product.domain.model.ProductModel;
import dev.java.hexagonal_architecture.product.ports.inbound.command.PageQueryCommand;
import dev.java.hexagonal_architecture.product.ports.inbound.command.PageResultCommand;
import dev.java.hexagonal_architecture.product.ports.inbound.features.*;
import dev.java.hexagonal_architecture.product.adapters.inbound.dto.request.ProductRequest;
import dev.java.hexagonal_architecture.product.adapters.inbound.dto.request.ProductUpdateRequest;
import dev.java.hexagonal_architecture.product.adapters.inbound.dto.response.ApiEnvelope;
import dev.java.hexagonal_architecture.product.adapters.inbound.dto.response.ProductResponse;
import dev.java.hexagonal_architecture.product.adapters.inbound.mapper.ProductRestMapper;
import dev.java.hexagonal_architecture.product.adapters.inbound.version.ApiVersion;
import dev.java.hexagonal_architecture.product.ports.inbound.command.UpdateProductCommand;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/" + ApiVersion.V1 + "/products")
@AllArgsConstructor
public class ProductControllerImpl implements ProductController {

    private final FindAllProductsUseCase findAllProductsUseCase;
    private final FindProductByIdUseCase findProductByIdUseCase;
    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final ArchiveProductUseCase archiveProductUseCase;
    private final DesarchiveProductUseCase desarchiveProductUseCase;

    @Override
    @GetMapping
    public ResponseEntity<ApiEnvelope<PageResultCommand<ProductResponse>>> findAll(
            @PageableDefault(size = 20, sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable
    ) {

        PageResultCommand<ProductModel> result = findAllProductsUseCase.execute(toQuery(pageable));

        return ResponseEntity.ok(ApiEnvelope.of(
                ApiVersion.V1,
                result.map(ProductRestMapper::toProductResponse)
        ));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<ApiEnvelope<ProductResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiEnvelope.of(
                ApiVersion.V1,
                ProductRestMapper.toProductResponse(findProductByIdUseCase.execute(id))
        ));
    }

    @Override
    @PostMapping
    public ResponseEntity<ApiEnvelope<ProductResponse>> create(@RequestBody @Valid ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiEnvelope.of(
                        ApiVersion.V1,
                        ProductRestMapper.toProductResponse(createProductUseCase.execute(ProductRestMapper.toDomain(request)))
                ));
    }

    @Override
    @PatchMapping("/{id}")
    public ResponseEntity<ApiEnvelope<ProductResponse>> update(@RequestBody @Valid ProductUpdateRequest request, @PathVariable Long id) {

        UpdateProductCommand command = new UpdateProductCommand(
                request.name(),
                request.description(),
                request.price(),
                request.stock()
        );

        return ResponseEntity.ok(ApiEnvelope.of(
                ApiVersion.V1,
                ProductRestMapper.toProductResponse(updateProductUseCase.execute(command, id))
        ));
    }

    @Override
    @PatchMapping("/archive/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        archiveProductUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PatchMapping("/desarchive/{id}")
    public ResponseEntity<Void> desarchive(@PathVariable Long id) {
        desarchiveProductUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private PageQueryCommand toQuery(Pageable pageable) {
        Sort.Order order = pageable.getSort().stream().findFirst().orElse(null);
        return new PageQueryCommand(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                order == null ? null : order.getProperty(),
                order == null || order.isAscending());
    }

}

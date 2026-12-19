package dev.java.clean_architecture.api.controller;

import dev.java.clean_architecture.api.dto.request.ProductRequest;
import dev.java.clean_architecture.api.dto.request.ProductUpdateRequest;
import dev.java.clean_architecture.api.dto.response.ApiEnvelope;
import dev.java.clean_architecture.api.dto.response.ProductResponse;
import dev.java.clean_architecture.application.command.PageResultCommand;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;


public interface ProductController {

    ResponseEntity<ApiEnvelope<PageResultCommand<ProductResponse>>> findAll(Pageable pageable);
    ResponseEntity<ApiEnvelope<ProductResponse>> findById(Long id);
    ResponseEntity<ApiEnvelope<ProductResponse>> create(ProductRequest request);
    ResponseEntity<ApiEnvelope<ProductResponse>> update(ProductUpdateRequest request, Long id);
    ResponseEntity<Void> archive(Long id);
    ResponseEntity<Void> desarchive(Long id);

}

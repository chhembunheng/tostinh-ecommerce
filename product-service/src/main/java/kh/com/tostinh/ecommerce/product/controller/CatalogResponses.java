package kh.com.tostinh.ecommerce.product.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

final class CatalogResponses {

    private CatalogResponses() {}

    static <T> ResponseEntity<T> created(Long id, T body) {
        var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(body);
    }
}

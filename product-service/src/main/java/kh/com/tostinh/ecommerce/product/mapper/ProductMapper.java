package kh.com.tostinh.ecommerce.product.mapper;

import kh.com.tostinh.ecommerce.product.dtos.ProductCreateRequest;
import kh.com.tostinh.ecommerce.product.dtos.ProductResponse;
import kh.com.tostinh.ecommerce.product.dtos.ProductUpdateRequest;
import kh.com.tostinh.ecommerce.product.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    // Entity -> Response DTO
    ProductResponse toResponse(Product product);

    // CreateRequest DTO -> New Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status", defaultValue = "draft")
    Product toEntity(ProductCreateRequest request);

    // UpdateRequest DTO -> Existing Entity (mutates entity in-place)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntityFromDto(ProductUpdateRequest request, @MappingTarget Product product);
}

package uz.urinov.mapper;

import uz.urinov.dto.ProductCreateRequest;
import uz.urinov.dto.ProductDto;
import uz.urinov.dto.ProductUpdateRequest;
import uz.urinov.entity.ProductEntity;

public interface ProductMapper {

    static ProductEntity toEntity(ProductCreateRequest request) {
        return ProductEntity.builder()
                .name(request.name())
                .price(request.price())
                .description(request.description())
                .build();
    }

    static ProductDto toDto(ProductEntity entity) {
        return new ProductDto(
                entity.getId(),
                entity.getName(),
                entity.getPrice(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    static void updateEntity(ProductEntity entity, ProductUpdateRequest request) {
        if (request.price() != null) {
            entity.setPrice(request.price());
        }
        if (request.description() != null) {
            entity.setDescription(request.description());
        }
    }
}
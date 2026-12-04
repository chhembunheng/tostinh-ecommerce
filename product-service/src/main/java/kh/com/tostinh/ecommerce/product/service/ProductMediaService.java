package kh.com.tostinh.ecommerce.product.service;

import java.util.List;

import kh.com.tostinh.ecommerce.product.dtos.ProductMediaRequest;
import kh.com.tostinh.ecommerce.product.dtos.ProductMediaResponse;
import kh.com.tostinh.ecommerce.product.entity.ProductMedia;
import kh.com.tostinh.ecommerce.product.repository.ProductMediaRepository;
import kh.com.tostinh.ecommerce.product.repository.SkuRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ProductMediaService {

    private final CatalogProductAccess products;
    private final ProductMediaRepository media;
    private final SkuRepository skus;

    public ProductMediaService(CatalogProductAccess products, ProductMediaRepository media, SkuRepository skus) {
        this.products = products;
        this.media = media;
        this.skus = skus;
    }

    public List<ProductMediaResponse> list(Long productId) {
        products.require(productId);
        return media.findAllByProductIdOrderByPositionAscIdAsc(productId).stream().map(ProductMediaResponse::from).toList();
    }

    public ProductMediaResponse get(Long productId, Long mediaId) {
        return ProductMediaResponse.from(requireMedia(productId, mediaId));
    }

    @Transactional
    public ProductMediaResponse create(Long productId, ProductMediaRequest request) {
        products.lock(productId);
        ProductMedia item = new ProductMedia();
        item.setProductId(productId);
        apply(item, request);
        return ProductMediaResponse.from(media.saveAndFlush(item));
    }

    @Transactional
    public ProductMediaResponse update(Long productId, Long mediaId, ProductMediaRequest request) {
        products.lock(productId);
        ProductMedia item = requireMedia(productId, mediaId);
        apply(item, request);
        return ProductMediaResponse.from(item);
    }

    @Transactional
    public void delete(Long productId, Long mediaId) {
        products.lock(productId);
        media.delete(requireMedia(productId, mediaId));
    }

    private ProductMedia requireMedia(Long productId, Long mediaId) {
        return media.findByIdAndProductId(mediaId, productId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Media " + mediaId + " does not exist for this product."));
    }

    private void apply(ProductMedia item, ProductMediaRequest request) {
        if (request.skuId() != null && !skus.existsByIdAndProductId(request.skuId(), item.getProductId())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "The SKU must belong to this product.");
        }
        item.setSkuId(request.skuId());
        item.setObjectKey(request.objectKey());
        item.setAltEn(request.altEn());
        item.setAltKh(request.altKh());
        item.setPosition(request.position());
    }
}

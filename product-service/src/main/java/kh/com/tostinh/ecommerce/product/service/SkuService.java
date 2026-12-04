package kh.com.tostinh.ecommerce.product.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import kh.com.tostinh.ecommerce.product.dtos.SkuCreateRequest;
import kh.com.tostinh.ecommerce.product.dtos.SkuOptionSelection;
import kh.com.tostinh.ecommerce.product.dtos.SkuResponse;
import kh.com.tostinh.ecommerce.product.dtos.SkuUpdateRequest;
import kh.com.tostinh.ecommerce.product.entity.OptionValue;
import kh.com.tostinh.ecommerce.product.entity.Product;
import kh.com.tostinh.ecommerce.product.entity.Sku;
import kh.com.tostinh.ecommerce.product.entity.SkuOptionValue;
import kh.com.tostinh.ecommerce.product.repository.OptionValueRepository;
import kh.com.tostinh.ecommerce.product.repository.SkuOptionValueRepository;
import kh.com.tostinh.ecommerce.product.repository.SkuRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class SkuService {

    private final CatalogProductAccess products;
    private final SkuRepository skus;
    private final OptionValueRepository optionValues;
    private final SkuOptionValueRepository skuOptions;

    public SkuService(
        CatalogProductAccess products, SkuRepository skus,
        OptionValueRepository optionValues, SkuOptionValueRepository skuOptions
    ) {
        this.products = products;
        this.skus = skus;
        this.optionValues = optionValues;
        this.skuOptions = skuOptions;
    }

    public List<SkuResponse> list(Long productId) {
        products.require(productId);
        List<Sku> variants = skus.findAllByProductIdOrderById(productId);
        if (variants.isEmpty()) {
            return List.of();
        }
        Map<Long, List<SkuOptionSelection>> selections = skuOptions
            .findAllById_SkuIdInOrderById_OptionTypeId(variants.stream().map(Sku::getId).toList())
            .stream().collect(Collectors.groupingBy(option -> option.getId().skuId(),
                Collectors.mapping(this::toSelection, Collectors.toList())));
        return variants.stream().map(sku -> response(sku, selections.getOrDefault(sku.getId(), List.of()))).toList();
    }

    public SkuResponse get(Long productId, Long skuId) {
        Sku sku = requireSku(productId, skuId);
        return response(sku, skuOptions.findAllById_SkuIdOrderById_OptionTypeId(skuId).stream()
            .map(this::toSelection).toList());
    }

    @Transactional
    public SkuResponse create(Long productId, SkuCreateRequest request) {
        Product product = products.lock(productId);
        boolean defaultSku = !Boolean.FALSE.equals(request.defaultSku());
        boolean active = !Boolean.FALSE.equals(request.active());
        if (defaultSku && skus.findByProductIdAndIsDefaultTrue(productId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This product already has a default SKU.");
        }
        if (defaultSku && !active && "active".equals(product.getStatus())) {
            throw needsActiveDefault();
        }

        List<SkuOptionSelection> options = validateOptions(request.options() == null ? List.of() : request.options());
        Sku sku = new Sku();
        sku.setProductId(productId);
        apply(sku, request.skuCode(), request.barcode(), defaultSku, active, options);
        Sku saved = skus.saveAndFlush(sku);
        skuOptions.saveAll(options.stream().map(option -> optionLink(saved.getId(), option)).toList());
        return response(saved, options);
    }

    @Transactional
    public SkuResponse update(Long productId, Long skuId, SkuUpdateRequest request) {
        Product product = products.lock(productId);
        Sku sku = requireSku(productId, skuId);
        List<SkuOptionSelection> options = validateOptions(request.options());

        if ("active".equals(product.getStatus())
            && (sku.getIsDefault() && !request.defaultSku() || request.defaultSku() && !request.active())) {
            throw needsActiveDefault();
        }

        if (request.defaultSku() && !sku.getIsDefault()) {
            skus.findByProductIdAndIsDefaultTrue(productId).ifPresent(previous -> {
                previous.setIsDefault(false);
                // The unique default-SKU index must see the old default cleared before the switch.
                skus.flush();
            });
        }

        apply(sku, request.skuCode(), request.barcode(), request.defaultSku(), request.active(), options);
        replaceOptions(skuId, options);
        return response(sku, options);
    }

    @Transactional
    public void deactivate(Long productId, Long skuId) {
        Product product = products.lock(productId);
        Sku sku = requireSku(productId, skuId);
        if (sku.getIsDefault() && "active".equals(product.getStatus())) {
            throw needsActiveDefault();
        }
        sku.setActive(false);
        sku.setIsDefault(false);
    }

    private List<SkuOptionSelection> validateOptions(List<SkuOptionSelection> options) {
        var selected = new TreeMap<Long, SkuOptionSelection>();
        for (SkuOptionSelection option : options) {
            if (selected.putIfAbsent(option.optionTypeId(), option) != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a single value per option type.");
            }
        }

        Map<Long, Long> valueTypes = optionValues
            .findAllById(options.stream().map(SkuOptionSelection::optionValueId).distinct().toList())
            .stream().collect(Collectors.toMap(OptionValue::getId, OptionValue::getOptionTypeId));
        for (SkuOptionSelection option : options) {
            if (!option.optionTypeId().equals(valueTypes.get(option.optionValueId()))) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "Option value " + option.optionValueId() + " does not belong to option type " + option.optionTypeId() + ".");
            }
        }
        return List.copyOf(selected.values());
    }

    private void replaceOptions(Long skuId, List<SkuOptionSelection> options) {
        Map<Long, SkuOptionValue> existing = skuOptions.findAllById_SkuIdOrderById_OptionTypeId(skuId)
            .stream().collect(Collectors.toMap(option -> option.getId().optionTypeId(), option -> option));
        for (SkuOptionSelection selection : options) {
            SkuOptionValue row = existing.remove(selection.optionTypeId());
            if (row == null) {
                skuOptions.save(optionLink(skuId, selection));
            } else {
                row.setOptionValueId(selection.optionValueId());
            }
        }
        skuOptions.deleteAll(existing.values());
    }

    private SkuOptionValue optionLink(Long skuId, SkuOptionSelection option) {
        var link = new SkuOptionValue();
        link.setId(new SkuOptionValue.Key(skuId, option.optionTypeId()));
        link.setOptionValueId(option.optionValueId());
        return link;
    }

    private SkuOptionSelection toSelection(SkuOptionValue link) {
        return new SkuOptionSelection(link.getId().optionTypeId(), link.getOptionValueId());
    }

    private Sku requireSku(Long productId, Long skuId) {
        return skus.findByIdAndProductId(skuId, productId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "SKU " + skuId + " does not exist for this product."));
    }

    private SkuResponse response(Sku sku, List<SkuOptionSelection> options) {
        return new SkuResponse(sku.getId(), sku.getProductId(), sku.getSkuCode(), sku.getIsDefault(), sku.getActive(),
            sku.getBarcode(), options);
    }

    private void apply(Sku sku, String code, String barcode, boolean defaultSku, boolean active, List<SkuOptionSelection> options) {
        sku.setSkuCode(code);
        sku.setBarcode(barcode == null || barcode.isBlank() ? null : barcode);
        sku.setIsDefault(defaultSku);
        sku.setActive(active);
        sku.setOptionSignature(options.stream().map(option -> option.optionTypeId() + ":" + option.optionValueId())
            .collect(Collectors.joining("|")));
    }

    private ResponseStatusException needsActiveDefault() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "An active product must retain an active default SKU.");
    }
}

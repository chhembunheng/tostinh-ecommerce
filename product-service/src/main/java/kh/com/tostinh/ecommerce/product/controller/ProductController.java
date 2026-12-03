package kh.com.tostinh.ecommerce.product.controller;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/products")
public class ProductController {
	private final ProductService productService;
	private final ProductMapper productMapper;
	public ProductController(ProductService productService) {
		this.productService = productService;
	}
}


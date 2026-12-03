package kh.com.tostinh.ecommerce.product.entity;

public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	@Column(nullable = false)
	private String name_en;

	@NotNull
	@Column(nullable = false)
	private String name_kh;

	@NotNull
	@Column(nullable = false)
	private String description_en;

	@NotNull
	@Column(nullable = false)
	private String description_kh;

	@NotNull
	@Column(nullable = false)
	private BigDecimal price;

	@NotNull
	@Column(nullable = false)
	private Integer quantity;
}

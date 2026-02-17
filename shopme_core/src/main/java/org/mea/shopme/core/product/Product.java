package org.mea.shopme.core.product;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
@Data
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private String name;
	private String description;
	private Double price;
	private Integer quantity;
	
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true,
			fetch = FetchType.EAGER)
	private List<ProductImage> images = new ArrayList<>();
	
	public ProductImage getMainImage() {
		return images.stream()
				.filter(ProductImage::isMainImage)
				.findFirst()
				.orElse(images.isEmpty() ? null : images.get(0));
	}
	
	
}

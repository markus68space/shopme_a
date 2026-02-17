package org.mea.shopme.admin.views;

import org.mea.shopme.core.product.ImageStorageService;
import org.mea.shopme.core.product.Product;
import org.mea.shopme.core.product.ProductImage;
import org.mea.shopme.core.product.ProductService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
@Route(value = "admin/productsA", layout = MainLayoutA.class)
//@Route("admin/productsA")
public class ProductListViewA extends VerticalLayout {

    private final ProductService productService;
    private final ImageStorageService imageStorageService;

    private Grid<Product> grid = new Grid<>(Product.class, false);

    private Button addBtn = new Button("Add Product");
    private Button editBtn = new Button("Edit Product");
    private Button deleteBtn = new Button("Delete Product");

    private ProductEditorViewA editor;

    public ProductListViewA(ProductService productService,
                           ImageStorageService imageStorageService) {

        this.productService = productService;
        this.imageStorageService = imageStorageService;

        setSizeFull();
        configureGrid();
        configureButtons();

        editor = new ProductEditorViewA(productService, imageStorageService, this);
        editor.setVisible(false);

        HorizontalLayout actions = new HorizontalLayout(addBtn, editBtn, deleteBtn);

        add(grid, actions, editor);
        updateList();
    }

    private void configureGrid() {
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);

        grid.addColumn(Product::getName).setHeader("Name");
        grid.addColumn(Product::getDescription).setHeader("Description");
        grid.addColumn(Product::getPrice).setHeader("Price");

        grid.addComponentColumn(product -> {
            ProductImage img = product.getMainImage();
            if (img == null) return new Span("No image");

            Image image = new Image("/images/" + img.getUrl(), "product");
            image.setHeight("50px");
            return image;
        }).setHeader("Image");

        grid.setHeight("350px");
    }

    private void configureButtons() {

        addBtn.addClickListener(e -> {
            Product newProduct = new Product();
            editor.editProduct(newProduct);
            editor.setVisible(true);
        });

        editBtn.addClickListener(e -> {
            Product selected = grid.getSelectedItems().stream().findFirst().orElse(null);
            if (selected != null) {
                editor.editProduct(selected);
                editor.setVisible(true);
            }
        });

        deleteBtn.addClickListener(e -> {
            Product selected = grid.getSelectedItems().stream().findFirst().orElse(null);
            if (selected != null) {
                productService.deleteProduct(selected.getId());
                updateList();
                editor.setVisible(false);
            }
        });
    }

    public void updateList() {
        grid.setItems(productService.getAllProducts());
    }
}

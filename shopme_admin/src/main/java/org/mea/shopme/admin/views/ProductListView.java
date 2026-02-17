package org.mea.shopme.admin.views;

import org.mea.shopme.core.product.ImageStorageService;
import org.mea.shopme.core.product.Product;
import org.mea.shopme.core.product.ProductImage;
import org.mea.shopme.core.product.ProductService;

import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
@Route("admin/products")
public class ProductListView extends VerticalLayout {

    private final ProductService productService;
    private final ImageStorageService imageStorageService;

    private Grid<Product> grid = new Grid<>(Product.class, false);

    public ProductListView(ProductService productService,
                           ImageStorageService imageStorageService) {

        this.productService = productService;
        this.imageStorageService = imageStorageService;

        configureGrid();
        add(grid);
        updateList();
    }

    private void configureGrid() {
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

        grid.addItemClickListener(event -> {
            ProductEditorView editor = new ProductEditorView(productService, imageStorageService);
            editor.editProduct(event.getItem());

            Dialog dialog = new Dialog(editor);
            dialog.setWidth("600px");
            dialog.open();
        });
    }

    private void updateList() {
        grid.setItems(productService.getAllProducts());
    }
}

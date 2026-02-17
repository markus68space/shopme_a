package org.mea.shopme.admin.views;

import java.io.IOException;
import java.io.InputStream;

import org.mea.shopme.core.product.ImageStorageService;
import org.mea.shopme.core.product.Product;
import org.mea.shopme.core.product.ProductImage;
import org.mea.shopme.core.product.ProductService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.*;

@AnonymousAllowed
@Route("admin/product-editor")
@PageTitle("Product Editor")
public class ProductEditorView extends VerticalLayout {

    private final ProductService productService;
    private final ImageStorageService imageStorageService;

    private Product product;

    private Upload upload;
    private VerticalLayout imageList = new VerticalLayout();

    public ProductEditorView(ProductService productService,
                             ImageStorageService imageStorageService) {

        this.productService = productService;
        this.imageStorageService = imageStorageService;

        setSizeFull();
        buildUploadComponent();

        add(upload, imageList);
    }

    public void editProduct(Product product) {
        this.product = product;
        refreshImages();
    }

    
    private void buildUploadComponent() {

        MemoryBuffer buffer = new MemoryBuffer();
        upload = new Upload(buffer);

        upload.setAcceptedFileTypes("image/webp", "image/png", "image/jpeg");

        upload.addSucceededListener(event -> {
            try (InputStream input = buffer.getInputStream()) {

                // Save file using your service
                String storedFilename = imageStorageService.save(input, event.getFileName());

                // Create ProductImage entity
                ProductImage img = new ProductImage();
                img.setUrl(storedFilename);
                img.setProduct(product);

                product.getImages().add(img);

                // Persist product + images
                productService.createProduct(product);

                refreshImages();

            } catch (IOException e) {
                throw new RuntimeException("Failed to store uploaded file", e);
            }
        });
    }


    
    private void refreshImages() {
        imageList.removeAll();

        for (ProductImage img : product.getImages()) {
            HorizontalLayout row = new HorizontalLayout();

            Image image = new Image("/images/" + img.getUrl(), "img");
            image.setHeight("80px");

            Checkbox main = new Checkbox("Main", img.isMainImage());
            main.addValueChangeListener(e -> {
                product.getImages().forEach(i -> i.setMainImage(false));
                img.setMainImage(true);
                productService.createProduct(product);
                refreshImages();
            });

            Button delete = new Button("Delete", e -> {
                product.getImages().remove(img);
                productService.createProduct(product);
                refreshImages();
            });

            row.add(image, main, delete);
            imageList.add(row);
        }
    }
}


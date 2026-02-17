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
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
public class ProductEditorViewA extends VerticalLayout {

    private final ProductService productService;
    private final ImageStorageService imageStorageService;
    private final ProductListViewA parentView;

    private Product product;

    private TextField name = new TextField("Name");
    private TextArea description = new TextArea("Description");
    private NumberField price = new NumberField("Price");
    private IntegerField quantity = new IntegerField("Quantity");

    private Upload upload;
    private VerticalLayout imageList = new VerticalLayout();

    private Button saveBtn = new Button("Save");
    private Button cancelBtn = new Button("Cancel");

    public ProductEditorViewA(ProductService productService,
                             ImageStorageService imageStorageService,
                             ProductListViewA parentView) {

        this.productService = productService;
        this.imageStorageService = imageStorageService;
        this.parentView = parentView;

        setPadding(true);
        setSpacing(true);
        setWidth("100%");

        buildForm();
        buildUploadComponent();
        buildButtons();

        add(name, description, price, quantity, upload, imageList,
                new HorizontalLayout(saveBtn, cancelBtn));
    }

    public void editProduct(Product product) {
        this.product = product;

        name.setValue(product.getName() != null ? product.getName() : "");
        description.setValue(product.getDescription() != null ? product.getDescription() : "");
        price.setValue(product.getPrice() != null ? product.getPrice() : 0.0);
        quantity.setValue(product.getQuantity() != null ? product.getQuantity() : 0);

        refreshImages();
        setVisible(true);
    }

    private void buildForm() {
        name.setWidth("400px");
        description.setWidth("400px");
        description.setHeight("120px");
        price.setWidth("200px");
        quantity.setWidth("200px");
    }

    private void buildUploadComponent() {
        MemoryBuffer buffer = new MemoryBuffer();
        upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/webp", "image/png", "image/jpeg");

        upload.addSucceededListener(event -> {
            try (InputStream input = buffer.getInputStream()) {

                String storedFilename = imageStorageService.save(input, event.getFileName());

                ProductImage img = new ProductImage();
                img.setUrl(storedFilename);
                img.setProduct(product);

                product.getImages().add(img);

                productService.createProduct(product);
                refreshImages();

            } catch (IOException e) {
                throw new RuntimeException("Failed to store uploaded file", e);
            }
        });
    }

    private void buildButtons() {
        saveBtn.addClickListener(e -> saveProduct());
        cancelBtn.addClickListener(e -> setVisible(false));
    }

    private void saveProduct() {
        product.setName(name.getValue());
        product.setDescription(description.getValue());
        product.setPrice(price.getValue());
        product.setQuantity(quantity.getValue());

        if (product.getId() == null) {
            productService.createProduct(product);
        } else {
            productService.updateProduct(product.getId(), product);
        }

        parentView.updateList();
        setVisible(false);
    }

    private void refreshImages() {
        imageList.removeAll();

        if (product.getImages() == null) return;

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

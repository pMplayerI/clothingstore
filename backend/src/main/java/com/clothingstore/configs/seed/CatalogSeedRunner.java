package com.clothingstore.configs.seed;

import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductCategory;
import com.clothingstore.models.product.ProductMedia;
import com.clothingstore.models.product.ProductVariant;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import com.clothingstore.repositories.storage.ObjectStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Component
public class CatalogSeedRunner implements ApplicationRunner {

    private static final List<String> SIZES = List.of("S", "M", "L", "XL");

    private final ProductRepository productRepository;
    private final ObjectStorage objectStorage;
    private final boolean enabled;
    private final Path assetsPath;

    public CatalogSeedRunner(
            ProductRepository productRepository,
            ObjectStorage objectStorage,
            @Value("${app.seed.enabled:false}") boolean enabled,
            @Value("${app.seed.assets-path:/app/assets}") String assetsPath
    ) {
        this.productRepository = productRepository;
        this.objectStorage = objectStorage;
        this.enabled = enabled;
        this.assetsPath = Path.of(assetsPath);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!enabled || productRepository.hasProducts() || !Files.isDirectory(assetsPath)) {
            return;
        }

        objectStorage.ensureBucket();

        List<Path> images = Files.list(assetsPath)
                .filter(Files::isRegularFile)
                .filter(this::isImage)
                .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                .toList();

        for (Path image : images) {
            productRepository.save(createProduct(image));
        }
    }

    private Product createProduct(Path image) {
        String filename = image.getFileName().toString();
        String baseName = filename.substring(0, filename.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        ProductCategory category = categoryOf(baseName);
        String displayName = displayName(category, baseName);
        String slug = slugOf(displayName, baseName);
        BigDecimal price = priceOf(category);
        String color = colorOf(baseName);
        String objectKey = "products/" + filename;
        String imageUrl = objectStorage.upload(image, objectKey, contentType(filename));

        List<ProductVariant> variants = SIZES.stream()
                .map(size -> new ProductVariant(null, size, color, slug.toUpperCase(Locale.ROOT) + "-" + size, price, 20, "ACTIVE"))
                .toList();
        List<ProductMedia> media = List.of(new ProductMedia(null, objectKey, imageUrl, displayName, 1));

        return new Product(null, displayName, slug, descriptionOf(category), category, price, "ACTIVE", variants, media);
    }

    private boolean isImage(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".webp");
    }

    private ProductCategory categoryOf(String baseName) {
        if (baseName.startsWith("hd")) {
            return ProductCategory.HOODIE;
        }
        if (baseName.startsWith("jk")) {
            return ProductCategory.JACKET;
        }
        if (baseName.startsWith("qj")) {
            return ProductCategory.JEANS;
        }
        if (baseName.startsWith("pc")) {
            return ProductCategory.PANTS;
        }
        return ProductCategory.SHIRT;
    }

    private String displayName(ProductCategory category, String baseName) {
        String number = baseName.replaceAll("^[a-z]+", "");
        String suffix = number.isBlank() ? "01" : number;
        return switch (category) {
            case HOODIE -> "Áo hoodie " + suffix;
            case JACKET -> "Áo khoác " + suffix;
            case PANTS -> "Quần dài " + suffix;
            case JEANS -> "Quần jean " + suffix;
            case SHIRT -> "Áo sơ mi " + suffix;
        };
    }

    private String slugOf(String displayName, String baseName) {
        return displayName.toLowerCase(Locale.ROOT)
                .replace("á", "a")
                .replace("à", "a")
                .replace("ã", "a")
                .replace("ạ", "a")
                .replace("ả", "a")
                .replace("â", "a")
                .replace("ă", "a")
                .replace("ó", "o")
                .replace("ô", "o")
                .replace("ơ", "o")
                .replace("é", "e")
                .replace("ê", "e")
                .replace("í", "i")
                .replace("ú", "u")
                .replace("ư", "u")
                .replace("ý", "y")
                .replace("đ", "d")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "") + "-" + baseName;
    }

    private String descriptionOf(ProductCategory category) {
        return switch (category) {
            case HOODIE -> "Áo hoodie seed cho catalog MVP, phù hợp phối đồ hằng ngày.";
            case JACKET -> "Áo khoác seed cho catalog MVP, thiết kế dễ phối nhiều phong cách.";
            case PANTS -> "Quần dài seed cho catalog MVP, form cơ bản dễ mặc.";
            case JEANS -> "Quần jean seed cho catalog MVP, chất liệu denim năng động.";
            case SHIRT -> "Áo sơ mi seed cho catalog MVP, phong cách tối giản.";
        };
    }

    private BigDecimal priceOf(ProductCategory category) {
        return switch (category) {
            case HOODIE -> new BigDecimal("399000");
            case JACKET -> new BigDecimal("599000");
            case PANTS -> new BigDecimal("349000");
            case JEANS -> new BigDecimal("449000");
            case SHIRT -> new BigDecimal("299000");
        };
    }

    private String colorOf(String baseName) {
        int number = Math.abs(baseName.hashCode());
        return List.of("Đen", "Trắng", "Xám", "Xanh", "Nâu").get(number % 5);
    }

    private String contentType(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }
}

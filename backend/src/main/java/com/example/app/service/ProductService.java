package com.example.app.service;

import com.example.app.dto.request.ProductCreateRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.ProductResponse;
import com.example.app.entity.Category;
import com.example.app.entity.Product;
import com.example.app.entity.User;
import com.example.app.enums.ProductStatus;
import com.example.app.repository.CategoryRepository;
import com.example.app.repository.ProductRepository;
import com.example.app.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                         UserRepository userRepository, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    public ApiResponse<Page<ProductResponse>> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAllOrderByCreatedAtDesc(pageable);
        Page<ProductResponse> responsePage = products.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    public ApiResponse<Page<ProductResponse>> getProductsByStatus(Integer status, Pageable pageable) {
        Page<Product> products = productRepository.findByStatus(status, pageable);
        Page<ProductResponse> responsePage = products.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    public ApiResponse<Page<ProductResponse>> searchProducts(String keyword, Pageable pageable) {
        Page<Product> products = productRepository.findByTitleContainingOrDescriptionContaining(keyword, keyword, pageable);
        Page<ProductResponse> responsePage = products.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    public ApiResponse<Page<ProductResponse>> getProductsByCategory(Long categoryId, Pageable pageable) {
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        Page<ProductResponse> responsePage = products.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    public ApiResponse<Page<ProductResponse>> getMyProducts(Long userId, Pageable pageable) {
        Page<Product> products = productRepository.findByUserId(userId, pageable);
        Page<ProductResponse> responsePage = products.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    public ApiResponse<ProductResponse> getProductById(Long id) {
        Optional<Product> productOptional = productRepository.findById(id);
        
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        Product product = productOptional.get();
        product.setViews(product.getViews() + 1);
        productRepository.save(product);

        return ApiResponse.success(convertToResponse(product));
    }

    @Transactional
    public ApiResponse<ProductResponse> createProduct(ProductCreateRequest request, Long userId, List<MultipartFile> images) {
        log.info("=== Service 层接收参数 ===");
        log.info("用户ID: {}", userId);
        log.info("请求数据: {}", request);
        log.info("图片列表: {}", images != null ? images.size() : "null");
        log.info("========================");
        
        Product product = new Product();
        product.setTitle(request.getTitle());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setStock(request.getStock() != null ? request.getStock() : 1);
        product.setUserId(userId);
        product.setContactInfo(request.getContactInfo());
        product.setStatus(ProductStatus.ON_SALE.getCode());

        List<String> imageUrls = new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            log.info("开始处理 {} 张图片", images.size());
            for (MultipartFile file : images) {
                log.info("处理图片: {}", file.getOriginalFilename());
                String url = saveFile(file);
                if (url != null) {
                    imageUrls.add(url);
                    log.info("图片保存成功: {}", url);
                } else {
                    log.error("图片保存失败: {}", file.getOriginalFilename());
                }
            }
        } else {
            log.warn("没有接收到图片文件");
        }

        log.info("最终图片URL列表: {}", imageUrls);

        try {
            product.setImages(objectMapper.writeValueAsString(imageUrls));
            log.info("图片JSON: {}", product.getImages());
        } catch (JsonProcessingException e) {
            log.error("图片信息序列化失败", e);
            return ApiResponse.error("图片信息保存失败");
        }

        Product savedProduct = productRepository.save(product);
        log.info("商品保存成功，ID: {}, 图片字段: {}", savedProduct.getId(), savedProduct.getImages());
        return ApiResponse.success("商品发布成功", convertToResponse(savedProduct));
    }

    @Transactional
    public ApiResponse<Void> updateProductStatus(Long id, Integer status, Long userId) {
        Optional<Product> productOptional = productRepository.findById(id);
        
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        Product product = productOptional.get();
        
        if (!product.getUserId().equals(userId)) {
            return ApiResponse.error(403, "无权修改此商品");
        }

        product.setStatus(status);
        productRepository.save(product);

        return ApiResponse.success("状态更新成功", null);
    }

    @Transactional
    public ApiResponse<ProductResponse> updateProduct(Long id, ProductCreateRequest request, Long userId, List<MultipartFile> images) {
        Optional<Product> productOptional = productRepository.findById(id);
        
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        Product product = productOptional.get();
        
        if (!product.getUserId().equals(userId)) {
            return ApiResponse.error(403, "无权修改此商品");
        }

        if (request.getTitle() != null) {
            product.setTitle(request.getTitle());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getOriginalPrice() != null) {
            product.setOriginalPrice(request.getOriginalPrice());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getCategoryId() != null) {
            product.setCategoryId(request.getCategoryId());
        }
        if (request.getStock() != null) {
            product.setStock(request.getStock());
        }
        if (request.getContactInfo() != null) {
            product.setContactInfo(request.getContactInfo());
        }

        if (images != null && !images.isEmpty()) {
            List<String> imageUrls = new ArrayList<>();
            for (MultipartFile file : images) {
                String url = saveFile(file);
                if (url != null) {
                    imageUrls.add(url);
                }
            }
            try {
                product.setImages(objectMapper.writeValueAsString(imageUrls));
            } catch (JsonProcessingException e) {
                return ApiResponse.error("图片信息保存失败");
            }
        }

        Product savedProduct = productRepository.save(product);
        return ApiResponse.success("商品更新成功", convertToResponse(savedProduct));
    }

    @Transactional
    public ApiResponse<Void> deleteProduct(Long id, Long userId) {
        Optional<Product> productOptional = productRepository.findById(id);
        
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        Product product = productOptional.get();
        
        if (!product.getUserId().equals(userId)) {
            return ApiResponse.error(403, "无权删除此商品");
        }

        productRepository.delete(product);
        return ApiResponse.success("商品删除成功", null);
    }

    private String saveFile(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            log.info("上传目录绝对路径: {}", uploadPath);
            
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("创建上传目录: {}", uploadPath);
            }

            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : ".jpg";
            String newFilename = UUID.randomUUID().toString() + extension;

            Path filePath = uploadPath.resolve(newFilename).normalize();
            log.info("保存文件路径: {}", filePath);
            
            file.transferTo(filePath.toFile());
            
            // 验证文件是否成功保存
            if (Files.exists(filePath) && Files.size(filePath) > 0) {
                log.info("文件保存成功: {}, 大小: {} bytes", filePath, Files.size(filePath));
            } else {
                log.error("文件保存后验证失败: {}", filePath);
                throw new IOException("文件保存后验证失败");
            }

            return "/uploads/" + newFilename;
        } catch (IOException e) {
            log.error("文件上传失败: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("图片上传失败: " + e.getMessage(), e);
        }
    }

    private ProductResponse convertToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setTitle(product.getTitle());
        response.setPrice(product.getPrice());
        response.setOriginalPrice(product.getOriginalPrice());
        response.setDescription(product.getDescription());
        
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            List<String> imageList = new ArrayList<>();
            String imagesStr = product.getImages().trim();
            if (imagesStr.startsWith("[")) {
                // JSON array format
                try {
                    response.setImages(objectMapper.readValue(imagesStr, 
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)));
                } catch (JsonProcessingException e) {
                    imageList.add(imagesStr);
                    response.setImages(imageList);
                }
            } else {
                // Single URL format
                imageList.add(imagesStr);
                response.setImages(imageList);
            }
        } else {
            response.setImages(new ArrayList<>());
        }

        response.setCategoryId(product.getCategoryId());
        if (product.getCategoryId() != null) {
            categoryRepository.findById(product.getCategoryId())
                .ifPresent(c -> response.setCategoryName(c.getName()));
        }

        response.setStatus(product.getStatus());
        response.setStatusDesc(ProductStatus.fromCode(product.getStatus()) != null 
            ? ProductStatus.fromCode(product.getStatus()).getDescription() : "未知");
        
        response.setStock(product.getStock());
        response.setUserId(product.getUserId());
        
        userRepository.findById(product.getUserId())
            .ifPresent(u -> {
                response.setUserName(u.getNickname() != null ? u.getNickname() : u.getUsername());
                response.setUserAvatar(u.getAvatar());
            });

        response.setContactInfo(product.getContactInfo());
        response.setViews(product.getViews());
        response.setCreatedAt(product.getCreatedAt());

        return response;
    }
}
package com.mypersonalportifolio.food_delivery_api.application.use_case;

import com.mypersonalportifolio.food_delivery_api.application.storage.PhotoToStoreDTO;
import com.mypersonalportifolio.food_delivery_api.application.use_case.dto.ProductPhotoInputDTO;
import com.mypersonalportifolio.food_delivery_api.infrastructure.rest.interface_adapters.presenter.mapstruct.ProductPhotoMapper;
import com.mypersonalportifolio.food_delivery_api.infrastructure.storage.local.FailOnHandleFileException;
import com.mypersonalportifolio.food_delivery_api.application.storage.PhotoStorageService;
import com.mypersonalportifolio.food_delivery_api.application.use_case.concept.UseCase;
import com.mypersonalportifolio.food_delivery_api.domain.model.ProductPhoto;
import com.mypersonalportifolio.food_delivery_api.domain.repository.ProductRepository;
import com.mypersonalportifolio.food_delivery_api.domain.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Objects;

@Slf4j
@Service
public class UploadProductPhotoUseCase implements UseCase<ProductPhotoInputDTO, ProductPhoto> {

    private final ProductService productService;
    private final ProductRepository productRepository;
    private final PhotoStorageService photoStorageService;
    private final ProductPhotoMapper productPhotoMapper;


    public UploadProductPhotoUseCase(ProductService productService, ProductRepository productRepository,
                                     @Qualifier("S3StorageService") PhotoStorageService photoStorageService,
                                     ProductPhotoMapper productPhotoMapper) {
        this.productService = productService;
        this.productRepository = productRepository;
        this.photoStorageService = photoStorageService;
        this.productPhotoMapper = productPhotoMapper;
    }

    @Transactional
    @Override
    public ProductPhoto execute(ProductPhotoInputDTO productPhotoInput) {
        System.out.println("---------------------------------");
        System.out.println("storing in s3");
        System.out.println("---------------------------------");
        var photoCandidate = this.productPhotoMapper.toProductPhoto(productPhotoInput);

        var productTarget = productService.findValidProduct(productPhotoInput.getProductId());
        var oldPhoto = productTarget.getPhotoMetaData();

        try {
            var toStore = PhotoToStoreDTO.builder()
                    .fileName(photoCandidate.getFileName())
                    .fileContentType(productPhotoInput.getFile().getContentType())
                    .fileInputStream(productPhotoInput.getFile().getInputStream())
                    .build();

            photoStorageService.storePhoto(toStore);

            productTarget.setPhotoMetaData(photoCandidate);
            productRepository.saveAndFlush(productTarget);

            if (Objects.nonNull(oldPhoto)) {
                photoStorageService.removePhoto(oldPhoto.getFileName());
            }

            log.info("Product photo {} has been uploaded successfully.", photoCandidate);

            return photoCandidate;
        } catch (IOException e) {
            throw new FailOnHandleFileException("Erro ao receber arquivo para gravação", e);
        }

    }
}

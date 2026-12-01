package com.mypersonalportifolio.food_delivery_api.infrastructure.rest.controller.restaurant;

import com.mypersonalportifolio.food_delivery_api.application.use_case.RemoveProductPhotoUseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.RetrieveProductPhotoUseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.UploadProductPhotoUseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.dto.ProductPhotoInputDTO;
import com.mypersonalportifolio.food_delivery_api.domain.model.ProductPhoto;
import com.mypersonalportifolio.food_delivery_api.infrastructure.rest.interface_adapters.dto.ProductPhotoMetaDataRepresentationModel;
import com.mypersonalportifolio.food_delivery_api.infrastructure.rest.openapi.controller.RestaurantProductPhotoControllerOpenApi;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RequestMapping("restaurants/{restaurantId}/products/{productId}/photo")
@RestController
public class RestaurantProductPhotoController implements RestaurantProductPhotoControllerOpenApi {

    private final UploadProductPhotoUseCase uploadProductPhotoUseCase;
    private final RetrieveProductPhotoUseCase retrieveProductPhotoUseCase;
    private final RemoveProductPhotoUseCase removeProductPhotoUseCase;

    public RestaurantProductPhotoController(UploadProductPhotoUseCase uploadProductPhotoUseCase,
                                            RetrieveProductPhotoUseCase retrieveProductPhotoUseCase, RemoveProductPhotoUseCase removeProductPhotoUseCase) {
        this.uploadProductPhotoUseCase = uploadProductPhotoUseCase;
        this.retrieveProductPhotoUseCase = retrieveProductPhotoUseCase;
        this.removeProductPhotoUseCase = removeProductPhotoUseCase;
    }

    @ResponseStatus(HttpStatus.OK)
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductPhoto acceptPhoto(@PathVariable UUID restaurantId,
                                    @PathVariable UUID productId,
                                    @Valid @ModelAttribute ProductPhotoInputDTO productPhotoInputDTO) {
        productPhotoInputDTO.setProductId(productId);
        productPhotoInputDTO.setRestaurantId(restaurantId);


        return uploadProductPhotoUseCase.execute(productPhotoInputDTO);
    }


    @GetMapping
    public ResponseEntity<?> getResource(@PathVariable UUID restaurantId,
                                                           @PathVariable UUID productId,
                                                           @RequestHeader("Accept") String requestAccepts) throws HttpMediaTypeNotAcceptableException {
        ProductPhotoMetaDataRepresentationModel storedPhoto;
        try {
            storedPhoto = retrieveProductPhotoUseCase.execute(productId);

        } catch (IllegalStateException e) { //if it has no photo
            return ResponseEntity.noContent().build();
        }

        var s3UrlOptional =storedPhoto.getFileDetails().getFileS3Location();

        if (s3UrlOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.CONTENT_LOCATION, s3UrlOptional.get().toString())
                    .build();

        } else {

            var productPhotoMediaType = MediaType.parseMediaType(storedPhoto.getContentType());

            checkIfFileMediaTypeIsAcceptable(requestAccepts, productPhotoMediaType);

            var fileInputStream = storedPhoto.getFileDetails().getFileInputStream().get();

            return ResponseEntity.ok()
                    .contentType(productPhotoMediaType)
                    .contentLength(storedPhoto.getFileSize())
                    .body(new InputStreamResource( fileInputStream ));
        }
    }

    private void checkIfFileMediaTypeIsAcceptable(String requestAccepts, MediaType sourceFileMediaType) throws HttpMediaTypeNotAcceptableException {
        var requiredMediaTypes = Arrays.stream(Objects.requireNonNull(requestAccepts).split(","))
                .map(MediaType::valueOf)
                .toList();

        if (isNotAcceptableResponseMediaType(requiredMediaTypes, sourceFileMediaType))
            throw new HttpMediaTypeNotAcceptableException(requiredMediaTypes);
    }

    private boolean isNotAcceptableResponseMediaType(List<MediaType> mediaTypes, MediaType availableMediaType) {
        return ( mediaTypes.stream().noneMatch(availableMediaType::isCompatibleWith) && !mediaTypes.contains(MediaType.ALL) );
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping
    public void deleteProductPhoto(@PathVariable UUID restaurantId, @PathVariable UUID productId) {
        removeProductPhotoUseCase.execute(productId);
    }

}

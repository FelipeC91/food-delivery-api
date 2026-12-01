package com.mypersonalportifolio.food_delivery_api.infrastructure.rest.controller;

import com.mypersonalportifolio.food_delivery_api.application.use_case.RemoveProductPhotoUseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.RetrieveProductPhotoUseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.UploadProductPhotoUseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.dto.ProductPhotoInputDTO;
import com.mypersonalportifolio.food_delivery_api.infrastructure.rest.controller.restaurant.RestaurantProductPhotoController;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RestaurantProductPhotoControllerMockMvcTest extends MockMvcTestSupport {

    @Test
    void acceptsMultipartPutAndPassesFileToUploadUseCase() throws Exception {
        var uploadUseCase = mock(UploadProductPhotoUseCase.class);
        var controller = new RestaurantProductPhotoController(uploadUseCase,
                mock(RetrieveProductPhotoUseCase.class),
                mock(RemoveProductPhotoUseCase.class));
        var restaurantId = UUID.randomUUID();
        var productId = UUID.randomUUID();
        var fileContent = new byte[]{1, 2, 3};

        mockMvc(controller).perform(multipart("/restaurants/{restaurantId}/products/{productId}/photo",
                        restaurantId, productId)
                        .file(new MockMultipartFile("file", "dish.jpg", "image/jpeg", fileContent))
                        .param("description", "Dish photo")
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk());

        var inputCaptor = forClass(ProductPhotoInputDTO.class);
        verify(uploadUseCase).execute(inputCaptor.capture());
        assertEquals(restaurantId, inputCaptor.getValue().getRestaurantId());
        assertEquals(productId, inputCaptor.getValue().getProductId());
        assertArrayEquals(fileContent, inputCaptor.getValue().getFile().getBytes());
    }

    @Test
    void handlesDeleteRequest() throws Exception {
        var controller = new RestaurantProductPhotoController(mock(UploadProductPhotoUseCase.class),
                mock(RetrieveProductPhotoUseCase.class),
                mock(RemoveProductPhotoUseCase.class));

        mockMvc(controller).perform(delete("/restaurants/{restaurantId}/products/{productId}/photo",
                        UUID.randomUUID(), UUID.randomUUID()))
                .andExpect(status().isNoContent());
    }
}

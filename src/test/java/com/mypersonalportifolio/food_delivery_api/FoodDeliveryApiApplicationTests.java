package com.mypersonalportifolio.food_delivery_api;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
		"spring.docker.compose.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:food-delivery-api;MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.flyway.enabled=false",
		"application.storage.aws-s3.access-key=test-access-key",
		"application.storage.aws-s3.secret=test-secret-key",
		"application.storage.aws-s3.region=us-east-1",
		"application.storage.local.root-directory=target/test-storage"
})
@TestPropertySource("classpath:application-test.properties")
class FoodDeliveryApiApplicationTests {

	@MockitoBean(name = "jwkSource")
	private JWKSource<SecurityContext> jwkSource;


	@Test
	void contextLoads() {

	}

}

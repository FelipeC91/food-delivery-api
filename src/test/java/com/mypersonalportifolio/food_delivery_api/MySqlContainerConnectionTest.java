package com.mypersonalportifolio.food_delivery_api;

import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
class MySqlContainerConnectionTest {

	@Container
	private static final MySQLContainer mysql = new MySQLContainer("mysql:8.4");

	@Test
	void connectsToMySqlContainer() throws SQLException {
		try (var connection = DriverManager.getConnection(
				mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
			 var statement = connection.createStatement();
			 var result = statement.executeQuery("SELECT 1")) {
			result.next();
			assertEquals(1, result.getInt(1));
		}
	}
}

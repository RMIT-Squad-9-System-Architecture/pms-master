package com.roomscanner.pms;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PmsServiceApplicationTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void statusNamesTheServiceAndInstance() throws Exception {
		this.mvc.perform(get("/api/v1/status"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("pms-service"))
			.andExpect(jsonPath("$.instance").isNotEmpty());
	}

	@Test
	void healthIsUp() throws Exception {
		this.mvc.perform(get("/actuator/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void openApiDescribesTheStatusEndpoint() throws Exception {
		this.mvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/v1/status']").exists());
	}

}

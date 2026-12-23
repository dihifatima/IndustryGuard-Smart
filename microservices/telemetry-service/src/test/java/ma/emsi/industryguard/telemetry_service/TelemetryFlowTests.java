package ma.emsi.industryguard.telemetry_service;

import ma.emsi.industryguard.telemetry_service.client.EquipmentClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TelemetryFlowTests {

	@Autowired MockMvc mvc;
	@Autowired JdbcTemplate jdbc;
	@MockitoBean EquipmentClient equipmentClient;

	@Test
	void securite() throws Exception {
		mvc.perform(get("/api/telemetry")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/telemetry/batches")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TECHNICIAN"))))
				.andExpect(status().isForbidden());
		mvc.perform(get("/api/telemetry")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TECHNICIAN"))))
				.andExpect(status().isOk());
	}

	@Test
	void importCsvAvecLigneInvalide() throws Exception {
		Instant now = Instant.now();
		String csv = "timestamp;temperature\n" + now + ";21.5\n" + now.plusSeconds(1) + ";22\nxxx;23\n";
		var file = new MockMultipartFile("file", "test.csv", "text/csv", csv.getBytes());

		mvc.perform(multipart("/api/telemetry/import").file(file)
						.param("equipmentId", UUID.randomUUID().toString())
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
				.andExpect(status().isAccepted());

		String state = "IN_PROGRESS";
		for (int i = 0; i < 50 && state.equals("IN_PROGRESS"); i++) {
			Thread.sleep(200);
			state = jdbc.queryForObject("SELECT status FROM telemetry_batches", String.class);
		}
		assertEquals("COMPLETED_WITH_ERRORS", state);
		assertEquals(2, jdbc.queryForObject("SELECT count(*) FROM measurements", Integer.class));
	}
}

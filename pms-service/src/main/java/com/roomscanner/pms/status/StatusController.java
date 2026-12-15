package com.roomscanner.pms.status;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Instant;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tells callers which PMS answered: name, version and instance (pms-1 or pms-2 behind Caddy).
 * Lets the other squads check that they reach the shared PMS before any business endpoint exists.
 */
@RestController
@RequestMapping("/api/v1/status")
public class StatusController {

	private final String version;

	private final String instance;

	private final Instant startedAt = Instant.now();

	public StatusController(ObjectProvider<BuildProperties> build) {
		BuildProperties props = build.getIfAvailable();
		this.version = (props != null) ? props.getVersion() : "dev";
		this.instance = hostname();
	}

	@GetMapping
	public StatusResponse status() {
		return new StatusResponse("pms-service", this.version, this.instance, this.startedAt);
	}

	private static String hostname() {
		try {
			return InetAddress.getLocalHost().getHostName();
		}
		catch (UnknownHostException ex) {
			return "unknown";
		}
	}

	/** Body of {@code GET /api/v1/status}. */
	public record StatusResponse(String name, String version, String instance, Instant startedAt) {
	}

}

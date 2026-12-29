package com.mclarkdev.tools.libloggelf.lib;

import java.net.URI;
import java.net.UnknownHostException;

import org.json.JSONObject;

import com.mclarkdev.tools.liblog.lib.LibLogCachedLogWriter;
import com.mclarkdev.tools.liblog.lib.LibLogMessage;

/**
 * LibLogGELF // LibLogGELFLogWriter
 * 
 * @author Matthew R. Clark (MClarkDev.com, 2021-2026)
 */
public class LibLogGELFLogWriter extends LibLogCachedLogWriter {

	private final String appName;

	/**
	 * Identifies this writer for registration with LibLog.
	 *
	 * @return the {@code gelf} scheme
	 */
	public static String scheme() {
		return "gelf";
	}

	/**
	 * Creates a buffered TCP writer. The URI path without its leading slash
	 * supplies the JSON {@code host} field, defaulting to {@code JavaApp}.
	 * Call {@link #setup()} to start periodic flushing.
	 *
	 * @param uri destination with host, port, optional application path and optional {@code ?debug}
	 * @throws UnknownHostException if the destination host cannot be resolved
	 */
	public LibLogGELFLogWriter(URI uri) throws UnknownHostException {
		super(uri, new LibLogGELFStream(uri));

		String path = uri.getPath();
		this.appName = (path != null && path.length() > 1) ? path.substring(1) : "JavaApp";
	}

	/**
	 * Queues a JSON record for later delivery. Debug mode includes the calling
	 * class and line number.
	 *
	 * @param message log event to encode
	 */
	@Override
	public void write(LibLogMessage message) {

		JSONObject obj = (new JSONObject())//
				.put("host", appName)//
				.put("version", "1.1")//
				.put("time", message.getTime())//
				.put("stamp", message.getTimeStamp())//
				.put("facility", message.getLoggedFacility())//
				.put("message", message.getLoggedMessage())//
				.put("throwable", message.getLoggedThrowableString());

		if (debug) {
			obj.put("className", message.getLoggedClassName());
			obj.put("classLine", message.getLoggedLineNumber());
		}

		cache(obj.toString());
	}
}

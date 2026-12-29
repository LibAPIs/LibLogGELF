package com.mclarkdev.tools.libloggelf.lib;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.UnknownHostException;

import com.mclarkdev.tools.liblog.LibLog;
import com.mclarkdev.tools.liblog.lib.LibLogTCPStream;

/**
 * LibLogGELF // LibLogGELFStream
 * 
 * @author Matthew R. Clark (MClarkDev.com, 2021-2026)
 */
public class LibLogGELFStream extends LibLogTCPStream {

	/**
	 * Resolves the host and defers the TCP connection until the first write.
	 *
	 * @param uri destination URI with host and TCP port
	 * @throws UnknownHostException if host resolution fails
	 */
	public LibLogGELFStream(URI uri) throws UnknownHostException {
		super(uri);
	}

	/**
	 * Connects as needed and flushes one message followed by a zero byte.
	 * A failed write disconnects the socket so a later attempt can reconnect.
	 *
	 * @param message serialized GELF message without a terminator
	 * @return {@code true} after a local flush, or {@code false} on connection or write failure
	 */
	@Override
	public boolean write(String message) {
		if (!connected() && !connect(false)) {
			return false;
		}

		try {

			// Get the output stream
			OutputStream out = //
					logSocket.getOutputStream();

			// Only one writer at a time
			synchronized (out) {

				// Send the log message
				out.write(message.getBytes());
				out.write((byte) 0x00);
				out.flush();
			}
			return true;

		} catch (IOException e) {

			// Log the write failure
			LibLog.log("logger", "Failed to write message.", e);

			// Force reconnect
			disconnect();
			return false;
		}
	}
}

package org.apache.logging.log4j.message;

public interface MessageFactory {
	Message newMessage(String text, Object... args);
}

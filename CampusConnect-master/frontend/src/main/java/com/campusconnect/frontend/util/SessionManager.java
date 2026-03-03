package com.campusconnect.frontend.util;

import com.campusconnect.frontend.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SessionManager {
    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);
    private static UserDTO currentUser;

    public static UserDTO getCurrentUser() {
        logger.debug("Getting current user: {}", currentUser != null ? currentUser.getUsername() : "null");
        return currentUser;
    }

    public static void setCurrentUser(UserDTO user) {
        logger.info("Setting current user: {}", user != null ? user.getUsername() : "null");
        currentUser = user;
    }

    public static void clearSession() {
        logger.info("Clearing session");
        currentUser = null;
    }
} 
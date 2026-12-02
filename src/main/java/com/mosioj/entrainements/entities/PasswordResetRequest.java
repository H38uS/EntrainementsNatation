package com.mosioj.entrainements.entities;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

public class PasswordResetRequest {

	/**
	 * The number of hours for which this request is valid.
	 */
	private static final int VALIDITY_PERIOD_IN_HOURS = 3;

	private Long id;

	private Long userId;
	
	private Long token;

	@CreationTimestamp
	private LocalDateTime createdAt;

	/** Default constructor for Hibernate */
	public PasswordResetRequest() {
		// Default constructor for Hibernate
	}

	/**
	 * A new request.
	 * 
	 * @param userId For this user.
	 * @param token The validity token.
	 */
	public static PasswordResetRequest of(long userId, long token) {
		PasswordResetRequest instance = new PasswordResetRequest();
		instance.userId = userId;
		instance.token = token;
		return instance;
	}

	/**
	 * 
	 * @return True if and only if this request is still valid.
	 */
	public boolean isValid() {
		if (userId == null || token == null || createdAt == null) {
			return false;
		}
		return LocalDateTime.now().isBefore(createdAt.plusHours(VALIDITY_PERIOD_IN_HOURS)); 
	}

    public void setId(long id) {
        this.id = id;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUserId() {
        return userId;
    }

	public Long getToken() {
		return token;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}

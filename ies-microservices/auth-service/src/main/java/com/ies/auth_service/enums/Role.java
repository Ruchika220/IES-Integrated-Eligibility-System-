package com.ies.auth_service.enums;

/**
 * Enumeration defining the specific authorization levels used to govern Role-Based Access Control (RBAC).
 * <p>
 * These roles map directly into GrantedAuthorities inside the security context filter stack,
 * dictating structural endpoint restrictions.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026[cite: 18]
 */
public enum Role {

	/**
	 * Platform Administrator possessing complete read and write access across system components,
	 * including user provisioning, global configuration management, and system actuator diagnostics.
	 */
	ADMIN,

	/**
	 * Internal operations worker authorized to process case files, evaluate documentation metadata,
	 * and manage workflow lifecycles.
	 */
	CASE_WORKER,

	/**
	 * Public system consumer eligible to perform self-registration, manage personal profiles,
	 * submit case requests, and track public applications.
	 */
	CITIZEN

}
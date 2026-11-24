package com.portfolio.finance.shared.dto;

/**
 * A lightweight pointer to a related resource, e.g. "account": { "id": 1, "name": "Main Checking" }.
 * Lets the client show the name without an extra request. Shared by every response that
 * points to another resource.
 */
public record Reference(Long id, String name) {
}

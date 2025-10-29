package com.auth.model.request;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RolePermissionUpdateRequest {
	 private String roleName;
	 private Set<PermissionUpdateRequest> permissions;
}

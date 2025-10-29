package com.auth.model.request;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleRequest {

	private String roleName;
	private String description;
	private Long permissionCount;
	private List<PermissionRequest> permissions;
}

package com.auth.model;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "roles")    
public class Role {

	    @Id
	    @GeneratedValue(strategy = GenerationType.UUID)
	    private String id;

	    @NotNull(message = "Role name is required")
	    @Column(nullable = false, unique = true)
	    private String roleName;
	    
	    @NotNull(message = "Role description is required")
	    @Column(nullable = false)
	    private String description;
	    
	    private Long permissionCount;
	    
	    @ManyToMany(fetch = FetchType.EAGER)
	    @JoinTable(
	        name = "role_permissions",
	        joinColumns = @JoinColumn(name="role_id"),
	        inverseJoinColumns = @JoinColumn(name="permission_id")
	    )
	    private Set<Permission> permissions;
	    
}

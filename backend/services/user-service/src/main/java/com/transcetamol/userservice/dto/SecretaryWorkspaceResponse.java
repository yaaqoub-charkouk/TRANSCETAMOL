package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.WorkspaceMode;
import java.util.List;

public record SecretaryWorkspaceResponse(WorkspaceMode workspaceMode,
                                         List<SecretaryWorkspaceDoctor> doctors) {
}

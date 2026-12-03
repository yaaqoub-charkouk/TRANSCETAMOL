package com.transcetamol.userservice.dto;
import com.transcetamol.userservice.models.enums.FriendshipStatus;
import java.util.UUID;
public record FriendResponse(UUID userId, String firstName, String lastName,
                             UUID profilePictureId, FriendshipStatus friendshipStatus) {}

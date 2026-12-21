package com.gresk.modules.social.domain.model;

import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;

public record UserSummary(UserId id, String name, String city, AssetId avatarAssetId) {}

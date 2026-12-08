package io.github.pgatzka.fence.tarkov;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GameMode {
    // SEASONAL("pvp-season", "seasonal"),
    // PVE("pve", "pve"),
    PVP("regular", "pvp");

    private final String id;

    private final String prettyName;

}

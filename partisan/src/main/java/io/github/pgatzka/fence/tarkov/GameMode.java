package io.github.pgatzka.fence.tarkov;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GameMode {
    PVP("regular", "pvp"),
    PVE("pve", "pve"),
    SEASONAL("pvp-season", "seasonal");

    private final String id;

    private final String prettyName;

}

-- One row per cosmetic a player owns. A player who owns nothing has no row: the default costs no
-- storage and no read.
CREATE TABLE IF NOT EXISTS {prefix}owned (
    player_id VARCHAR(36) NOT NULL,
    cosmetic  VARCHAR(64) NOT NULL,
    PRIMARY KEY (player_id, cosmetic)
);

-- One row per category a player is wearing something in. A bare category has no row.
--
-- The cosmetic named here is not a foreign key into the owned table on purpose. A revoke clears both in
-- one transaction, and a row that names a cosmetic a later file edit removed still has to be readable so
-- that the player can take it off.
CREATE TABLE IF NOT EXISTS {prefix}equipped (
    player_id VARCHAR(36) NOT NULL,
    category  VARCHAR(16) NOT NULL,
    cosmetic  VARCHAR(64) NOT NULL,
    PRIMARY KEY (player_id, category)
);

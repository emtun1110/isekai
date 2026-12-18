/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class Rally {
    static final int WINDOW = 60;
    final Map<UUID, Team> teams = new HashMap<UUID, Team>();

    Rally() {
    }

    Team make(List<UUID> list, long l) {
        Team team = new Team(list, l);
        for (UUID uUID : list) {
            this.drop(uUID);
        }
        for (UUID uUID : list) {
            this.teams.put(uUID, team);
        }
        return team;
    }

    Team drop(UUID uUID) {
        Team team = this.teams.get(uUID);
        if (team != null) {
            for (UUID uUID2 : team.roster) {
                this.teams.remove(uUID2, team);
            }
        }
        return team;
    }

    Team get(UUID uUID, long l) {
        Team team = this.teams.get(uUID);
        if (team != null && l >= team.deadline) {
            this.drop(uUID);
            return null;
        }
        return team;
    }

    void expire(long l) {
        this.teams.values().removeIf(team -> l >= team.deadline);
    }

    void clear() {
        this.teams.clear();
    }

    static final class Team {
        final List<UUID> roster;
        final Set<UUID> yes = new LinkedHashSet<UUID>();
        final long deadline;

        Team(List<UUID> list, long l) {
            this.roster = List.copyOf(list);
            if (list.size() < 2 || list.size() > 5 || new HashSet<UUID>(list).size() != list.size()) {
                throw new IllegalArgumentException();
            }
            this.deadline = l + 1200L;
        }

        int seconds(long l) {
            return (int)Math.max(0L, Math.min(60L, (this.deadline - l + 19L) / 20L));
        }

        boolean vote(UUID uUID, long l) {
            return l < this.deadline && this.roster.contains(uUID) && this.yes.add(uUID);
        }

        boolean ready() {
            return this.yes.size() == this.roster.size();
        }
    }

    static final class Bond {
        boolean used;

        Bond() {
        }

        boolean protect(int n, boolean bl, double d) {
            if (this.used || bl || n <= 0 || !(d >= 0.0) || !(d <= 64.0)) {
                return false;
            }
            this.used = true;
            return true;
        }
    }
}


package io.github.julianachavespalm.cardgateway.domain;

import java.util.List;

/**
 * Catálogo especializado de prefixos e faixas de BIN da bandeira Elo.
 * Trata casos complexos e fragmentados característicos do mercado brasileiro.
 */
public final class EloBinCatalog {

    private EloBinCatalog() {}

    private static final List<String> ELO_PREFIXES = List.of(
        "401178", "401179", "438935", "457631", "457632", "504175", "627780", "636297", "636368"
    );

    private static final List<int[]> ELO_RANGES = List.of(
        new int[]{506699, 506778},
        new int[]{509000, 509999},
        new int[]{650031, 650033},
        new int[]{650035, 650051},
        new int[]{650405, 650439},
        new int[]{650485, 650538},
        new int[]{650541, 650598},
        new int[]{650700, 650718},
        new int[]{650720, 650727},
        new int[]{650901, 650978},
        new int[]{651652, 651674},
        new int[]{655000, 655019},
        new int[]{655021, 655058}
    );

    public static boolean isElo(String pan) {
        if (pan == null || pan.length() != 16) {
            return false;
        }

        for (String prefix : ELO_PREFIXES) {
            if (pan.startsWith(prefix)) {
                return true;
            }
        }

        if (pan.length() >= 6) {
            try {
                int prefix6 = Integer.parseInt(pan.substring(0, 6));
                for (int[] range : ELO_RANGES) {
                    if (prefix6 >= range[0] && prefix6 <= range[1]) {
                        return true;
                    }
                }
            } catch (NumberFormatException ignored) {
                return false;
            }
        }

        return false;
    }
}

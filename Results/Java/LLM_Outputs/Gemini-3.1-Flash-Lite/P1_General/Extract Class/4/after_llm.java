package org.elasticsearch.xpack.ml.utils;

import org.elasticsearch.common.io.Streams;
import org.elasticsearch.common.logging.DeprecationCategory;
import org.elasticsearch.common.logging.DeprecationLogger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import static java.util.Map.entry;

public final class DomainSplitFunction {

    private static final Map<String, String> UNDER = Map.ofEntries(
            entry("bd", "i"), entry("np", "i"), entry("jm", "i"), entry("fj", "i"),
            entry("fk", "i"), entry("ye", "i"), entry("sch.uk", "i"), entry("bn", "i"),
            entry("kitakyushu.jp", "i"), entry("kobe.jp", "i"), entry("ke", "i"),
            entry("sapporo.jp", "i"), entry("kh", "i"), entry("mm", "i"), entry("il", "i"),
            entry("yokohama.jp", "i"), entry("ck", "i"), entry("nagoya.jp", "i"),
            entry("sendai.jp", "i"), entry("kw", "i"), entry("er", "i"), entry("mz", "i"),
            entry("platform.sh", "p"), entry("gu", "i"), entry("nom.br", "i"),
            entry("zm", "i"), entry("pg", "i"), entry("ni", "i"),
            entry("kawasaki.jp", "i"), entry("zw", "i")
    );

    private static final Map<String, String> EXCLUDED = Map.of(
            "city.yokohama.jp", "i", "teledata.mz", "i", "city.kobe.jp", "i",
            "city.sapporo.jp", "i", "city.kawasaki.jp", "i", "city.nagoya.jp", "i",
            "www.ck", "i", "city.sendai.jp", "i", "city.kitakyushu.jp", "i"
    );

    private static final Map<String, String> EXACT;
    private static final DeprecationLogger DEPRECATION_LOGGER = DeprecationLogger.getLogger(DomainSplitFunction.class);

    static {
        EXACT = AccessController.doPrivileged((PrivilegedAction<Map<String, String>>) () -> {
            try (var stream = DomainSplitFunction.class.getClassLoader()
                            .getResourceAsStream("org/elasticsearch/xpack/ml/utils/exact.properties")) {
                return Streams.readAllLines(stream)
                        .stream()
                        .map(line -> line.split("="))
                        .collect(Collectors.toUnmodifiableMap(split -> split[0].intern(), split -> split[1].intern()));
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    private DomainSplitFunction() {}

    private static String replaceDots(String input) {
        return input.replace('。', '.').replace('．', '.').replace('｡', '.');
    }

    private static List<String> splitDomain(String domain) {
        return Arrays.asList(replaceDots(domain).split("\\."));
    }

    private static int findPublicSuffix(List<String> parts) {
        int partsSize = parts.size();
        for (int i = 0; i < partsSize; i++) {
            String ancestorName = String.join(".", parts.subList(i, partsSize));
            if (EXACT.containsKey(ancestorName)) {
                return i;
            }
            if (EXCLUDED.containsKey(ancestorName)) {
                return i + 1;
            }
            int firstDot = ancestorName.indexOf('.');
            if (firstDot != -1 && UNDER.containsKey(ancestorName.substring(firstDot + 1))) {
                return i;
            }
        }
        return -1;
    }

    private static String ancestor(List<String> parts, int levels) {
        return String.join(".", parts.subList(levels, parts.size()));
    }

    private static String topPrivateDomain(String name, List<String> parts, int publicSuffixIndex) {
        if (publicSuffixIndex == 1) return name;
        if (publicSuffixIndex <= 0) throw new IllegalArgumentException("Not under a public suffix: " + name);
        return ancestor(parts, publicSuffixIndex - 1);
    }

    public static List<String> domainSplit(String host, Map<String, Object> params) {
        AccessController.doPrivileged((PrivilegedAction<Void>) () -> {
            DEPRECATION_LOGGER.warn(DeprecationCategory.API, "domainSplit",
                    "Method [domainSplit] taking params is deprecated. Remove the params argument.");
            return null;
        });
        return domainSplit(host);
    }

    public static List<String> domainSplit(String host) {
        String trimmedHost = host.trim();
        if (trimmedHost.contains(":")) return Arrays.asList("", trimmedHost);
        
        if (trimmedHost.chars().allMatch(c -> Character.isDigit(c) || c == '.')) {
            return trimmedHost.equals(".") ? Arrays.asList("", "") : Arrays.asList("", trimmedHost);
        }

        String normalizedHost = trimmedHost.toLowerCase(Locale.ROOT);
        List<String> parts = splitDomain(normalizedHost);
        int publicSuffixIndex = findPublicSuffix(parts);
        
        if (publicSuffixIndex == 0) return Arrays.asList("", trimmedHost);

        String highestRegistered;
        if (publicSuffixIndex == -1) {
            if (parts.isEmpty()) return Arrays.asList("", trimmedHost);
            if (parts.size() == 1) return Arrays.asList("", trimmedHost);
            
            String lastPart = parts.get(parts.size() - 1);
            if (parts.size() > 2 && lastPart.chars().allMatch(Character::isDigit)) {
                highestRegistered = parts.get(parts.size() - 2) + '.' + lastPart;
            } else {
                highestRegistered = lastPart;
            }
        } else {
            highestRegistered = topPrivateDomain(normalizedHost, parts, publicSuffixIndex);
        }

        String subDomain = trimmedHost.substring(0, Math.max(0, trimmedHost.length() - highestRegistered.length()));
        if (subDomain.endsWith(".")) subDomain = subDomain.substring(0, subDomain.length() - 1);
        
        return Arrays.asList(subDomain, highestRegistered);
    }
}
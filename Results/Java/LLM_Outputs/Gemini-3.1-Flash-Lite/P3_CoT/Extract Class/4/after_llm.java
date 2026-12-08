package org.elasticsearch.xpack.ml.utils;

import org.elasticsearch.common.io.Streams;
import org.elasticsearch.common.logging.DeprecationCategory;
import org.elasticsearch.common.logging.DeprecationLogger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.Map.entry;

/**
 * Registry responsible for holding and querying domain suffix rules.
 */
class DomainSuffixRegistry {
    static final Map<String, String> EXACT;
    static final Map<String, String> UNDER = Map.ofEntries(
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

    static final Map<String, String> EXCLUDED = Map.of(
            "city.yokohama.jp", "i", "teledata.mz", "i", "city.kobe.jp", "i",
            "city.sapporo.jp", "i", "city.kawasaki.jp", "i", "city.nagoya.jp", "i",
            "www.ck", "i", "city.sendai.jp", "i", "city.kitakyushu.jp", "i"
    );

    static {
        EXACT = AccessController.doPrivileged((PrivilegedAction<Map<String, String>>) () -> {
            try (var stream = DomainSplitFunction.class.getClassLoader()
                    .getResourceAsStream("org/elasticsearch/xpack/ml/utils/exact.properties")) {
                return Streams.readAllLines(stream).stream()
                        .map(line -> line.split("="))
                        .collect(Collectors.toUnmodifiableMap(s -> s[0].intern(), s -> s[1].intern()));
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}

public final class DomainSplitFunction {

    private static final DeprecationLogger deprecationLogger = DeprecationLogger.getLogger(DomainSplitFunction.class);

    private DomainSplitFunction() {}

    public static List<String> domainSplit(String host, Map<String, Object> params) {
        AccessController.doPrivileged((PrivilegedAction<Void>) () -> {
            deprecationLogger.warn(DeprecationCategory.API, "domainSplit", "Method [domainSplit] taking params is deprecated.");
            return null;
        });
        return domainSplit(host);
    }

    public static List<String> domainSplit(String host) {
        host = host.trim();
        if (host.contains(":")) return Arrays.asList("", host);
        
        if (isTentativeIP(host)) {
            return host.equals(".") ? Arrays.asList("", "") : Arrays.asList("", host);
        }

        String normalizedHost = host.toLowerCase(Locale.ROOT);
        List<String> parts = splitDomain(normalizedHost);
        int publicSuffixIndex = findPublicSuffix(parts);

        if (publicSuffixIndex == 0) return Arrays.asList("", host);

        String highestRegistered = (publicSuffixIndex == -1) 
            ? resolveInternalDomain(parts, host) 
            : topPrivateDomain(normalizedHost, parts, publicSuffixIndex);

        String subDomain = host.substring(0, Math.max(0, host.length() - highestRegistered.length()));
        if (subDomain.endsWith(".")) subDomain = subDomain.substring(0, subDomain.length() - 1);
        
        return Arrays.asList(subDomain, highestRegistered);
    }

    private static boolean isTentativeIP(String host) {
        for (int i = 0; i < host.length(); i++) {
            if (!(Character.isDigit(host.charAt(i)) || host.charAt(i) == '.')) return false;
        }
        return true;
    }

    private static List<String> splitDomain(String domain) {
        String output = domain.replace('。', '.').replace('．', '.').replace('｡', '.');
        return Arrays.asList(output.split("\\."));
    }

    private static int findPublicSuffix(List<String> parts) {
        for (int i = 0; i < parts.size(); i++) {
            String ancestorName = String.join(".", parts.subList(i, parts.size()));
            if (DomainSuffixRegistry.EXACT.containsKey(ancestorName)) return i;
            if (DomainSuffixRegistry.EXCLUDED.containsKey(ancestorName)) return i + 1;
            String[] pieces = ancestorName.split("\\.");
            if (pieces.length >= 2 && DomainSuffixRegistry.UNDER.containsKey(pieces[1])) return i;
        }
        return -1;
    }

    private static String resolveInternalDomain(List<String> parts, String host) {
        if (parts.isEmpty() || parts.size() == 1) return host;
        if (parts.size() > 2) {
            String last = parts.get(parts.size() - 1);
            boolean allNumeric = last.chars().allMatch(Character::isDigit);
            return allNumeric ? parts.get(parts.size() - 2) + '.' + last : last;
        }
        return parts.get(parts.size() - 1);
    }

    private static String topPrivateDomain(String name, List<String> parts, int publicSuffixIndex) {
        if (publicSuffixIndex == 1) return name;
        if (publicSuffixIndex <= 0) throw new IllegalArgumentException("Not under a public suffix: " + name);
        String ancestor = String.join(".", parts.subList(publicSuffixIndex - 1, parts.size()));
        return ancestor.endsWith(".") ? ancestor.substring(0, ancestor.length() - 1) : ancestor;
    }
}
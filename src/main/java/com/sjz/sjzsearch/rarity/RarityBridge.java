package com.sjz.sjzsearch.rarity;

import com.sjz.sjzsearch.SJZSearch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * Soft bridge to RarityCore. Reflection keeps this mod loadable without RarityCore
 * and avoids hard coupling to a specific RarityCore build.
 */
public final class RarityBridge {
    private static final boolean LOADED = detectLoaded();
    private static boolean initialized;
    private static Method getRarityMethod;
    private static Method isCalculatingMethod;
    private static Method countMethod;
    private static Method colorMethod;
    private static boolean warned;

    private RarityBridge() {
    }

    private static boolean detectLoaded() {
        try {
            return ModList.get() != null && ModList.get().isLoaded("raritycore");
        } catch (Throwable t) {
            return false;
        }
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!LOADED) {
            return;
        }
        getRarityMethod = findMethod("org.yanbwe.raritycore.api.RarityCoreAPI", "getRarity", ItemStack.class);
        isCalculatingMethod = findMethod("org.yanbwe.raritycore.calc.AutoRarityCalculator", "isCalculating");
        countMethod = findMethod("org.yanbwe.raritycore.api.RarityCoreAPI", "getAllRarityEntries");
        colorMethod = findMethod("org.yanbwe.raritycore.api.RarityCoreAPI", "getRarityRgbColor", int.class);
        SJZSearch.LOGGER.info("RarityCore bridge ready: getRarity={}, isCalculating={}, count={}, color={}",
                getRarityMethod != null, isCalculatingMethod != null, countMethod != null, colorMethod != null);
    }

    private static Method findMethod(String className, String methodName, Class<?>... params) {
        try {
            Class<?> cls = Class.forName(className);
            Method method = cls.getMethod(methodName, params);
            method.setAccessible(true);
            return method;
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean isRarityCoreLoaded() {
        return LOADED;
    }

    public static int getRarity(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 1;
        }
        if (LOADED) {
            init();
            if (isCalculating()) {
                return fallbackRarity(stack);
            }
            if (getRarityMethod != null) {
                try {
                    Object value = getRarityMethod.invoke(null, stack);
                    if (value instanceof Integer i) {
                        return Math.max(1, i);
                    }
                    if (value instanceof Number n) {
                        return Math.max(1, n.intValue());
                    }
                } catch (Throwable t) {
                    if (!warned) {
                        warned = true;
                        SJZSearch.LOGGER.warn("RarityCore rarity lookup failed; using vanilla fallback", t);
                    }
                }
            }
        }
        return fallbackRarity(stack);
    }

    public static int fallbackRarity(ItemStack stack) {
        Rarity rarity = stack.getRarity();
        return switch (rarity) {
            case COMMON -> 1;
            case UNCOMMON -> 2;
            case RARE -> 3;
            case EPIC -> 4;
        };
    }

    public static boolean isCalculating() {
        if (!LOADED) {
            return false;
        }
        init();
        if (isCalculatingMethod == null) {
            return false;
        }
        try {
            Object value = isCalculatingMethod.invoke(null);
            return value instanceof Boolean b && b;
        } catch (Throwable t) {
            return false;
        }
    }

    public static int rarityEntryCount() {
        if (!LOADED) {
            return 0;
        }
        init();
        if (countMethod == null) {
            return 0;
        }
        try {
            Object value = countMethod.invoke(null);
            if (value instanceof java.util.Map<?, ?> map) {
                return map.size();
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    public static synchronized void reset() {
        initialized = false;
        getRarityMethod = null;
        isCalculatingMethod = null;
        countMethod = null;
        colorMethod = null;
    }

    public static int color(int rarity) {
        if (LOADED) {
            init();
            if (colorMethod != null) {
                try {
                    Object value = colorMethod.invoke(null, rarity);
                    if (value instanceof Integer rgb) {
                        return 0xFF000000 | (rgb & 0xFFFFFF);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return switch (rarity) {
            case 2 -> 0xFF4CAF50;
            case 3 -> 0xFF3F51B5;
            case 4 -> 0xFF9C27B0;
            case 5 -> 0xFFFF9800;
            case 6 -> 0xFFF44336;
            case 7 -> 0xFFFFD700;
            default -> 0xFF9E9E9E;
        };
    }
}

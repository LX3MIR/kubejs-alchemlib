package xyz.lx3mir.kubejsalchem;

import com.smashingmods.chemlib.api.MatterState;
import com.smashingmods.chemlib.api.MetalType;
import com.smashingmods.chemlib.common.items.ElementItem;
import com.smashingmods.chemlib.registry.ItemRegistry;

@SuppressWarnings("unused")
public class KjsAlchemUtils {

    public static String parseColor(String color) {
        String hexColor = "FFFFFF";
        String colorInput = color;
        try {
            if (colorInput.startsWith("#")) {
                colorInput = colorInput.substring(1);
            }

            if (colorInput.contains(".")) {
                // Remove decimal point by casting to int
                int intColor = (int) Double.parseDouble(colorInput);
                hexColor = String.format("%06X", intColor);
            } else if (colorInput.startsWith("0x")) {
                int intColor = Integer.parseInt(colorInput.substring(2), 16);
                hexColor = String.format("%06X", intColor);
            } else if (colorInput.matches("\\d+")) {
                int intColor = Integer.parseInt(colorInput);
                hexColor = String.format("%06X", intColor);
            } else if (colorInput.matches("[0-9A-Fa-f]{6}")) {
                hexColor = colorInput.toUpperCase();
            } else {
                KubeJSAlchem.LOGGER.warn("Invalid color value '{}', defaulting to FFFFFF", colorInput);
            }
        } catch (NumberFormatException e) {
            KubeJSAlchem.LOGGER.warn("Failed to parse color '{}', defaulting to FFFFFF", colorInput);
        }
        return hexColor;
    }

    public static String parseColor(int r, int g, int b) {
        return String.format("%06X", r << 16 | g << 8 | b);
    }

    public static String parseColor(int v) {
        return String.format("%06X", v);
    }

    @SuppressWarnings("all")
    public static String numberToSuperScript(int x) {
        if (x == 0) return "\u2070"; // Handle zero case

        StringBuilder sb = new StringBuilder();
        boolean isNegative = x < 0;
        x = Math.abs(x);

        while (x > 0) {
            int digit = x % 10;
            switch (digit) {
                case 1 -> sb.append('\u00B9');
                case 2 -> sb.append('\u00B2');
                case 3 -> sb.append('\u00B3');
                case 0 -> sb.append('\u2070');
                default -> sb.append((char) ('\u2070' + digit));
            }
            x /= 10;
        }

        if (isNegative) {
            sb.append('\u207B'); // Superscript minus sign
        }

        return sb.reverse().toString();
    }

    public static int getElementPeriod(String element) {
        if (element == null) return 0;
        return ItemRegistry.getElementByName(element).map(ElementItem::getPeriod).orElse(0);
    }

    public static int getElementGroup(String element) {
        if (element == null) return 0;
        return ItemRegistry.getElementByName(element).map(ElementItem::getGroup).orElse(0);
    }

    public static int getElementAtomicNumber(String element) {
        if (element == null) return 0;
        return ItemRegistry.getElementByName(element).map(ElementItem::getAtomicNumber).orElse(0);
    }

    public static MatterState getElementMatterState(String element) {
        if (element == null) return null;
        return ItemRegistry.getElementByName(element).map(ElementItem::getMatterState).orElse(null);
    }

    public static MetalType getElementMetalType(String element) {
        if (element == null) return null;
        return ItemRegistry.getElementByName(element).map(ElementItem::getMetalType).orElse(null);
    }

    public static String getElementAbbreviation(String element) {
        if (element == null) return null;
        return ItemRegistry.getElementByName(element).map(ElementItem::getAbbreviation).orElse(null);
    }

}

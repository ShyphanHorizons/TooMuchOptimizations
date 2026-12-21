#!/usr/bin/env python3
"""Apply the EMI early-classloading compatibility patch to a GTCEu source checkout.

Target: GTCEu 1.21.1-8.0.4 source. Run from the GTCEu repository root:
    python path/to/apply_gtceu_emi_fix.py
Then rebuild GTCEu with Java 21. This does not patch an already-built GTCEu jar.
"""
from pathlib import Path

ROOT = Path.cwd()
CONFIG = ROOT / "src/main/resources/gtceu.mixins.json"
UTIL = ROOT / "src/main/java/com/gregtechceu/gtceu/utils/GTUtil.java"
ACCESSOR = ROOT / "src/main/java/com/gregtechceu/gtceu/core/mixins/emi/EmiApiAccessor.java"

def replace_once(path: Path, old: str, new: str) -> None:
    data = path.read_text(encoding="utf-8")
    count = data.count(old)
    if count != 1:
        raise SystemExit(f"Expected exactly one occurrence in {path}: {old!r}; found {count}")
    path.write_text(data.replace(old, new, 1), encoding="utf-8")

for path in (CONFIG, UTIL, ACCESSOR):
    if not path.is_file():
        raise SystemExit(f"Not a matching GTCEu source checkout; missing {path}")

replace_once(CONFIG, '        "emi.EmiApiAccessor",\n', "")
replace_once(UTIL,
    "import com.gregtechceu.gtceu.core.mixins.emi.EmiApiAccessor;\n",
    "")
replace_once(UTIL,
    "import java.lang.reflect.ParameterizedType;\n",
    "import java.lang.reflect.Method;\nimport java.lang.reflect.ParameterizedType;\n")
replace_once(UTIL,
    "import dev.emi.emi.api.stack.EmiStack;\n",
    "import dev.emi.emi.api.stack.EmiIngredient;\nimport dev.emi.emi.api.stack.EmiStack;\n")
replace_once(UTIL,
    "            EmiApiAccessor.gtceu$setPages(recipes, EmiStack.EMPTY);\n",
    "            invokeEmiSetPages(recipes, EmiStack.EMPTY);\n")
replace_once(UTIL,
    "    private static class EmiCallWrapper {\n\n        public static void openRecipeCategory(GTRecipeCategory category) {",
    """    private static class EmiCallWrapper {

        private static void invokeEmiSetPages(Map<EmiRecipeCategory, List<EmiRecipe>> recipes,
                                               EmiIngredient stack) {
            try {
                // Resolve the private EMI implementation only when the user opens a GTCEu recipe category.
                Method method = EmiApi.class.getDeclaredMethod("setPages", Map.class, EmiIngredient.class);
                if (!method.trySetAccessible()) {
                    throw new IllegalStateException("EMI EmiApi#setPages is not reflectively accessible");
                }
                method.invoke(null, recipes, stack);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Could not open the requested GTCEu EMI recipe category", exception);
            }
        }

        public static void openRecipeCategory(GTRecipeCategory category) {""")
ACCESSOR.unlink()
print("Patched GTCEu sources: removed the early EmiApiAccessor mixin and deferred the call.")
print("Next: run the GTCEu Gradle build with Java 21 and test EMI category navigation in-game.")

/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2026, Pylo, opensource contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package net.mcreator.element.converter.v2026_3;

import com.google.gson.JsonElement;
import net.mcreator.element.GeneratableElement;
import net.mcreator.element.converter.IConverter;
import net.mcreator.element.parts.MItemBlock;
import net.mcreator.element.types.Recipe;
import net.mcreator.workspace.Workspace;

import java.util.Set;

/**
 * Wildcard ("any x") entries listed below were removed from the data list in 2024.3 without converting existing
 * references, so recipes using them now map to air. This converter rewrites such entries to the explicit first
 * variant (e.g. Items.COAL#0) so the recipes are generated again. This is needed now as 26.3 crashes on invalid recipes.
 */
public class RecipeRemovedWildcardItemsFixer implements IConverter {

	private static final Set<String> REMOVED_WILDCARDS = Set.of("Items.COAL", "Items.FISH", "Items.COOKED_FISH");

	@Override
	public GeneratableElement convert(Workspace workspace, GeneratableElement input, JsonElement jsonElementInput) {
		Recipe recipe = (Recipe) input;

		if (recipe.recipeSlots != null) {
			for (int i = 0; i < recipe.recipeSlots.length; i++)
				recipe.recipeSlots[i] = fixWildcard(workspace, recipe.recipeSlots[i]);
		}
		recipe.recipeReturnStack = fixWildcard(workspace, recipe.recipeReturnStack);

		recipe.smeltingInputStack = fixWildcard(workspace, recipe.smeltingInputStack);
		recipe.smeltingReturnStack = fixWildcard(workspace, recipe.smeltingReturnStack);
		recipe.blastingInputStack = fixWildcard(workspace, recipe.blastingInputStack);
		recipe.blastingReturnStack = fixWildcard(workspace, recipe.blastingReturnStack);
		recipe.smokingInputStack = fixWildcard(workspace, recipe.smokingInputStack);
		recipe.smokingReturnStack = fixWildcard(workspace, recipe.smokingReturnStack);
		recipe.stoneCuttingInputStack = fixWildcard(workspace, recipe.stoneCuttingInputStack);
		recipe.stoneCuttingReturnStack = fixWildcard(workspace, recipe.stoneCuttingReturnStack);
		recipe.campfireCookingInputStack = fixWildcard(workspace, recipe.campfireCookingInputStack);
		recipe.campfireCookingReturnStack = fixWildcard(workspace, recipe.campfireCookingReturnStack);

		recipe.smithingInputStack = fixWildcard(workspace, recipe.smithingInputStack);
		recipe.smithingInputAdditionStack = fixWildcard(workspace, recipe.smithingInputAdditionStack);
		recipe.smithingInputTemplateStack = fixWildcard(workspace, recipe.smithingInputTemplateStack);
		recipe.smithingReturnStack = fixWildcard(workspace, recipe.smithingReturnStack);

		recipe.brewingInputStack = fixWildcard(workspace, recipe.brewingInputStack);
		recipe.brewingIngredientStack = fixWildcard(workspace, recipe.brewingIngredientStack);
		recipe.brewingReturnStack = fixWildcard(workspace, recipe.brewingReturnStack);

		if (recipe.unlockingItems != null)
			recipe.unlockingItems.replaceAll(item -> fixWildcard(workspace, item));

		return recipe;
	}

	private static MItemBlock fixWildcard(Workspace workspace, MItemBlock item) {
		if (item != null && item.getUnmappedValue() != null && REMOVED_WILDCARDS.contains(item.getUnmappedValue()))
			return new MItemBlock(workspace, item.getUnmappedValue() + "#0");
		return item;
	}

	@Override public int getVersionConvertingTo() {
		return 92;
	}

}

package com.EvgenWarGold.GregTechNightmare.GregTech.Recipe.RecipeMaps;

import static com.EvgenWarGold.GregTechNightmare.Utils.GTN_OreDict.getFluid;
import static com.EvgenWarGold.GregTechNightmare.Utils.GTN_OreDict.getPlate;
import static com.EvgenWarGold.GregTechNightmare.Utils.GTN_OreDict.getWireGt01;
import static com.EvgenWarGold.GregTechNightmare.Utils.GTN_RecipeUtils.getCircuits;
import static gregtech.api.enums.Mods.Botany;
import static gregtech.api.enums.Mods.Thaumcraft;
import static gregtech.api.enums.TierEU.RECIPE_HV;
import static gregtech.api.enums.TierEU.RECIPE_IV;
import static gregtech.api.enums.TierEU.RECIPE_LuV;
import static gregtech.api.util.GTModHandler.addCraftingRecipe;
import static gregtech.api.util.GTRecipeBuilder.MINUTES;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;

import com.EvgenWarGold.GregTechNightmare.GregTech.GTN_ItemList;
import com.EvgenWarGold.GregTechNightmare.ModBlocks.BotaniaBlocks;
import com.EvgenWarGold.GregTechNightmare.ModBlocks.ThaumcraftBlocks;
import com.EvgenWarGold.GregTechNightmare.ModItems.AppliedEnergisticsItems;
import com.EvgenWarGold.GregTechNightmare.ModItems.BotaniaItems;
import com.EvgenWarGold.GregTechNightmare.Utils.GTN_OreDict;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.recipe.Scanning;

public class GTN_MTERecipesPool {

    public static void init() {
        // spotless:off
        // Sensor Hatch
        addCraftingRecipe(
            GTN_ItemList.SensorHatch.get(1),
            new Object[]{
                "ACA",
                "GBG",
                "AEA",
                'A', GTN_OreDict.getDense(Materials.Lead),
                'B', ItemList.Hull_HV.get(1),
                'C', ItemList.Sensor_HV.get(1),
                'E', ItemList.Emitter_HV.get(1),
                'G', GTN_OreDict.getWireGt16(Materials.Lead)
            });

        // Mana Hatch
		if (Botany.isModLoaded() && Thaumcraft.isModLoaded()) {
        addCraftingRecipe(
            GTN_ItemList.ManaHatch.get(1),
            new Object[]{
                "ACA",
                "DBG",
                "AEA",
                'A', BotaniaBlocks.LivingRock.getItemStack(),
                'B', BotaniaBlocks.ManaPool.getItemStack(),
                'D', ItemList.Robot_Arm_MV.get(1),
                'C', getPlate(Materials.Thaumium),
                'E', ThaumcraftBlocks.AlchemicalConstruct.getItemStack(),
                'G', ItemList.Conveyor_Module_MV.get(1)
		}); }
        // ME Wildcard Pattern Buffer
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, ItemList.Hatch_CraftingInput_Bus_ME_ItemOnly.get(1))
            .metadata(SCANNING, new Scanning(30 * MINUTES, 30))
            .itemInputs(
                ItemList.Hatch_CraftingInput_Bus_ME_ItemOnly.get(16),
                ItemList.Robot_Arm_LuV.get(4),
                ItemList.Conveyor_Module_LuV.get(4),
                getCircuits(Materials.LuV, 8),
                getWireGt01(Materials.SuperconductorLuV, 64)
            )
            .fluidInputs(
                getFluid(Materials.Lubricant, 512_000),
                getFluid(Materials.SuperCoolant, 256_000)
            )
            .itemOutputs(GTN_ItemList.WildcardPatternBuffer.get(1))

            .eut(RECIPE_LuV)
            .duration(20 * 60)
            .addTo(GTRecipeConstants.AssemblyLine);

        // ME Magic Crafting Input Hatch
		if (Botany.isModLoaded() && Thaumcraft.isModLoaded()) {
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hatch_Input_Bus_ME.get(1),
                AppliedEnergisticsItems.MEInterface.get(1),
                ThaumcraftBlocks.AlchemicalConstruct.getItemStack(2),
                getPlate(Materials.Thaumium, 8),
                getCircuits(Materials.IV, 2)
            )
            .itemOutputs(GTN_ItemList.MagicCraftingInputHatch.get(1))
            .eut(RECIPE_IV)
            .duration(20 * 30)
            .addTo(RecipeMaps.assemblerRecipes);

        // ME Mana Output Hatch
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hatch_Output_ME.get(1),
                GTN_ItemList.ManaHatch.get(1),
                BotaniaItems.ManaDiamond.get(2),
                getCircuits(Materials.HV, 2)
            )
            .itemOutputs(GTN_ItemList.MeManaOutputHatch.get(1))
            .eut(RECIPE_HV)
            .duration(20 * 30)
		.addTo(RecipeMaps.assemblerRecipes); }

        // Item Crate
        addCraftingRecipe(
            GTN_ItemList.ItemCrate.get(1),
            new Object[]{
                "RPR",
                "PCP",
                "RPR",
                'P', GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.Steel, 1),
                'R', GTOreDictUnificator.get(OrePrefixes.stickLong, Materials.Steel, 1),
                'C', ItemList.Automation_ChestBuffer_ULV.get(1)
            });
        // ME Data Access Hatch
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_LuV.get(1),
                AppliedEnergisticsItems.MEInterface.get(2),
                AppliedEnergisticsItems.EngineeringProcessor.get(8),
                ItemList.Emitter_LuV.get(2),
                getCircuits(Materials.LuV, 2)
            )
            .itemOutputs(GTN_ItemList.MEDataAccessHatch.get(1))
            .eut(RECIPE_LuV).duration(20 * 40)
            .addTo(RecipeMaps.assemblerRecipes);

        // spotless:on
    }
}

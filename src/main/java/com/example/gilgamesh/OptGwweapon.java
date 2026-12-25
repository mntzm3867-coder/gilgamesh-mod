package com.example.gilgamesh;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.godwand.GodWandMod;
import net.godwand.api.GodWandApi;
import net.godwand.api.GodWandSkill;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.HolderLookup.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OptGwweapon implements ModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("gilgamesh/godwand");
	/** القدرات المختارة فقط — بوابة SkillGate تمنع كل وضع آخر حتى على العصا الأصلية المخفية */
	public static final Set<GodWandSkill> ALLOWED = new HashSet<>();
	public static final List<GwPlayerItem> WEAPONS = new ArrayList<>();
	public static final java.util.Map<String, String> SHAPE_BY_ITEM = new java.util.HashMap<>();

	@Override
	public void onInitialize() {
		reg("opt_gwweapon_enuma_elish", GodWandSkill.ENUMA_ELISH, 13, "سيف جلجامش", "GILGAMESH");

		/* ===== بوابة القدرات: فقط القدرات المختارة تعمل — عبر الواجهة الرسمية GodWandApi (SkillAccess) ===== */
		GodWandApi.registerSkillGate((player, skill) -> ALLOWED.contains(skill));

		/* ===== تبويب مودنا: أسلحتك فقط ===== */
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("gilgamesh", "gw_tab"),
			FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.gilgamesh.gw_tab"))
				.icon(() -> new ItemStack(WEAPONS.get(0)))
				.displayItems((params, entries) -> WEAPONS.forEach(w -> entries.accept(new ItemStack(w))))
				.build());

		/* ===== إخفاء عصا God Wand الأصلية وكل ما يظهر منها ===== */
		/* تبويب godwand الخاص: تفريغ العرض والبحث كاملاً (القوائم المردودة قابلة للتعديل عبر واجهة fabric) */
		ItemGroupEvents.modifyEntriesEvent(GodWandMod.GODWAND_ITEM_GROUP_KEY).register(entries -> {
			entries.getDisplayStacks().clear();
			entries.getSearchTabStacks().clear();
		});
		/* التبويب الفانيليائي الذي حقنت العصا نفسها فيه (CreativeModeTabs.COMBAT — من كود godwand) */
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
			entries.getDisplayStacks().removeIf(s -> s.is(GodWandMod.GOD_WAND_ITEM));
			entries.getSearchTabStacks().removeIf(s -> s.is(GodWandMod.GOD_WAND_ITEM));
		});
		/* عجلة اختيار المهارة + شاشة إعدادات العصا: لا تُفتح إطلاقاً (client mixin) */

		/* سجل الأسلحة + نبضة تعريف بكل سلاح */
		WEAPONS.forEach(w -> {
			String path = BuiltInRegistries.ITEM.getKey(w).getPath();
			LOGGER.info("[GWITEM] item={} shape={}", path, SHAPE_BY_ITEM.get(path));
		});
		LOGGER.info("[GW] عصا God Wand مخفية (تبويبات/وصفة/إنجازات/عجلة) — القدرات عبر أسلحتك فقط بواسطة SkillGate");
	}

	/** وضع القدرة على العنصر نفسه: GodWandMode (يقرأه كود God Wand) + GodWandLocked (يقفل تغييره) */
	private static void reg(String id, GodWandSkill skill, int mode, String displayName, String shape) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("GodWandMode", mode);
		tag.putInt("GodWandLocked", 1);
		GwPlayerItem it = new GwPlayerItem(new Item.Properties()
			.stacksTo(1)
			.rarity(Rarity.EPIC)
			.component(DataComponents.CUSTOM_DATA, CustomData.of(tag)));
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath("gilgamesh", id), it);
		WEAPONS.add(it);
		ALLOWED.add(skill);
		SHAPE_BY_ITEM.put(id, shape);
	}
}

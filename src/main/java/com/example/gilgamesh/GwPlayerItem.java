package com.example.gilgamesh;

import java.util.List;

import net.godwand.item.GodWandItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** سلاح اللاعب بقدرة God Wand واحدة مثبتة.
 * يرث GodWandItem نفسه: القدرة تشتغل من اللاعب بنفس مسار العصا الأصلية
 * (use()/releaseUsing() + قنوات العميل EaClient/CrimsonClient/BlueRedInput) وبنفس الأنيميشن.
 * الوضع مثبت على العنصر (GodWandMode) ومقفول (GodWandLocked) — عجلة اختيار المهارة لا تبدّله.
 * لا castAsEntity ولا استدعاء للكيانات الوهمية.
 * قدرات God Wand من GodWand Team بإذن صاحب المود — كود God Wand مرخص MIT. */
public class GwPlayerItem extends GodWandItem {
	public static final String GW_AUTHOR = "GodWand Team";

	public GwPlayerItem(Properties props) {
		super(props);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
		/* وصف العصا الأصلية (قوائم المهارة و[Hold V]) مخفي عمداً — تلميح مودنا فقط */
		tips.add(Component.literal("قدرة God Wand مثبتة على هذا السلاح — تُطلق من اللاعب بالمسار الأصلي").withStyle(ChatFormatting.LIGHT_PURPLE));
		tips.add(Component.literal("قدرات God Wand بإذن المؤلف " + GW_AUTHOR + " — كود God Wand مرخص MIT").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isFoil(ItemStack stack) { return true; }
}

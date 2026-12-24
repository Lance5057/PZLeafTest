package com.lance5057;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class ConfigPlugin implements IMixinConfigPlugin {

	@Override
	public void onLoad(String mixinPackage) {

	}

	@Override
	public String getRefMapperConfig() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
		// TODO Auto-generated method stub

	}

	@Override
	public List<String> getMixins() {
		// TODO Auto-generated method stub
		return null;
	}
	
//	private void debugFile(String message) {
//	    try {
//	        java.nio.file.Files.writeString(
//	            java.nio.file.Path.of("/tmp/pz-asm-debug.txt"),
//	            message + "\n",
//	            java.nio.file.StandardOpenOption.CREATE,
//	            java.nio.file.StandardOpenOption.APPEND
//	        );
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    }
//	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
//		debugFile("preApply");
		
		if (targetClassName.equals("zombie.world.DictionaryData")) {
			doDictionaryData(targetClass);
		}

		if (targetClassName.equals("zombie.world.DictionaryInfo")) {
			doDictionaryInfo(targetClass);
		}

		if (targetClassName.equals("zombie.scripting.entity.GameEntityScript")) {
			doGameEntityScript(targetClass);
		}

		if (targetClassName.equals("zombie.world.WorldDictionary")) {
			doWorldDictionary(targetClass);
		}

		if (targetClassName.equals("zombie.inventory.InventoryItemFactory")) {
			doInventoryItemFactory(targetClass);
		}

		if (targetClassName.equals("zombie.inventory.InventoryItem")) {
//			debugFile("doInventoryItem");
			doInventoryItem(targetClass);
		}

		if (targetClassName.equals("zombie.network.fields.PlayerItem")) {
			doPlayerItem(targetClass);
		}

		for (MethodNode m : targetClass.methods) {
			for (AbstractInsnNode f : m.instructions) {
				if (f instanceof MethodInsnNode node) {
					if (node.name.equals("getRegistry_id")) {
						if (node.desc.equals("()S")) {
							node.desc = "()I";
							
//							debugFile(node.owner + "$" + node.name + " short -> int");
//							ExampleMod.LOGGER.println();
						}
					}
				}
			}
		}
	}

	private void doPlayerItem(ClassNode targetClass) {
		if (targetClass.superName.equals("zombie/network/fields/IDShort")) {
			targetClass.superName = "zombie/network/fields/IDInteger";
			ExampleMod.LOGGER.println("PlayerItem super changed to IDInteger!");
		}

		for (MethodNode m : targetClass.methods) {
			for (AbstractInsnNode f : m.instructions) {
				if (f instanceof MethodInsnNode node) {
					if (node.getOpcode() == Opcodes.INVOKESPECIAL) {
						if (node.owner.equals("zombie/network/fields/IDShort")) {
							node.owner = "zombie/network/fields/IDInteger";
						}
					}

					if (node.name.equals("setID"))
						if (node.desc.equals("(S)V")) {
							node.desc = "(I)V";
						}

					if (node.name.equals("getID"))
						if (node.desc.equals("()S")) {
							node.desc = "()I";
						}

				}
			}
		}

	}

	private void doInventoryItem(ClassNode targetClass) {
		for (FieldNode f : targetClass.fields) {
			if (f.name.equals("registryId") && f.desc.endsWith("S")) {
				f.desc = "I";
//				debugFile("InventoryItem:registryId - short -> int");
			}
		}

		for (MethodNode m : targetClass.methods) {
			for (AbstractInsnNode f : m.instructions) {
				if (f instanceof FieldInsnNode node) {
					if (node.name.equals("registryId") && node.desc.equals("S")) {
						node.desc = "I";
					}
				}

				if (m.name.equals("DoTooltipEmbedded")) {
					if (f instanceof MethodInsnNode me) {
						if (me.owner.equals("zombie/world/WorldDictionary")) {
							if (me.name.equals("getItemInfoFromID")) {
								me.desc = "(I)Lzombie/world/ItemInfo;";
							}
						}
					}
				}
			}

		}
	}

	private void doInventoryItemFactory(ClassNode targetClass) {
		for (MethodNode m : targetClass.methods) {
			if (m.name.equals("CreateItem")) {
				if (m.desc.equals("(S)Lzombie/inventory/InventoryItem;")) {
					m.desc = "(I)Lzombie/inventory/InventoryItem;";

//					for (AbstractInsnNode f : m.instructions) {
//						if (f instanceof MethodInsnNode me) {
//							me.desc = "(I)Lzombie/inventory/InventoryItem;";
//						}
//					}

					ExampleMod.LOGGER.println("InventoryItemFactory:CreateItem args patched");
				}
			}

		}

	}

	private void doWorldDictionary(ClassNode targetClass) {
		for (MethodNode m : targetClass.methods) {
			if (m.name.equals("getItemInfoFromID"))
				if (m.desc.equals("(S)Lzombie/world/ItemInfo;")) {
					m.desc = "(I)Lzombie/world/ItemInfo;";

					for (AbstractInsnNode f : m.instructions) {
						if (f instanceof MethodInsnNode me) {
							me.desc = "(I)Lzombie/world/ItemInfo;";
						}
					}
					ExampleMod.LOGGER.println("WorldDictionary:getItemInfoFromID args patched");
				}

			if (m.name.equals("getItemRegistryID"))
				if (m.desc.equals("(Ljava/lang/String;)S")) {
					m.desc = "(Ljava/lang/String;)I";

					for (AbstractInsnNode f : m.instructions) {
						if (f instanceof MethodInsnNode me) {
							if (me.desc.equals("(Ljava/lang/String;)S"))
								me.desc = "(Ljava/lang/String;)I";
						}
					}

					ExampleMod.LOGGER.println("WorldDictionary:getItemRegistryID args patched");
				}

			if (m.name.equals("getItemTypeFromID"))
				if (m.desc.equals("(S)Ljava/lang/String;")) {
					m.desc = "(I)Ljava/lang/String;";

					for (AbstractInsnNode f : m.instructions) {
						if (f instanceof MethodInsnNode me) {
							me.desc = "(I)Ljava/lang/String;";
						}
					}

					ExampleMod.LOGGER.println("WorldDictionary:getItemTypeFromID args patched");
				}

			if (m.name.equals("getItemTypeDebugString"))
				if (m.desc.equals("(S)Ljava/lang/String;")) {
					m.desc = "(I)Ljava/lang/String;";

					for (AbstractInsnNode f : m.instructions) {
						if (f instanceof MethodInsnNode me) {
							me.desc = "(I)Ljava/lang/String;";
						}
					}

					ExampleMod.LOGGER.println("WorldDictionary:getItemTypeDebugString args patched");
				}
		}
	}

	private void doGameEntityScript(ClassNode targetClass) {
		for (FieldNode f : targetClass.fields) {
			if (f.name.equals("registryId")) {
				f.desc = "I";
				ExampleMod.LOGGER.println("GameEntityScript:registryId - short -> int");
			}
		}

		for (MethodNode m : targetClass.methods) {
			for (AbstractInsnNode f : m.instructions) {
				if (f instanceof FieldInsnNode node) {
					if (node.name.equals("registryId")) {
						node.desc = "I";
					}
				}
			}

			if (m.name.equals("setRegistry_id"))
				if (m.desc.equals("(S)V")) {
					m.desc = "(I)V";
					ExampleMod.LOGGER.println("GameEntityScript:setRegistry_id return type patched");
				}

			if (m.name.equals("getRegistry_id"))
				if (m.desc.equals("()S")) {
					m.desc = "()I";
					ExampleMod.LOGGER.println("GameEntityScript:getRegistry_id return type patched");
				}
		}
	}

	public void doDictionaryInfo(ClassNode targetClass) {
		for (FieldNode f : targetClass.fields) {
			if (f.name.equals("registryId")) {
				f.desc = "I";
				ExampleMod.LOGGER.println("DictionaryInfo:registryId - short -> int");
			}
		}

		for (MethodNode m : targetClass.methods) {
			for (AbstractInsnNode f : m.instructions) {
				if (f instanceof FieldInsnNode node) {
					if (node.name.equals("registryId")) {
						node.desc = "I";
					}
				}
			}
		}
	}

	public void doDictionaryData(ClassNode targetClass) {
		for (FieldNode f : targetClass.fields) {
			if (f.name.equals("itemIdToInfoMap")) {
				f.desc = "Ljava/util/Map;";
				f.signature = "Ljava/util/Map<Ljava/lang/Integer;Lzombie/world/ItemInfo;>;";

				ExampleMod.LOGGER.println("DictionaryData:itemIdToInfoMap patched");
			}
			if (f.name.equals("entityIdToInfoMap")) {
				f.desc = "Ljava/util/Map;";
				f.signature = "Ljava/util/Map<Ljava/lang/Integer;Lzombie/world/EntityInfo;>;";
				ExampleMod.LOGGER.println("DictionaryData:entityIdToInfoMap patched");
			}
			if (f.name.equals("nextInfoId")) {
				f.desc = "I";

				ExampleMod.LOGGER.println("DictionaryData:nextInfoId - short -> int");
			}

		}

		for (MethodNode m : targetClass.methods) {
			if (m.name.equals("getItemRegistryID"))
				if (m.desc.equals("(Ljava/lang/String;)S")) {
					m.desc = "(Ljava/lang/String;)I";

					for (AbstractInsnNode f : m.instructions) {
						if (f instanceof MethodInsnNode me) {
							if (me.desc.equals("(Ljava/lang/String;)S"))
								me.desc = "(Ljava/lang/String;)I";
						}
					}

					ExampleMod.LOGGER.println("WorldDictionary:getItemRegistryID args patched");
				}

			if (m.name.equals("getItemTypeFromID") && m.desc.equals("(S)Ljava/lang/String;")) {
				m.desc = "(I)Ljava/lang/String;";

				for (AbstractInsnNode f : m.instructions) {
					if (f instanceof MethodInsnNode me) {
						if (me.desc.equals("(S)Ljava/lang/String;"))
							me.desc = "(I)Ljava/lang/String;";

						if (me.owner.equals("java/lang/Short")) {
							if (me.name.equals("valueOf")) {
								me.owner = "java/lang/Integer";
								me.desc = "(I)Ljava/lang/Integer;";
							}
						}
					}
				}

				ExampleMod.LOGGER.println("DictionaryData:getItemTypeFromID args patched");
			}

			if (m.name.equals("getItemInfoFromID") && m.desc.equals("(S)Lzombie/world/ItemInfo;")) {
				m.desc = "(I)Lzombie/world/ItemInfo;";

				for (AbstractInsnNode f : m.instructions) {
					if (f instanceof MethodInsnNode me) {
						if (me.desc.equals("(S)Lzombie/world/ItemInfo;"))
							me.desc = "(I)Lzombie/world/ItemInfo;";

						if (me.owner.equals("java/lang/Short")) {
							if (me.name.equals("valueOf")) {
								me.owner = "java/lang/Integer";
								me.desc = "(I)Ljava/lang/Integer;";
							}
						}
					}
				}

				ExampleMod.LOGGER.println("DictionaryData:getItemInfoFromID return type patched");
			}

			if (m.name.equals("getModuleList") && m.desc.equals("(Ljava/util/List;Ljava/util/Map;)V")) {
				m.desc = "(Ljava/util/List;Ljava/util/Map;)V";
				m.signature = "<T:Lzombie/world/DictionaryInfo<*>;>(Ljava/util/List<Ljava/lang/String;>;Ljava/util/Map<Ljava/lang/Integer;TT;>;)V";

//				for (AbstractInsnNode f : m.instructions) {
//					if (f instanceof MethodInsnNode me) {
//						me.desc = "(Ljava/util/List;Ljava/util/Map;)V";
//					}
//				}

				ExampleMod.LOGGER.println("DictionaryData:getModuleList args patched");
			}

			if (m.name.equals("getItemTypeDebugString")) {
				m.desc = "(I)Ljava/lang/String;";

				for (AbstractInsnNode f : m.instructions) {
					if (f instanceof MethodInsnNode me) {
						if (me.desc.equals("(S)Ljava/lang/String;"))
							me.desc = "(I)Ljava/lang/String;";

					}
				}
			}
//			String getItemTypeDebugString(short id)

			for (AbstractInsnNode f : m.instructions) {
				if (f instanceof FieldInsnNode node) {
					if (node.name.equals("nextInfoId")) {
						node.desc = "I";
					}
				}
			}
		}
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
		// TODO Auto-generated method stub

	}

}
